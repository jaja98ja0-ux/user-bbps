import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { motion } from 'framer-motion';
import {
  User, Phone, Lock, Eye, EyeOff, ArrowRight, ArrowLeft,
  CheckCircle2, AlertCircle, RefreshCw, ShieldCheck, Check
} from 'lucide-react';
import { authService } from '../services/apiService';
import { useAuth } from '../context/AuthContext';

const logo = '/logo rupiksha.png';

export default function RegisterWizard() {
  const navigate = useNavigate();
  const { login } = useAuth();

  const [fullName, setFullName] = useState('');
  const [mobile, setMobile] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [createdUser, setCreatedUser] = useState(null);

  const handleRegister = async (e) => {
    e.preventDefault();
    setError('');

    const cleanName = fullName.trim();
    if (cleanName.length < 2) {
      setError('Please enter your full name.');
      return;
    }

    const cleanMobile = mobile.replace(/\D/g, '').slice(-10);
    if (!/^[6-9]\d{9}$/.test(cleanMobile)) {
      setError('Please enter a valid 10-digit Indian mobile number.');
      return;
    }
    if (!password || password.length < 6) {
      setError('Password must be at least 6 characters.');
      return;
    }

    setLoading(true);
    try {
      const res = await authService.register({
        fullName: cleanName,
        mobile: cleanMobile,
        username: cleanMobile,
        password,
        role: 'RETAILER',
      });

      const loginRes = await login(cleanMobile, password, 'RETAILER', null);
      if (loginRes && loginRes.success) {
        navigate('/dashboard');
        return;
      }

      setCreatedUser(res || { fullName: cleanName, mobile: cleanMobile, username: cleanMobile });
    } catch (err) {
      setError(err?.message || 'Registration failed. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-dvh bg-slate-50 flex flex-col font-['Outfit',sans-serif]">
      <header className="w-full min-h-14 bg-white/95 backdrop-blur-md border-b border-slate-100 px-4 sm:px-8 py-2.5 flex items-center justify-between shadow-sm">
        <div className="flex items-center gap-3 cursor-pointer" onClick={() => navigate('/')}>
          <img src={logo} alt="RUPIKSHA" className="h-10 w-auto object-contain" />
        </div>
        <div className="flex items-center gap-3">
          <Link
            to="/login"
            className="text-xs font-black uppercase tracking-wider text-blue-600 hover:text-blue-700 px-3 py-1.5 rounded-full bg-blue-50 border border-blue-100"
          >
            User Login
          </Link>
          <button
            type="button"
            onClick={() => navigate('/')}
            className="text-xs font-black uppercase tracking-wider text-slate-600 hover:text-slate-900 flex items-center gap-1 cursor-pointer"
          >
            <ArrowLeft size={14} /> Home
          </button>
        </div>
      </header>

      <main className="flex-1 grid grid-cols-1 md:grid-cols-2 max-w-5xl w-full mx-auto items-center gap-8 p-4 sm:p-8">
        <motion.div
          initial={{ opacity: 0, y: 16 }}
          animate={{ opacity: 1, y: 0 }}
          className="bg-white rounded-3xl shadow-2xl shadow-blue-100/60 border border-slate-100 overflow-hidden"
        >
          <div className="bg-gradient-to-r from-blue-600 to-indigo-600 px-6 py-4 text-white">
            <p className="text-[10px] font-black uppercase tracking-[0.2em] text-blue-100">Instant Activation</p>
            <h1 className="text-xl sm:text-2xl font-black mt-0.5">Create User ID</h1>
          </div>

          <div className="p-6 sm:p-8">
            {createdUser ? (
              <div className="space-y-5 text-center py-4">
                <div className="w-16 h-16 rounded-2xl bg-emerald-50 text-emerald-600 flex items-center justify-center mx-auto">
                  <CheckCircle2 size={34} />
                </div>
                <div className="space-y-1">
                  <h2 className="text-xl font-black text-slate-900">User ID Created Successfully</h2>
                  <p className="text-sm text-slate-500">
                    Welcome, <span className="font-bold text-slate-800">{createdUser.fullName}</span>. Your User ID (
                    <span className="font-bold text-slate-800">{createdUser.mobile}</span>) is active with BBPS services enabled.
                  </p>
                </div>
                <button
                  type="button"
                  onClick={() => navigate('/login')}
                  className="w-full bg-blue-600 hover:bg-blue-700 text-white font-black py-3.5 rounded-2xl text-xs uppercase tracking-[0.2em] flex items-center justify-center gap-2 cursor-pointer"
                >
                  <span>Go to User Login</span>
                  <ArrowRight size={16} />
                </button>
              </div>
            ) : (
              <form onSubmit={handleRegister} className="space-y-5">
                <p className="text-xs font-semibold text-slate-500 bg-emerald-50 text-emerald-800 border border-emerald-200 rounded-2xl px-4 py-3 flex items-center gap-2">
                  <ShieldCheck size={16} className="shrink-0 text-emerald-600" />
                  <span>Direct registration with Full Name, Mobile Number &amp; Password — no OTP or document upload required.</span>
                </p>

                {error && (
                  <div className="p-3.5 rounded-2xl text-xs font-bold bg-rose-50 border border-rose-200 text-rose-700 flex items-center gap-2">
                    <AlertCircle size={16} className="shrink-0 text-rose-600" />
                    <span>{error}</span>
                  </div>
                )}

                <div className="space-y-1.5">
                  <label className="text-xs font-black uppercase tracking-wider text-slate-600">Full Name</label>
                  <div className="relative group">
                    <div className="absolute left-0 top-0 bottom-0 w-12 flex items-center justify-center text-slate-400 border-r border-slate-200 bg-slate-50/70 rounded-l-2xl group-focus-within:text-blue-600 group-focus-within:bg-blue-50">
                      <User size={18} />
                    </div>
                    <input
                      type="text"
                      maxLength={120}
                      placeholder="Enter your full name"
                      value={fullName}
                      onChange={(e) => setFullName(e.target.value)}
                      required
                      className="w-full pl-14 pr-4 py-3.5 bg-white border-2 border-slate-100 rounded-2xl focus:border-blue-500 outline-none text-sm font-bold text-slate-900"
                    />
                  </div>
                </div>

                <div className="space-y-1.5">
                  <label className="text-xs font-black uppercase tracking-wider text-slate-600">Mobile Number</label>
                  <div className="relative group">
                    <div className="absolute left-0 top-0 bottom-0 w-12 flex items-center justify-center text-slate-400 border-r border-slate-200 bg-slate-50/70 rounded-l-2xl group-focus-within:text-blue-600 group-focus-within:bg-blue-50">
                      <Phone size={18} />
                    </div>
                    <input
                      type="tel"
                      inputMode="numeric"
                      maxLength={10}
                      placeholder="Enter 10-digit mobile number"
                      value={mobile}
                      onChange={(e) => setMobile(e.target.value.replace(/\D/g, '').slice(0, 10))}
                      required
                      className="w-full pl-14 pr-4 py-3.5 bg-white border-2 border-slate-100 rounded-2xl focus:border-blue-500 outline-none text-sm font-bold text-slate-900"
                    />
                  </div>
                </div>

                <div className="space-y-1.5">
                  <label className="text-xs font-black uppercase tracking-wider text-slate-600">Password</label>
                  <div className="relative group">
                    <div className="absolute left-0 top-0 bottom-0 w-12 flex items-center justify-center text-slate-400 border-r border-slate-200 bg-slate-50/70 rounded-l-2xl group-focus-within:text-blue-600 group-focus-within:bg-blue-50">
                      <Lock size={18} />
                    </div>
                    <input
                      type={showPassword ? 'text' : 'password'}
                      minLength={6}
                      placeholder="Create password (min 6 characters)"
                      value={password}
                      onChange={(e) => setPassword(e.target.value)}
                      required
                      className="w-full pl-14 pr-12 py-3.5 bg-white border-2 border-slate-100 rounded-2xl focus:border-blue-500 outline-none text-sm font-bold text-slate-900"
                    />
                    <button
                      type="button"
                      onClick={() => setShowPassword(!showPassword)}
                      className="absolute right-0 top-0 bottom-0 w-12 flex items-center justify-center text-slate-400 hover:text-blue-600 cursor-pointer"
                    >
                      {showPassword ? <EyeOff size={18} /> : <Eye size={18} />}
                    </button>
                  </div>
                </div>

                <button
                  type="submit"
                  disabled={loading}
                  className="w-full bg-gradient-to-r from-blue-600 to-indigo-600 hover:from-blue-700 hover:to-indigo-700 text-white font-black py-4 rounded-2xl text-xs uppercase tracking-[0.2em] shadow-xl shadow-blue-500/20 flex items-center justify-center gap-2 transition-all active:scale-[0.98] disabled:opacity-60 cursor-pointer"
                >
                  {loading ? (
                    <>
                      <RefreshCw size={16} className="animate-spin" />
                      <span>Creating User ID...</span>
                    </>
                  ) : (
                    <>
                      <span>Create User ID &amp; Enter</span>
                      <ArrowRight size={16} />
                    </>
                  )}
                </button>

                <div className="text-center text-xs font-bold text-slate-500 pt-2 border-t border-slate-100">
                  Already have a User ID?{' '}
                  <Link to="/login" className="text-blue-600 hover:text-blue-700 underline">
                    Sign in here
                  </Link>
                </div>
              </form>
            )}
          </div>
        </motion.div>

        <div className="hidden md:flex flex-col space-y-5 bg-white/80 backdrop-blur rounded-3xl p-8 border border-slate-100 shadow-lg">
          <span className="inline-flex w-fit px-3 py-1 rounded-full bg-blue-50 text-blue-700 text-[10px] font-black uppercase tracking-widest border border-blue-100">
            Bharat BillPay (BBPS)
          </span>
          <h2 className="text-3xl font-black text-slate-900 leading-tight">
            Ready to Pay Bills in Under 10 Seconds.
          </h2>
          <p className="text-sm text-slate-600 leading-relaxed">
            No OTP verification, no KYC paperwork, and no waiting for approval. Your BBPS User ID activates immediately after entering your name, mobile number, and password.
          </p>
          <div className="space-y-3 pt-2">
            {[
              '34+ BBPS categories (Electricity, Mobile, DTH, FASTag, Credit Card, Loan & more)',
              'Live BBPS Transaction History & Printable Receipts',
              'Instant Bharat Connect (BBPS) Bill Fetch & Pay',
            ].map((item, idx) => (
              <div key={idx} className="flex items-start gap-3 text-sm font-bold text-slate-700">
                <div className="w-5 h-5 rounded-full bg-emerald-100 text-emerald-700 flex items-center justify-center shrink-0 mt-0.5">
                  <Check size={12} />
                </div>
                <span>{item}</span>
              </div>
            ))}
          </div>
        </div>
      </main>
    </div>
  );
}
