import ScrollableTable from './ScrollableTable.jsx';
import { inr, signedMoney, tone } from '../utils/format.js';
import { Empty } from './Feedback.jsx';

export default function Holdings({ holdings, onSelect }) {
    if (!holdings.length)
        return (
            <Empty
                title="Your portfolio starts here"
                description="Buy your first simulated share from the market watch."
            />
        );
    return (
        <ScrollableTable label="Portfolio holdings">
            <table className="w-full border-collapse text-sm tabular-nums">
                <thead>
                    <tr>
                        <th>Holding</th>
                        <th className="right">Qty</th>
                        <th className="right">Avg cost</th>
                        <th className="right">Value</th>
                        <th className="right">Open P&L</th>
                    </tr>
                </thead>
                <tbody>
                    {holdings.map(h => (
                        <tr key={h.symbol}>
                            <td>
                                <button className="text-button gap-1.5 text-sm font-medium text-action hover:underline" onClick={() => onSelect(h.symbol)}>
                                    {h.symbol}
                                </button>
                                <small className="block muted">{h.companyName}</small>
                            </td>
                            <td className="right number">{h.quantity}</td>
                            <td className="right number">{inr(h.averagePrice)}</td>
                            <td className="right number">{inr(h.marketValue)}</td>
                            <td className={`right number ${tone(h.unrealizedPnl)}`}>
                                {signedMoney(h.unrealizedPnl)}
                            </td>
                        </tr>
                    ))}
                </tbody>
            </table>
        </ScrollableTable>
    );
}
