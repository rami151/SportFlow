import { renderToStaticMarkup } from 'react-dom/server';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { describe, expect, it } from 'vitest';
import { AuthProvider } from '../context/AuthContext';
import { AthletesPage } from '../pages/AthletesPage';
import { ClubsPage } from '../pages/ClubsPage';
import { CompetitionDetailPage } from '../pages/CompetitionDetailPage';
import { CompetitionsPage } from '../pages/CompetitionsPage';
import { LiveMatchPage } from '../pages/LiveMatchPage';
import { LoginPage } from '../pages/LoginPage';
import { NotificationsPage } from '../pages/NotificationsPage';
import { OverviewPage } from '../pages/OverviewPage';
import { RegisterPage } from '../pages/RegisterPage';

function renderRoute(initialEntry: string, element: React.ReactNode, routePath = '*') {
  return renderToStaticMarkup(
    <AuthProvider>
      <MemoryRouter initialEntries={[initialEntry]}>
        <Routes>
          <Route path={routePath} element={element} />
        </Routes>
      </MemoryRouter>
    </AuthProvider>,
  );
}

describe('SportFlow route smoke renders', () => {
  it('renders auth pages cleanly', () => {
    const loginHtml = renderRoute('/login', <LoginPage />, '/login');
    expect(loginHtml).toContain('Sign in');
    expect(loginHtml).toContain('SportFlow');

    const registerHtml = renderRoute('/register', <RegisterPage />, '/register');
    expect(registerHtml).toContain('Create account');
    expect(registerHtml).toContain('ORGANIZER');
  });

  it('renders all workspace pages cleanly without runtime errors', () => {
    expect(renderRoute('/', <OverviewPage />, '/')).toContain('Competitions Ledger');
    expect(renderRoute('/competitions', <CompetitionsPage />, '/competitions')).toContain('Scheduled Competitions');
    expect(renderRoute('/competitions/comp-1', <CompetitionDetailPage />, '/competitions/:id')).toContain(
      'Athlete Registrations',
    );
    expect(renderRoute('/live', <LiveMatchPage />, '/live')).toContain('Live Match Center');
    expect(renderRoute('/clubs', <ClubsPage />, '/clubs')).toContain('Registered Clubs');
    expect(renderRoute('/athletes', <AthletesPage />, '/athletes')).toContain('Athlete Directory');
    expect(renderRoute('/notifications', <NotificationsPage />, '/notifications')).toContain('RabbitMQ Event Feed');
  });
});
