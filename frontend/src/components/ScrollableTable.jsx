import { useLayoutEffect, useRef, useState } from 'react';

export default function ScrollableTable({ children, label, className = 'table-scroll' }) {
    const container = useRef(null);
    const [scrollable, setScrollable] = useState(false);

    useLayoutEffect(() => {
        const region = container.current;
        if (!region) return undefined;
        const measure = () => setScrollable(region.scrollWidth > region.clientWidth);
        measure();
        const resizeObserver = new ResizeObserver(measure);
        resizeObserver.observe(region);
        const observeTable = () => {
            const table = region.querySelector('table');
            if (table) resizeObserver.observe(table);
            measure();
        };
        observeTable();
        const mutationObserver = new MutationObserver(observeTable);
        mutationObserver.observe(region, { childList: true });
        return () => {
            mutationObserver.disconnect();
            resizeObserver.disconnect();
        };
    }, []);

    return (
        <div
            ref={container}
            className={`${className} min-w-0 max-w-full overflow-x-auto`}
            role={scrollable ? 'region' : undefined}
            aria-label={scrollable ? label : undefined}
            tabIndex={scrollable ? 0 : undefined}
        >
            {children}
        </div>
    );
}
