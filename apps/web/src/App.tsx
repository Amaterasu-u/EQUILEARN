import React from 'react';
import { AccessibilityProvider } from './context/AccessibilityContext';
import { AuthProvider } from './context/AuthContext';
import { AppShell } from './components/layout/AppShell';

export const App: React.FC = () => {
  return (
    <AccessibilityProvider>
      <AuthProvider>
        <AppShell />
      </AuthProvider>
    </AccessibilityProvider>
  );
};

