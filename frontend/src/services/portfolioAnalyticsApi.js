import { request } from './api.js';

export function getAnalytics(token, range, signal) {
    return request(`/portfolio/analytics?range=${encodeURIComponent(range)}`, { token, signal });
}

export async function downloadAnalytics(token, report, range) {
    const params = new URLSearchParams({ report, range });
    const { blob, truncated } = await request(`/portfolio/analytics/export?${params}`, {
        token,
        csvMeta: true,
    });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = `tradeflow-${report}.csv`;
    document.body.appendChild(link);
    link.click();
    link.remove();
    setTimeout(() => URL.revokeObjectURL(url), 1000);
    return { truncated };
}
