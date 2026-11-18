import React, { forwardRef, ButtonHTMLAttributes } from 'react';

export interface ButtonProps extends ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: 'primary' | 'secondary' | 'outline' | 'ghost' | 'accent' | 'danger';
  size?: 'sm' | 'md' | 'lg';
  fullWidth?: boolean;
}

export const Button = forwardRef<HTMLButtonElement, ButtonProps>(
  ({ children, variant = 'primary', size = 'md', fullWidth = false, className = '', style, ...props }, ref) => {
    // Styles based on variant
    const baseStyles: React.CSSProperties = {
      fontFamily: 'inherit',
      fontWeight: '600',
      borderRadius: '6px',
      cursor: 'pointer',
      display: 'inline-flex',
      alignItems: 'center',
      justifyContent: 'center',
      gap: '8px',
      textDecoration: 'none',
      transition: 'background-color 0.15s ease, border-color 0.15s ease',
      width: fullWidth ? '100%' : 'auto',
      minHeight: '44px', // WCAG 2.2 AA target size compliance
      minWidth: '44px',
      ...style,
    };

    const sizeStyles: Record<'sm' | 'md' | 'lg', React.CSSProperties> = {
      sm: { padding: '6px 12px', fontSize: '0.875rem' },
      md: { padding: '10px 18px', fontSize: '1rem' },
      lg: { padding: '14px 24px', fontSize: '1.125rem' },
    };

    const variantStyles: Record<string, React.CSSProperties> = {
      primary: {
        backgroundColor: 'var(--primary-accent)',
        color: '#ffffff',
        border: '2px solid transparent',
      },
      secondary: {
        backgroundColor: 'var(--bg-surface-hover)',
        color: 'var(--text-primary)',
        border: '2px solid var(--border-color)',
      },
      outline: {
        backgroundColor: 'transparent',
        color: 'var(--primary-accent)',
        border: '2px solid var(--primary-accent)',
      },
      ghost: {
        backgroundColor: 'transparent',
        color: 'var(--text-primary)',
        border: '2px solid transparent',
      },
      accent: {
        backgroundColor: 'var(--primary-light)',
        color: 'var(--primary-accent)',
        border: '2px solid var(--border-color)',
      },
      danger: {
        backgroundColor: 'var(--danger-color, #dc2626)',
        color: '#ffffff',
        border: '2px solid transparent',
      },
    };

    return (
      <button
        ref={ref}
        style={{
          ...baseStyles,
          ...sizeStyles[size],
          ...variantStyles[variant],
        }}
        className={`equilearn-btn ${className}`}
        {...props}
      >
        {children}
      </button>
    );
  }
);

Button.displayName = 'Button';
