import React from 'react';
import { AccessibilityProvider } from './context/AccessibilityContext';
import { AppShell } from './components/layout/AppShell';

export const App: React.FC = () => {
  return (
    <AccessibilityProvider>
      <AppShell />
    </AccessibilityProvider>
  );
};
