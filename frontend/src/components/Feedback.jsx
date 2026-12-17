import { Component } from 'react';
import { AlertCircle, ArrowUpRight, LoaderCircle } from 'lucide-react';

export function Notice({ children, error = false }) {
    if (!children) return null;
    return (
        <div role={error ? 'alert' : 'status'} className={`notice ${error ? 'notice-error' : ''}`}>
            <AlertCircle size={17} aria-hidden="true" />
            <span>{children}</span>
        </div>
    );
}
export function Loading({ label = 'Loading…' }) {
    return (
        <div className="loading flex min-h-28 items-center justify-center gap-3 p-5 text-sm text-secondary" role="status">
            <LoaderCircle size={20} className="spin" aria-hidden="true" />
            {label}
        </div>
    );
}
export function Empty({ title, description }) {
    return (
        <div className="empty grid min-h-36 place-content-center gap-2 p-6 text-center">
            <span className="empty-icon" aria-hidden="true">
                <ArrowUpRight size={18} aria-hidden="true" />
            </span>
            <h3>{title}</h3>
            <p>{description}</p>
        </div>
    );
}

export class PanelBoundary extends Component {
    state = { failed: false };

    static getDerivedStateFromError() {
        return { failed: true };
    }

    componentDidUpdate(previous) {
        if (this.state.failed && previous.snapshot !== this.props.snapshot) {
            this.setState({ failed: false });
        }
    }

    render() {
        if (this.state.failed) {
            return (
                <Notice error>
                    This view could not be displayed. Use Refresh to reload account data.
                </Notice>
            );
        }
        return this.props.children;
    }
}
