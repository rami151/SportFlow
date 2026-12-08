import type { ReactNode } from 'react';

export function TableSkeleton({ rows = 4, cols = 5 }: { rows?: number; cols?: number }) {
  return (
    <table className="ledger-table" aria-busy="true" aria-label="Loading records">
      <tbody>
        {Array.from({ length: rows }).map((_, rowIdx) => (
          <tr key={rowIdx}>
            {Array.from({ length: cols }).map((__, colIdx) => (
              <td key={colIdx}>
                <div className="skeleton" style={{ width: colIdx === 0 ? '70%' : '55%' }} />
              </td>
            ))}
          </tr>
        ))}
      </tbody>
    </table>
  );
}

export function EmptyState({
  title,
  description,
  action,
}: {
  title: string;
  description: string;
  action?: ReactNode;
}) {
  return (
    <div className="empty-state">
      <strong style={{ color: 'var(--ink-primary)', fontSize: 'var(--text-base)' }}>{title}</strong>
      <p>{description}</p>
      {action}
    </div>
  );
}
