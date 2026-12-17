import { useEffect, useLayoutEffect, useRef, useState } from 'react';

const narrowScreen = '(max-width: 720px)';

export default function useNavigationDrawer(sessionKey) {
    const [narrow, setNarrow] = useState(() => matchMedia(narrowScreen).matches);
    const [open, setOpen] = useState(false);
    const trigger = useRef(null);
    const drawer = useRef(null);
    const closeButton = useRef(null);
    const restore = useRef(false);

    useEffect(() => {
        setOpen(false);
        restore.current = false;
    }, [sessionKey]);

    useEffect(() => {
        const query = matchMedia(narrowScreen);
        let frame = 0;
        function resize() {
            cancelAnimationFrame(frame);
            frame = requestAnimationFrame(() => {
                if (query.matches === narrow) return;
                if (query.matches && drawer.current?.contains(document.activeElement)) {
                    restore.current = true;
                }
                setOpen(false);
                setNarrow(query.matches);
            });
        }
        query.addEventListener('change', resize);
        return () => {
            cancelAnimationFrame(frame);
            query.removeEventListener('change', resize);
        };
    }, [narrow]);

    useLayoutEffect(() => {
        if (!open) {
            if (restore.current) {
                trigger.current?.focus();
                restore.current = false;
            }
            return undefined;
        }

        restore.current = false;

        if (narrow) {
            restore.current = true;
            const previous = document.body.style.overflow;
            document.body.style.overflow = 'hidden';
            closeButton.current?.focus();

            function handleMobileKey(event) {
                if (event.key === 'Escape') {
                    restore.current = true;
                    setOpen(false);
                    return;
                }
                if (event.key !== 'Tab' || !drawer.current) return;
                const buttons = drawer.current.querySelectorAll('button:not(:disabled)');
                const first = buttons[0];
                const last = buttons[buttons.length - 1];
                if (!first || !last) return;
                if (document.activeElement === (event.shiftKey ? first : last)) {
                    event.preventDefault();
                    (event.shiftKey ? last : first).focus();
                }
            }

            document.addEventListener('keydown', handleMobileKey);
            return () => {
                document.removeEventListener('keydown', handleMobileKey);
                document.body.style.overflow = previous;
            };
        }

        if (document.activeElement === trigger.current) {
            const firstTarget = drawer.current?.querySelector(
                '[aria-current="page"], nav button:not(:disabled)'
            );
            firstTarget?.focus();
        }

        function handleDesktopKey(event) {
            if (event.key === 'Escape') {
                if (drawer.current?.contains(document.activeElement)) {
                    restore.current = true;
                }
                setOpen(false);
            }
        }

        document.addEventListener('keydown', handleDesktopKey);
        return () => {
            document.removeEventListener('keydown', handleDesktopKey);
        };
    }, [open, narrow]);

    function toggle() {
        setOpen((current) => {
            if (current && drawer.current?.contains(document.activeElement)) {
                restore.current = true;
            }
            return !current;
        });
    }

    return { narrow, open, setOpen, toggle, trigger, drawer, closeButton };
}
