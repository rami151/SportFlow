import { X } from 'lucide-react';
import { ApiError } from '../../api/client';

export function Alert({
  variant = 'err',
  title,
  error,
  onDismiss,
}: {
  variant?: 'err' | 'warn' | 'ok' | 'info';
  title?: string;
  error: unknown;
  onDismiss?: () => void;
}) {
  if (!error) return null;

  let message = typeof error === 'string' ? error : 'Unexpected error';
  let details: string[] = [];

  if (error instanceof ApiError) {
    message = error.message;
    details = error.details;
  } else if (error instanceof Error) {
    message = error.message;
  }

  return (
    <div className={`alert alert-${variant}`} role={variant === 'err' ? 'alert' : 'status'}>
      <div style={{ display: 'flex', flexDirection: 'column', gap: '4px' }}>
        {title && <strong>{title}</strong>}
        <span>{message}</span>
        {details.length > 0 && (
          <ul style={{ margin: '4px 0 0 18px', padding: 0 }}>
            {details.map((detail, idx) => (
              <li key={idx}>{detail}</li>
            ))}
          </ul>
        )}
      </div>
      {onDismiss && (
        <button type="button" className="btn btn-sm" onClick={onDismiss} aria-label="Dismiss message">
          <X size={14} strokeWidth={1.75} />
        </button>
      )}
    </div>
  );
}
