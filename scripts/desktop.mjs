import fs from 'node:fs';
import path from 'node:path';
import { spawn } from 'node:child_process';
import {
    REPO_ROOT,
    checkJava,
    checkMaven,
    findNewestMtimeMs,
    killProcessTree,
    runMaven,
} from './lib.mjs';

const args = new Set(process.argv.slice(2));
const forceBuild = args.has('--build');

const DESKTOP_DIR = path.join(REPO_ROOT, 'desktop');
const DESKTOP_JAR = path.join(DESKTOP_DIR, 'target', 'TradeFlow.jar');

async function ensureDesktopJar() {
    const newestSource = findNewestMtimeMs([
        path.join(DESKTOP_DIR, 'pom.xml'),
        path.join(DESKTOP_DIR, 'src', 'main'),
    ]);
    const jarExists = fs.existsSync(DESKTOP_JAR);
    const jarMtime = jarExists ? fs.statSync(DESKTOP_JAR).mtimeMs : 0;

    if (!forceBuild && jarExists && newestSource <= jarMtime) {
        return;
    }

    const mavenInfo = checkMaven();
    console.log(`[tradeflow] Building Java Swing desktop JAR (${mavenInfo})...`);
    await runMaven(['-f', 'desktop/pom.xml', '-B', 'package', '-DskipTests'], {
        cwd: REPO_ROOT,
        prefix: '[desktop-build]',
    });
    if (!fs.existsSync(DESKTOP_JAR)) {
        throw new Error('Desktop build finished but desktop/target/TradeFlow.jar was not created.');
    }
}

async function main() {
    const javaMajor = checkJava(17);
    await ensureDesktopJar();

    console.log(`[tradeflow] Launching TradeFlow Desktop Simulator (Java ${javaMajor})...`);
    console.log(`[tradeflow] Executable: desktop/target/TradeFlow.jar`);

    const child = spawn('java', ['-jar', DESKTOP_JAR], {
        cwd: REPO_ROOT,
        stdio: 'inherit',
    });

    const stop = async () => {
        await killProcessTree(child);
        process.exit(0);
    };
    process.once('SIGINT', () => void stop());
    process.once('SIGTERM', () => void stop());

    child.once('error', (error) => {
        console.error(`[tradeflow] Failed to launch desktop application: ${error.message}`);
        process.exit(1);
    });
    child.once('exit', (code) => {
        process.exit(code ?? 0);
    });
}

main().catch((error) => {
    console.error(`[tradeflow] ${error.message}`);
    process.exit(1);
});
