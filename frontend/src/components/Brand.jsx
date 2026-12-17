import { Activity } from 'lucide-react';

export default function Brand() {
    return (
        <div className="brand inline-flex shrink-0 items-center gap-2 font-semibold tracking-tight">
            <span className="brand-mark grid shrink-0 place-items-center rounded-md bg-action text-action-ink">
                <Activity size={23} strokeWidth={2.5} aria-hidden="true" />
            </span>
            <span>
                trade<span className="brand-accent">flow</span>
                <small>MARKET LAB</small>
            </span>
        </div>
    );
}
