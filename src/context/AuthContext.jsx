import { createContext, useContext, useState, useEffect } from 'react';
import { authService } from '../services/apiService';
import { BACKEND_URL } from '../services/config';

const AuthContext = createContext({
  user: null,
  setUser: () => {},
  permissions: [],
  loading: true,
  login: async () => ({ success: false }),
  logout: () => {},
  hasPermission: () => true,
  getToken: () => null,
});

const LOGOUT_TIMEOUT = 120 * 60 * 1000; // 2 hours

const normalizeUserSession = (rawUser) => {
  if (!rawUser || typeof rawUser !== 'object') return null;
  const roles = Array.isArray(rawUser.roles)
    ? rawUser.roles.map((r) => String(typeof r === 'string' ? r : r?.name || '').replace(/^ROLE_/i, '').toUpperCase()).filter(Boolean)
    : [];
  const role = roles[0] || String(rawUser.role || 'RETAILER').replace(/^ROLE_/i, '').toUpperCase();
  return {
    ...rawUser,
    roles: roles.length ? roles : [role],
    role,
  };
};

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    try {
      const token = localStorage.getItem('rupiksha_token');
      const savedUser = localStorage.getItem('rupiksha_user');
      const lastActivity = localStorage.getItem('last_activity');
      if (token && savedUser) {
        const parsed = normalizeUserSession(JSON.parse(savedUser));
        if (parsed) {
          const elapsed = lastActivity ? Date.now() - parseInt(lastActivity, 10) : 0;
          if (elapsed >= LOGOUT_TIMEOUT) {
            logout();
          } else {
            setUser(parsed);
          }
        } else {
          logout();
        }
      }
    } catch {
      logout();
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    const PING_URL = `${BACKEND_URL}/health`;
    const ping = () => {
      if (typeof document !== 'undefined' && document.visibilityState === 'hidden') return;
      fetch(PING_URL).catch(() => {});
    };
    ping();
    const interval = setInterval(ping, 300000);
    return () => clearInterval(interval);
  }, []);

  useEffect(() => {
    if (!user) return;
    const handleActivity = () => localStorage.setItem('last_activity', Date.now().toString());
    window.addEventListener('mousemove', handleActivity);
    window.addEventListener('keydown', handleActivity);
    window.addEventListener('click', handleActivity);
    handleActivity();

    const interval = setInterval(() => {
      const last = parseInt(localStorage.getItem('last_activity') || '0', 10);
      if (Date.now() - last >= LOGOUT_TIMEOUT) {
        logout();
      }
    }, 30000);

    return () => {
      window.removeEventListener('mousemove', handleActivity);
      window.removeEventListener('keydown', handleActivity);
      window.removeEventListener('click', handleActivity);
      clearInterval(interval);
    };
  }, [user]);

  const login = async (username, password) => {
    try {
      const res = await authService.login(username, password);
      const token = res?.accessToken || res?.token;
      const rawUser = res?.user;
      if (!token || !rawUser) {
        return { success: false, message: res?.message || 'Invalid mobile number or password' };
      }
      const normalized = normalizeUserSession(rawUser);
      localStorage.setItem('rupiksha_token', token);
      if (res.refreshToken) {
        localStorage.setItem('rupiksha_refresh_token', res.refreshToken);
      }
      localStorage.setItem('rupiksha_user', JSON.stringify(normalized));
      localStorage.setItem('last_activity', Date.now().toString());
      setUser(normalized);
      return { success: true, user: normalized };
    } catch (err) {
      return { success: false, message: err?.message || 'Invalid mobile number or password' };
    }
  };

  const logout = () => {
    authService.logout();
    localStorage.removeItem('last_activity');
    setUser(null);
  };

  const getToken = () => localStorage.getItem('rupiksha_token');

  return (
    <AuthContext.Provider
      value={{
        user,
        setUser,
        permissions: [],
        loading,
        login,
        logout,
        hasPermission: () => true,
        getToken,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};
