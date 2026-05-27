import { BrowserRouter, Navigate, Outlet, Route, Routes } from 'react-router-dom'
import AuthBootstrap from './auth/AuthBootstrap'
import { AuthProvider } from './auth/AuthContext'
import { useAuth } from './auth/useAuth'
import AppLayout from './components/layout/AppLayout'
import CartPage from './pages/CartPage'
import LoginPage from './pages/LoginPage'
import OrdersPage from './pages/OrdersPage'
import RegisterPage from './pages/RegisterPage'
import RestaurantMenuPage from './pages/RestaurantMenuPage'
import RestaurantsPage from './pages/RestaurantsPage'
import './styles/app.css'

function RequireAuth() {
  const { auth } = useAuth()
  if (!auth?.token) return <Navigate to="/login" replace />
  return <Outlet />
}

function AppShell() {
  return (
    <AppLayout>
      <Outlet />
    </AppLayout>
  )
}

export default function App() {
  return (
    <AuthProvider>
      <AuthBootstrap />
      <BrowserRouter>
        <Routes>
          <Route element={<RequireAuth />}>
            <Route element={<AppShell />}>
              <Route path="/" element={<RestaurantsPage />} />
              <Route
                path="/restaurants/:restaurantId"
                element={<RestaurantMenuPage />}
              />
              <Route path="/cart" element={<CartPage />} />
              <Route path="/orders" element={<OrdersPage />} />
            </Route>
          </Route>

          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />

          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  )
}
