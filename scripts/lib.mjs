import fs from 'node:fs';
import net from 'node:net';
import path from 'node:path';
import { spawn, spawnSync } from 'node:child_process';
import { fileURLToPath } from 'node:url';

const THIS_DIR = path.dirname(fileURLToPath(import.meta.url));
export const REPO_ROOT = path.resolve(THIS_DIR, '..');

const PLACEHOLDER_PASSWORDS = new Set(['replace-with-strong-password', 'changeme', '']);
const PLACEHOLDER_SECRETS = new Set([
    'replace-with-base64-encoded-32-byte-random-secret',
    'replace-with-secret',
    '',
]);

/** Strip optional matching surrounding quotes from a .env value. */
function unwrapEnvValue(raw) {
    const trimmed = raw.trim();
    if (trimmed.length >= 2) {
        const first = trimmed[0];
        const last = trimmed[trimmed.length - 1];
        if ((first === '"' && last === '"') || (first === '\'' && last === '\'')) {
            return trimmed.slice(1, -1);
        }
    }
    return trimmed.replace(/\s+#.*$/, '').trim();
}

/** Parse key=value pairs from an env file cleanly without shell execution. */
export function parseEnvFile(filePath) {
    const parsed = {};
    const content = fs.readFileSync(filePath, 'utf8');
    for (const rawLine of content.split(/\r?\n/)) {
        const line = rawLine.trim();
        if (!line || line.startsWith('#')) {
            continue;
        }
        const normalized = line.startsWith('export ') ? line.slice(7).trim() : line;
        const eqIndex = normalized.indexOf('=');
        if (eqIndex <= 0) {
            continue;
        }
        const key = normalized.slice(0, eqIndex).trim();
        if (!/^[A-Za-z_][A-Za-z0-9_]*$/.test(key)) {
            continue;
        }
        parsed[key] = unwrapEnvValue(normalized.slice(eqIndex + 1));
    }
    return parsed;
}

/**
 * Load environment defaults from backend/.env and root .env without overriding
 * variables already set in the caller's environment.
 */
export function loadRuntimeEnv(repoRoot = REPO_ROOT) {
    const env = { ...process.env };
    const candidates = [
        path.join(repoRoot, 'backend', '.env'),
        path.join(repoRoot, '.env'),
    ];
    const loadedFiles = [];
    for (const filePath of candidates) {
        if (!fs.existsSync(filePath)) {
            continue;
        }
        const values = parseEnvFile(filePath);
        for (const [key, value] of Object.entries(values)) {
            if (env[key] === undefined) {
                env[key] = value;
            }
        }
        loadedFiles.push(path.relative(repoRoot, filePath).replace(/\\/g, '/'));
    }
    return { env, loadedFiles };
}

/** Verify Java runtime availability and minimum major version. */
export function checkJava(minMajor = 17) {
    const result = spawnSync('java', ['-version'], { encoding: 'utf8' });
    if (result.error) {
        throw new Error(
            `Java ${minMajor}+ is required but "java" was not found on PATH (${result.error.message}).`
        );
    }
    const output = `${result.stdout || ''}\n${result.stderr || ''}`.trim();
    if (result.status !== 0) {
        throw new Error(`Failed to run "java -version" (exit ${result.status}). ${output}`);
    }
    const match = output.match(/version\s+"(\d+)(?:\.(\d+))?/);
    if (!match) {
        throw new Error(`Unable to determine Java version from output: ${output}`);
    }
    const rawMajor = Number(match[1]);
    const major = rawMajor === 1 ? Number(match[2] || 0) : rawMajor;
    if (!Number.isInteger(major) || major < minMajor) {
        throw new Error(`Java ${minMajor}+ is required, but detected Java ${major}.`);
    }
    return major;
}

/** Verify Apache Maven availability on PATH cleanly across Windows and Unix. */
export function checkMaven() {
    const result = process.platform === 'win32'
        ? spawnSync('cmd.exe', ['/d', '/c', 'mvn', '-version'], { encoding: 'utf8' })
        : spawnSync('mvn', ['-version'], { encoding: 'utf8' });
    if (result.error || result.status !== 0) {
        throw new Error(
            'Apache Maven (3.9+) is required but "mvn" was not found or failed on PATH.'
        );
    }
    const firstLine = `${result.stdout || ''}`.split(/\r?\n/)[0]?.trim() || 'Apache Maven';
    return firstLine;
}

/** Extract sanitized PostgreSQL host, port, and database name without exposing credentials. */
export function describePostgresTarget(dbUrl) {
    if (typeof dbUrl !== 'string' || !dbUrl.startsWith('jdbc:postgresql://')) {
        throw new Error('TRADEFLOW_DB_URL must start with "jdbc:postgresql://".');
    }
    let parsed;
    try {
        parsed = new URL(dbUrl.slice('jdbc:'.length));
    } catch {
        throw new Error('TRADEFLOW_DB_URL is not a valid PostgreSQL JDBC URL.');
    }
    const host = parsed.hostname;
    const port = parsed.port ? Number(parsed.port) : 5432;
    const database = parsed.pathname.replace(/^\/+/, '');
    if (!host || !database || !Number.isInteger(port) || port < 1 || port > 65535) {
        throw new Error('TRADEFLOW_DB_URL must specify a valid host, port, and database name.');
    }
    const sslmode = parsed.searchParams.get('sslmode');
    return {
        host,
        port,
        database,
        sslmode: sslmode || 'default',
        display: `postgresql://${host}:${port}/${database}`,
    };
}

/** Validate required backend environment variables before booting Spring Boot. */
export function validateBackendEnv(env) {
    const required = [
        'TRADEFLOW_DB_URL',
        'TRADEFLOW_DB_USER',
        'TRADEFLOW_DB_PASSWORD',
        'TRADEFLOW_JWT_SECRET',
    ];
    const missing = required.filter((key) => !env[key] || !env[key].trim());
    if (missing.length > 0) {
        throw new Error(
            `Missing required backend configuration: ${missing.join(', ')}.\n`
            + 'Copy backend/.env.example to backend/.env (or export them in your shell) and retry.'
        );
    }

    const dbPassword = env.TRADEFLOW_DB_PASSWORD.trim();
    if (PLACEHOLDER_PASSWORDS.has(dbPassword)) {
        throw new Error(
            'TRADEFLOW_DB_PASSWORD still contains an example placeholder. Set your database password in backend/.env.'
        );
    }

    const jwtSecret = env.TRADEFLOW_JWT_SECRET.trim();
    if (PLACEHOLDER_SECRETS.has(jwtSecret)) {
        throw new Error(
            'TRADEFLOW_JWT_SECRET still contains an example placeholder. Generate a Base64-encoded random secret (>= 32 bytes).'
        );
    }
    if (!/^[A-Za-z0-9+/]+={0,2}$/.test(jwtSecret) || Buffer.from(jwtSecret, 'base64').length < 32) {
        throw new Error(
            'TRADEFLOW_JWT_SECRET must be valid Base64 encoding at least 32 random bytes (44+ Base64 characters).'
        );
    }

    const portRaw = (env.PORT || '8080').trim();
    const port = Number(portRaw);
    if (!Number.isInteger(port) || port < 1 || port > 65535) {
        throw new Error(`Invalid PORT value "${portRaw}". Expected an integer between 1 and 65535.`);
    }

    const dbTarget = describePostgresTarget(env.TRADEFLOW_DB_URL.trim());
    const simulationEnabled = (env.TRADEFLOW_SIMULATION_ENABLED || 'false').trim().toLowerCase() === 'true';

    return { port, dbTarget, simulationEnabled };
}

function tryConnect(host, port, timeoutMs = 400) {
    return new Promise((resolve) => {
        const socket = net.createConnection({ host, port });
        let settled = false;
        const finish = (connected) => {
            if (settled) return;
            settled = true;
            socket.destroy();
            resolve(connected);
        };
        socket.setTimeout(timeoutMs);
        socket.once('connect', () => finish(true));
        socket.once('timeout', () => finish(false));
        socket.once('error', () => finish(false));
    });
}

function tryBind(host, port) {
    return new Promise((resolve) => {
        const server = net.createServer();
        server.once('error', (err) => {
            if (err.code === 'EADDRINUSE' || err.code === 'EACCES') {
                resolve(false);
            } else {
                // Ignore unsupported IPv6 interfaces when checking ::1.
                resolve(true);
            }
        });
        server.listen(port, host, () => {
            server.close(() => resolve(true));
        });
    });
}

/** Fail fast with a clear message if a TCP port is already occupied locally. */
export async function assertPortAvailable(port, serviceLabel, hint) {
    const [v4Busy, v6Busy] = await Promise.all([
        tryConnect('127.0.0.1', port),
        tryConnect('::1', port),
    ]);
    if (v4Busy || v6Busy) {
        throw new Error(`Port ${port} (${serviceLabel}) is already in use. ${hint}`);
    }
    const [v4Bindable, v6Bindable] = await Promise.all([
        tryBind('127.0.0.1', port),
        tryBind('::1', port),
    ]);
    if (!v4Bindable || !v6Bindable) {
        throw new Error(`Port ${port} (${serviceLabel}) is already bound by another process. ${hint}`);
    }
}

/** Confirm the PostgreSQL TCP endpoint is reachable before invoking Spring Boot. */
export function checkTcpReachable(host, port, timeoutMs = 4000) {
    return new Promise((resolve, reject) => {
        const socket = net.createConnection({ host, port });
        let settled = false;
        socket.setTimeout(timeoutMs);
        socket.once('connect', () => {
            settled = true;
            socket.destroy();
            resolve();
        });
        socket.once('timeout', () => {
            if (settled) return;
            settled = true;
            socket.destroy();
            reject(new Error(`Timed out connecting to database host ${host}:${port} after ${timeoutMs}ms.`));
        });
        socket.once('error', (err) => {
            if (settled) return;
            settled = true;
            socket.destroy();
            reject(new Error(`Cannot reach database host ${host}:${port} (${err.code || err.message}).`));
        });
    });
}

/** Return the newest file modification timestamp under the given files/directories. */
export function findNewestMtimeMs(targets) {
    let newest = 0;
    const visit = (entry) => {
        if (!fs.existsSync(entry)) return;
        const stat = fs.statSync(entry);
        if (stat.isDirectory()) {
            for (const name of fs.readdirSync(entry)) {
                visit(path.join(entry, name));
            }
        } else if (stat.mtimeMs > newest) {
            newest = stat.mtimeMs;
        }
    };
    for (const target of targets) {
        visit(target);
    }
    return newest;
}

/** Stream child output line-by-line with a readable prefix. */
export function attachPrefixedLogs(child, prefix, onLine) {
    const wire = (stream, dest) => {
        if (!stream) return;
        let buffer = '';
        stream.setEncoding('utf8');
        stream.on('data', (chunk) => {
            buffer += chunk;
            const lines = buffer.split(/\r?\n/);
            buffer = lines.pop() ?? '';
            for (const line of lines) {
                dest.write(`${prefix} ${line}\n`);
                if (onLine) onLine(line);
            }
        });
        stream.on('end', () => {
            if (buffer) {
                dest.write(`${prefix} ${buffer}\n`);
                if (onLine) onLine(buffer);
                buffer = '';
            }
        });
    };
    wire(child.stdout, process.stdout);
    wire(child.stderr, process.stderr);
}

/** Spawn Maven safely and stream its output. */
export function runMaven(args, { cwd = REPO_ROOT, env = process.env, prefix = '[maven]' } = {}) {
    return new Promise((resolve, reject) => {
        const child = process.platform === 'win32'
            ? spawn('cmd.exe', ['/d', '/c', 'mvn', ...args], {
                cwd,
                env,
                stdio: ['ignore', 'pipe', 'pipe'],
            })
            : spawn('mvn', args, {
                cwd,
                env,
                stdio: ['ignore', 'pipe', 'pipe'],
            });
        attachPrefixedLogs(child, prefix);
        child.once('error', (err) => reject(err));
        child.once('exit', (code, signal) => {
            if (code === 0) {
                resolve();
            } else {
                reject(new Error(`Maven failed (${signal || `exit code ${code}`}).`));
            }
        });
    });
}

/** Terminate a spawned child process and any descendants reliably. */
export function killProcessTree(child, timeoutMs = 4000) {
    return new Promise((resolve) => {
        if (!child || child.exitCode !== null || child.killed) {
            resolve();
            return;
        }
        let finished = false;
        const done = () => {
            if (finished) return;
            finished = true;
            resolve();
        };
        child.once('exit', done);

        if (process.platform === 'win32' && child.pid) {
            spawnSync('taskkill', ['/PID', String(child.pid), '/T'], { stdio: 'ignore' });
            const timer = setTimeout(() => {
                if (finished || child.exitCode !== null) {
                    done();
                    return;
                }
                spawnSync('taskkill', ['/PID', String(child.pid), '/T', '/F'], { stdio: 'ignore' });
                done();
            }, timeoutMs);
            timer.unref();
            return;
        }

        try {
            child.kill('SIGTERM');
        } catch {
            // Process may already be gone.
        }
        const timer = setTimeout(() => {
            if (finished || child.exitCode !== null) {
                done();
                return;
            }
            try {
                child.kill('SIGKILL');
            } catch {
                // Ignore already exited child.
            }
            done();
        }, timeoutMs);
        timer.unref();
    });
}
