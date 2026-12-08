import { BACKEND_URL } from './config';

const BASE_URL = BACKEND_URL;

const getToken = () => localStorage.getItem('rupiksha_token');

export const apiFetch = async (endpoint, options = {}) => {
  const token = getToken();
  const res = await fetch(`${BASE_URL}${endpoint}`, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...options.headers,
    },
  });

  const isAuthEndpoint = endpoint.startsWith('/auth/');
  if (!isAuthEndpoint && res.status === 401) {
    localStorage.removeItem('rupiksha_token');
    localStorage.removeItem('rupiksha_refresh_token');
    localStorage.removeItem('rupiksha_user');
    window.location.href = '/login';
    return;
  }

  const text = await res.text();
  let body = null;
  try { body = text ? JSON.parse(text) : null; } catch { body = null; }

  if (!res.ok) {
    let msg = body?.message || body?.error || `API Error: ${res.status}`;
    if (body?.errors && typeof body.errors === 'object') {
      const fieldErrors = Object.entries(body.errors)
        .map(([f, m]) => `${f}: ${m}`)
        .join(', ');
      if (fieldErrors) msg = `${msg} — ${fieldErrors}`;
    }
    throw new Error(msg);
  }
  return body || {};
};

export const authService = {
  login: (username, password) =>
    apiFetch('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ username, password }),
    }),
  register: (userData) =>
    apiFetch('/auth/register', {
      method: 'POST',
      body: JSON.stringify(userData),
    }),
  logout: () => {
    localStorage.removeItem('rupiksha_token');
    localStorage.removeItem('rupiksha_refresh_token');
    localStorage.removeItem('rupiksha_user');
    return Promise.resolve({ success: true });
  },
};

export const bbpsService = {
  getOperators: () => apiFetch('/bbps/operators'),
  getPlans: (billerId, circle) =>
    apiFetch(`/bbps/plans?billerId=${encodeURIComponent(billerId)}&circle=${encodeURIComponent(circle || '')}`),
  recharge: (data) => {
    const idempotencyKey = data.idempotencyKey || `BBPS-${Date.now()}-${Math.random().toString(36).substring(2, 9).toUpperCase()}`;
    return apiFetch('/bbps/recharge', {
      method: 'POST',
      headers: { 'X-Idempotency-Key': idempotencyKey },
      body: JSON.stringify({ ...data, idempotencyKey }),
    });
  },
  getStatus: (txnId) => apiFetch(`/bbps/status/${encodeURIComponent(txnId)}`),
  status: (txnId) => apiFetch(`/bbps/status/${encodeURIComponent(txnId)}`),
  reconcileStatus: (txnId) =>
    apiFetch(`/bbps/reconcile/${encodeURIComponent(txnId)}`, { method: 'POST' }),
  getHistory: (params = {}) => {
    const query = new URLSearchParams();
    Object.entries(params).forEach(([k, v]) => {
      if (v !== undefined && v !== null && v !== '') {
        query.append(k, v);
      }
    });
    return apiFetch(`/bbps/history?${query.toString()}`);
  },
  getElectricityBillers: (state) =>
    apiFetch(`/bbps/electricity/billers${state ? `?state=${encodeURIComponent(state)}` : ''}`),
  fetchElectricityBill: (payload) =>
    apiFetch('/bbps/electricity/fetch', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  payElectricityBill: (data) => {
    const idempotencyKey = data.idempotencyKey || `BBPS-EL-${Date.now()}-${Math.random().toString(36).substring(2, 9).toUpperCase()}`;
    return apiFetch('/bbps/electricity/pay', {
      method: 'POST',
      headers: { 'X-Idempotency-Key': idempotencyKey },
      body: JSON.stringify({ ...data, idempotencyKey }),
    });
  },
  getLoanBillers: (search) =>
    apiFetch(`/bbps/loan/billers${search ? `?search=${encodeURIComponent(search)}` : ''}`),
  fetchLoanBill: (payload) =>
    apiFetch('/bbps/loan/fetch', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  payLoanBill: (data) => {
    const idempotencyKey = data.idempotencyKey || `BBPS-LN-${Date.now()}-${Math.random().toString(36).substring(2, 9).toUpperCase()}`;
    return apiFetch('/bbps/loan/pay', {
      method: 'POST',
      headers: { 'X-Idempotency-Key': idempotencyKey },
      body: JSON.stringify({ ...data, idempotencyKey }),
    });
  },
  getCreditCardBillers: (search) =>
    apiFetch(`/bbps/credit-card/billers${search ? `?search=${encodeURIComponent(search)}` : ''}`),
  fetchCreditCardBill: (payload) =>
    apiFetch('/bbps/credit-card/fetch', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  payCreditCardBill: (data) => {
    const idempotencyKey = data.idempotencyKey || `BBPS-CC-${Date.now()}-${Math.random().toString(36).substring(2, 9).toUpperCase()}`;
    return apiFetch('/bbps/credit-card/pay', {
      method: 'POST',
      headers: { 'X-Idempotency-Key': idempotencyKey },
      body: JSON.stringify({ ...data, idempotencyKey }),
    });
  },
  getFastagBillers: (search) =>
    apiFetch(`/bbps/fastag/billers${search ? `?search=${encodeURIComponent(search)}` : ''}`),
  fetchFastagBill: (payload) =>
    apiFetch('/bbps/fastag/fetch', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  payFastagBill: (data) => {
    const idempotencyKey = data.idempotencyKey || `BBPS-FT-${Date.now()}-${Math.random().toString(36).substring(2, 9).toUpperCase()}`;
    return apiFetch('/bbps/fastag/pay', {
      method: 'POST',
      headers: { 'X-Idempotency-Key': idempotencyKey },
      body: JSON.stringify({ ...data, idempotencyKey }),
    });
  },
  getAgentCollectionBillers: (search) =>
    apiFetch(`/bbps/agent-collection/billers${search ? `?search=${encodeURIComponent(search)}` : ''}`),
  fetchAgentCollectionBill: (payload) =>
    apiFetch('/bbps/agent-collection/fetch', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  payAgentCollectionBill: (data) => {
    const idempotencyKey = data.idempotencyKey || `BBPS-AC-${Date.now()}-${Math.random().toString(36).substring(2, 9).toUpperCase()}`;
    return apiFetch('/bbps/agent-collection/pay', {
      method: 'POST',
      headers: { 'X-Idempotency-Key': idempotencyKey },
      body: JSON.stringify({ ...data, idempotencyKey }),
    });
  },
};
