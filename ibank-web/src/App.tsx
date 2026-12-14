import { lazy, Suspense, type ReactNode } from 'react';
import { Navigate, Route, Routes, useLocation } from 'react-router-dom';
import { PageLoading } from './components/ui';
import Login from './pages/Login';
import Register from './pages/Register';
import ForgotPassword from './pages/ForgotPassword';
import NotFound from './pages/NotFound';
import Layout from './components/layout/Layout';
import { useAuth } from './context/auth';
import Withdraw from './pages/Withdraw';

const Accounts = lazy(() => import('./pages/Accounts'));
const Transfer = lazy(() => import('./pages/Transfer'));
const Cards = lazy(() => import('./pages/Cards'));
const Messages = lazy(() => import('./pages/Messages'));
const Beneficiaries = lazy(() => import('./pages/Beneficiaries'));
const Exchange = lazy(() => import('./pages/Exchange'));
const Bills = lazy(() => import('./pages/Bills'));
const Topup = lazy(() => import('./pages/Topup'));
const Branches = lazy(() => import('./pages/Branches'));
const Savings = lazy(() => import('./pages/Savings'));
const Rates = lazy(() => import('./pages/Rates'));


function RequireAuth({ children }: { children: ReactNode }) {
  const { user, loading } = useAuth();
  const location = useLocation();

  if (loading) return <PageLoading />;
  if (!user) return <Navigate to="/login" replace state={{ from: location.pathname }} />;

  return children;
}

export default function App() {
  return (
    <Suspense fallback={<PageLoading />}>
      <Routes>
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />
        <Route path="/forgot-password" element={<ForgotPassword />} />

        <Route
          element={
            <RequireAuth>
              <Layout />
            </RequireAuth>
          }
        >
          <Route index element={<Accounts />} />
          <Route path="accounts" element={<Accounts />} />
          <Route path="cards" element={<Cards />} />
          <Route path="messages" element={<Messages />} />
          <Route path="*" element={<NotFound />} />
          <Route path="beneficiaries" element={<Beneficiaries />} />
          <Route path="transfer" element={<Transfer />} />
          <Route path="exchange" element={<Exchange />} />
          <Route path="bills" element={<Bills />} />
          <Route path="topup" element={<Topup />} />
          <Route path="branches" element={<Branches />} />
          <Route path="withdraw" element={<Withdraw />} />
          <Route path="savings" element={<Savings />} />
          <Route path="rates" element={<Rates />} />


        </Route>
      </Routes>
    </Suspense>
  );
}