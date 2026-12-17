import { useCallback, useEffect, useState } from 'react';
import Landing from './pages/Landing.jsx';
import AuthPage from './pages/AuthPage.jsx';
import Workspace from './pages/Workspace.jsx';

const THEME_KEY = 'tradeflow.theme';

function loadTheme() {
    try {
        const saved = localStorage.getItem(THEME_KEY);
        if (saved === 'light' || saved === 'dark') {
            return saved;
        }
    } catch {
        // Storage may be unavailable in restricted contexts; fall back to default.
    }
    return 'dark';
}

export default function App() {
    const [theme, setTheme] = useState(loadTheme);
    const [screen, setScreen] = useState('landing');
    // Bearer JWT remains strictly in React memory; refreshing clears the session intentionally.
    const [session, setSession] = useState(null);
    const [notice, setNotice] = useState('');

    useEffect(() => {
        document.documentElement.dataset.theme = theme;
        try {
            localStorage.setItem(THEME_KEY, theme);
        } catch {
            // Ignore storage write failure.
        }
    }, [theme]);

    const logout = useCallback((message = '') => {
        setSession(null);
        setScreen('login');
        setNotice(message);
    }, []);

    useEffect(() => {
        if (!session) return;
        const timeout = window.setTimeout(
            () => logout('Your session expired. Sign in again.'),
            Math.max(0, session.deadline - Date.now())
        );
        return () => window.clearTimeout(timeout);
    }, [session, logout]);

    function openAuth(mode) {
        setNotice('');
        setScreen(mode);
    }

    function login(result) {
        setNotice('');
        setSession({ ...result, deadline: Date.now() + Number(result.expiresIn) * 1000 });
        setScreen('workspace');
    }

    const toggleTheme = () => setTheme(t => (t === 'dark' ? 'light' : 'dark'));

    if (session) {
        return (
            <Workspace
                key={session.trader.id}
                session={session}
                onLogout={logout}
                theme={theme}
                toggleTheme={toggleTheme}
            />
        );
    }

    if (screen === 'login' || screen === 'register') {
        return (
            <AuthPage
                mode={screen}
                theme={theme}
                sessionNotice={notice}
                toggleTheme={toggleTheme}
                onMode={openAuth}
                onBack={() => {
                    setNotice('');
                    setScreen('landing');
                }}
                onLogin={login}
            />
        );
    }

    return (
        <Landing
            onAuth={openAuth}
            theme={theme}
            toggleTheme={toggleTheme}
        />
    );
}
