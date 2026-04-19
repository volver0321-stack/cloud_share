import type { ReactNode } from 'react';
import { BrowserRouter, Route, Routes } from 'react-router-dom';

import Dashboard from './pages/Dashboard';
import Upload from './pages/Upload';
import Myfiles from './pages/Myfiles';
import Subscribe from './pages/Subscribe';
import Transaction from './pages/Transaction';
import Useraccount from './pages/UserAccount';
import { ThemeProvider } from './components/theme-provider';
import Landing from './pages/Landing';
import { RedirectToSignIn, useAuth } from '@clerk/react';
import { Toaster } from 'react-hot-toast';
import { UserCreditProvider } from './context/UserCreditProvider';
import PublicFileView from './pages/PublicFileView';


const App = () => {
  const ProtectedRoute = ({ children }: { children: ReactNode }) => {
    const { isLoaded, isSignedIn } = useAuth();

    if (!isLoaded) {
      return null;
    }

    if (!isSignedIn) {
      return <RedirectToSignIn />;
    }

    return <>{children}</>;
  };

  return (
    <>
      <UserCreditProvider>
        <BrowserRouter>
          <Toaster />
          <ThemeProvider defaultTheme="light" storageKey="vite-ui-theme">
            <Routes>
              <Route path="/*" element={<Landing />} />
              <Route
                path="/dashboard"
                element={
                  <ProtectedRoute>
                    <Dashboard />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/upload"
                element={
                  <ProtectedRoute>
                    <Upload />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/myfiles"
                element={
                  <ProtectedRoute>
                    <Myfiles />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/myfile"
                element={
                  <ProtectedRoute>
                    <Myfiles />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/subscribe"
                element={
                  <ProtectedRoute>
                    <Subscribe />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/subscription"
                element={
                  <ProtectedRoute>
                    <Subscribe />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/subscription/success"
                element={
                  <ProtectedRoute>
                    <Subscribe />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/transaction"
                element={
                  <ProtectedRoute>
                    <Transaction />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/useraccount"
                element={
                  <ProtectedRoute>
                    <Useraccount />
                  </ProtectedRoute>
                }
              />
              <Route path="/file/:fileId" element={<PublicFileView />} />
            </Routes>
          </ThemeProvider>
        </BrowserRouter>
      </UserCreditProvider>
    </>
  );
};

export default App;
