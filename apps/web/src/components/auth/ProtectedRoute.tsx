import React from 'react';
import { UserRole } from '@equilearn/contracts';
import { useAuth } from '../../context/AuthContext';
import { AuthPage } from '../../pages/AuthPage';
import { Card } from '../ui/Card';
import { Button } from '../ui/Button';
import { BionicText } from '../ui/BionicText';
import { ShieldAlert, LogOut } from 'lucide-react';

interface ProtectedRouteProps {
  allowedRoles?: UserRole[];
  children: React.ReactNode;
}

export const ProtectedRoute: React.FC<ProtectedRouteProps> = ({ allowedRoles, children }) => {
  const { currentUser, isAuthenticated, setIsLogoutConfirmOpen } = useAuth();

  if (!isAuthenticated || !currentUser) {
    return <AuthPage />;
  }

  if (allowedRoles && !allowedRoles.includes(currentUser.role)) {
    return (
      <div
        style={{
          display: 'flex',
          justifyContent: 'center',
          alignItems: 'center',
          minHeight: '60vh',
          padding: '24px 16px',
        }}
      >
        <Card style={{ maxWidth: '520px', width: '100%', textAlign: 'center', padding: '32px 24px' }}>
          <div
            style={{
              width: '64px',
              height: '64px',
              borderRadius: '50%',
              backgroundColor: 'rgba(239, 68, 68, 0.15)',
              color: 'var(--danger-color, #dc2626)',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              margin: '0 auto 16px auto',
            }}
          >
            <ShieldAlert size={36} aria-hidden="true" />
          </div>

          <h2 style={{ fontSize: '1.4rem', fontWeight: '700', marginBottom: '8px' }}>
            <BionicText>Access Restricted</BionicText>
          </h2>

          <p style={{ color: 'var(--text-muted)', lineHeight: '1.6', marginBottom: '24px' }}>
            <BionicText>
              {`This workspace requires the role of ${allowedRoles.join(' or ')}. You are currently signed in as ${currentUser.role} (${currentUser.fullName}).`}
            </BionicText>
          </p>

          <div style={{ display: 'flex', gap: '12px', justifyContent: 'center', flexWrap: 'wrap' }}>
            <Button
              variant="primary"
              onClick={() => setIsLogoutConfirmOpen(true)}
              aria-label="Sign out to switch to an authorized account"
            >
              <LogOut size={18} aria-hidden="true" />
              <span>Sign Out & Switch Account</span>
            </Button>
          </div>
        </Card>
      </div>
    );
  }

  return <>{children}</>;
};
