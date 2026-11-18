import React, { InputHTMLAttributes } from 'react';

export interface InputProps extends InputHTMLAttributes<HTMLInputElement> {
  label: string;
  helperText?: string;
  error?: string;
  id: string;
}

export const Input: React.FC<InputProps> = ({
  label,
  helperText,
  error,
  id,
  className = '',
  style,
  ...props
}) => {
  const helperId = helperText ? `${id}-helper` : undefined;
  const errorId = error ? `${id}-error` : undefined;

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '6px', width: '100%' }}>
      <label
        htmlFor={id}
        style={{
          fontWeight: '600',
          fontSize: '0.95rem',
          color: 'var(--text-primary)',
        }}
      >
        {label}
      </label>
      <input
        id={id}
        aria-describedby={[helperId, errorId].filter(Boolean).join(' ') || undefined}
        aria-invalid={!!error}
        style={{
          padding: '12px 14px',
          borderRadius: '6px',
          border: error ? '2px solid #ef4444' : '2px solid var(--border-color)',
          backgroundColor: 'var(--bg-surface)',
          color: 'var(--text-primary)',
          fontSize: '1rem',
          fontFamily: 'inherit',
          minHeight: '44px',
          width: '100%',
          ...style,
        }}
        className={`equilearn-input ${className}`}
        {...props}
      />
      {helperText && !error && (
        <span id={helperId} style={{ fontSize: '0.825rem', color: 'var(--text-muted)' }}>
          {helperText}
        </span>
      )}
      {error && (
        <span id={errorId} role="alert" style={{ fontSize: '0.85rem', color: '#dc2626', fontWeight: '500' }}>
          {error}
        </span>
      )}
    </div>
  );
};
