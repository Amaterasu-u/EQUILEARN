import React, { useState, forwardRef } from 'react';
import { Eye, EyeOff } from 'lucide-react';

export interface PasswordInputProps extends React.InputHTMLAttributes<HTMLInputElement> {
  label: string;
  id: string;
  error?: string;
  helperText?: string;
}

export const PasswordInput = forwardRef<HTMLInputElement, PasswordInputProps>(
  ({ label, id, error, helperText, className = '', ...props }, ref) => {
    const [showPassword, setShowPassword] = useState(false);
    const errorId = `${id}-error`;
    const helperId = `${id}-helper`;

    return (
      <div style={{ display: 'flex', flexDirection: 'column', gap: '6px', width: '100%' }}>
        <label
          htmlFor={id}
          style={{
            fontSize: '0.95rem',
            fontWeight: '600',
            color: 'var(--text-primary)',
          }}
        >
          {label}
        </label>

        <div style={{ position: 'relative', display: 'flex', alignItems: 'center' }}>
          <input
            ref={ref}
            id={id}
            type={showPassword ? 'text' : 'password'}
            aria-invalid={Boolean(error)}
            aria-describedby={error ? errorId : helperText ? helperId : undefined}
            style={{
              width: '100%',
              minHeight: '44px',
              padding: '10px 48px 10px 14px',
              fontSize: '1rem',
              fontFamily: 'inherit',
              borderRadius: '6px',
              border: error ? '2px solid var(--danger-color, #dc2626)' : '1px solid var(--border-color)',
              backgroundColor: 'var(--bg-surface)',
              color: 'var(--text-primary)',
              outline: 'none',
              boxSizing: 'border-box',
            }}
            className={`focus-ring ${className}`}
            {...props}
          />

          <button
            type="button"
            onClick={() => setShowPassword(!showPassword)}
            aria-label={showPassword ? `Hide password for ${label}` : `Show password for ${label}`}
            aria-pressed={showPassword}
            style={{
              position: 'absolute',
              right: '2px',
              top: '50%',
              transform: 'translateY(-50%)',
              width: '42px',
              height: '42px',
              minWidth: '42px',
              minHeight: '42px',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              backgroundColor: 'transparent',
              border: 'none',
              borderRadius: '4px',
              cursor: 'pointer',
              color: 'var(--text-muted)',
            }}
            className="focus-ring"
          >
            {showPassword ? <EyeOff size={20} aria-hidden="true" /> : <Eye size={20} aria-hidden="true" />}
          </button>
        </div>

        {error && (
          <span
            id={errorId}
            role="alert"
            style={{
              fontSize: '0.85rem',
              color: 'var(--danger-color, #dc2626)',
              fontWeight: '500',
            }}
          >
            {error}
          </span>
        )}

        {helperText && !error && (
          <span
            id={helperId}
            style={{
              fontSize: '0.82rem',
              color: 'var(--text-muted)',
            }}
          >
            {helperText}
          </span>
        )}
      </div>
    );
  }
);

PasswordInput.displayName = 'PasswordInput';
