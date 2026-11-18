import React from 'react';
import { useAccessibility } from '../../context/AccessibilityContext';
import { useAuth } from '../../context/AuthContext';

interface BionicTextProps {
  children: React.ReactNode;
  className?: string;
  as?: 'p' | 'span' | 'h1' | 'h2' | 'h3' | 'div';
}

/**
 * BionicText Component
 * Dynamically converts plain text into fixation saccade anchors
 * strictly for student accounts when Bionic Reading is enabled.
 */
export const BionicText: React.FC<BionicTextProps> = ({ children, className = '', as: Component = 'span' }) => {
  const { settings } = useAccessibility();
  const { role } = useAuth();

  const textContent = typeof children === 'string' 
    ? children 
    : React.Children.toArray(children).map((c) => (typeof c === 'string' || typeof c === 'number' ? String(c) : '')).join('');

  // Bionic reading is strictly restricted to students
  if (role !== 'student' || !settings.bionicReading || !textContent) {
    return <Component className={className}>{children}</Component>;
  }

  // Tokenize words while preserving punctuation and spacing
  const words = textContent.split(/(\s+)/);

  return (
    <Component className={className}>
      {words.map((token, index) => {
        // If whitespace, return as is
        if (/^\s+$/.test(token)) {
          return token;
        }

        // Clean punctuation for index calculation
        const match = token.match(/^([a-zA-Z0-9]+)(.*)$/);
        if (!match) {
          return token;
        }

        const word = match[1];
        const punctuation = match[2] || '';

        // Calculate fixation anchor length (40-50% of the word)
        let boldLen = 1;
        if (word.length >= 7) {
          boldLen = Math.ceil(word.length * 0.45);
        } else if (word.length >= 4) {
          boldLen = Math.ceil(word.length * 0.5);
        } else if (word.length >= 2) {
          boldLen = 1;
        }

        const boldPart = word.slice(0, boldLen);
        const restPart = word.slice(boldLen);

        return (
          <React.Fragment key={index}>
            <b className="bionic-anchor">{boldPart}</b>
            {restPart}
            {punctuation}
          </React.Fragment>
        );
      })}
    </Component>
  );
};
