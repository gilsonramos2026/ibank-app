import { lazy, Suspense } from "react";
import { Route, Routes } from "react-router-dom";
import { PageLoading } from "../components/ui";
import Login from "../pages/Login";
import Register from "../pages/Register";
import ForgotPassword from "../pages/ForgotPassword";
import NotFound from "../pages/NotFound";
import { RequireAuth } from "./RequireAuth";
import Layout from "../components/layout";

// as telas internas sao carregadas sob demanda (code splitting)
const Home = lazy(() => import("../pages/Home"));
const Accounts = lazy(() => import("../pages/Accounts"));
const Cards = lazy(() => import("../pages/Cards"));
const Transfer = lazy(() => import("../pages/Transfer"));
const Beneficiaries = lazy(() => import("../pages/Beneficiaries"));
const Exchange = lazy(() => import("../pages/Exchange"));
const Bills = lazy(() => import("../pages/Bills"));
const Deposit = lazy(() => import("../pages/Deposit"));
const Topup = lazy(() => import("../pages/Topup"));
const Withdraw = lazy(() => import("../pages/Withdraw"));
const Savings = lazy(() => import("../pages/Savings"));
const History = lazy(() => import("../pages/History"));
const Rates = lazy(() => import("../pages/Rates"));
const Branches = lazy(() => import("../pages/Branches"));
const Messages = lazy(() => import("../pages/Messages"));
const Settings = lazy(() => import("../pages/Settings"));

export function AppRoutes() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />
      <Route path="/forgot-password" element={<ForgotPassword />} />
      <Route
        element={
          <RequireAuth>
            <Suspense fallback={<PageLoading />}>
              <Layout />
            </Suspense>
          </RequireAuth>
        }
      >
        <Route index element={<Home />} />
        <Route path="accounts" element={<Accounts />} />
        <Route path="cards" element={<Cards />} />
        <Route path="transfer" element={<Transfer />} />
        <Route path="beneficiaries" element={<Beneficiaries />} />
        <Route path="exchange" element={<Exchange />} />
        <Route path="bills" element={<Bills />} />
        <Route path="deposit" element={<Deposit />} />
        <Route path="topup" element={<Topup />} />
        <Route path="withdraw" element={<Withdraw />} />
        <Route path="savings" element={<Savings />} />
        <Route path="history" element={<History />} />
        <Route path="rates" element={<Rates />} />
        <Route path="branches" element={<Branches />} />
        <Route path="messages" element={<Messages />} />
        <Route path="settings" element={<Settings />} />
        <Route path="*" element={<NotFound />} />
      </Route>
    </Routes>
  );
}
