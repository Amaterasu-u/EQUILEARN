import React, { HTMLAttributes } from 'react';

export interface CardProps extends HTMLAttributes<HTMLDivElement> {
  as?: 'article' | 'section' | 'div';
}

export const Card: React.FC<CardProps> = ({
  children,
  as: Component = 'article',
  className = '',
  style,
  ...props
}) => {
  return (
    <Component
      style={{
        backgroundColor: 'var(--bg-surface)',
        border: '1px solid var(--border-color)',
        borderRadius: '8px',
        padding: '24px',
        boxShadow: 'var(--card-shadow)',
        transition: 'border-color 0.15s ease, background-color 0.15s ease',
        ...style,
      }}
      className={`equilearn-card ${className}`}
      {...props}
    >
      {children}
    </Component>
  );
};
