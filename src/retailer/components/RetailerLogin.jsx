import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import {
    Eye, EyeOff, Smartphone, Lock, ArrowRight, AlertCircle, RefreshCw, Users
} from 'lucide-react';
import { useAuth } from '../../context/AuthContext';

const RetailerLogin = ({ onFormModeChange }) => {
    const { login } = useAuth();
    const navigate = useNavigate();

    useEffect(() => {
        onFormModeChange?.('login');
    }, [onFormModeChange]);

    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [showPassword, setShowPassword] = useState(false);
    const [loginError, setLoginError] = useState('');
    const [isLoading, setIsLoading] = useState(false);

    const handleLogin = async (e) => {
        e.preventDefault();
        setLoginError('');
        setIsLoading(true);

        try {
            localStorage.removeItem('rupiksha_imp_token');
            localStorage.removeItem('rupiksha_imp_user');

            const res = await login(username.trim(), password, 'RETAILER', null);
            if (res && res.success) {
                navigate('/dashboard');
            } else {
                setLoginError(res?.message || 'Invalid mobile number or password');
            }
        } catch (err) {
            setLoginError(err.message || 'Invalid mobile number or password');
        } finally {
            setIsLoading(false);
        }
    };

    return (
        <div className="space-y-5">
            {loginError && (
                <div className="p-4 rounded-2xl text-xs font-bold bg-rose-50 border border-rose-200 text-rose-700 text-center flex items-center justify-center gap-2">
                    <AlertCircle className="w-4 h-4 shrink-0 text-rose-600" />
                    <span>{loginError}</span>
                </div>
            )}

            <form onSubmit={handleLogin} className="space-y-4">
                <div className="relative group">
                    <div className="absolute left-0 top-0 bottom-0 w-12 flex items-center justify-center text-slate-400 border-r border-slate-200 bg-slate-50/50 rounded-l-2xl group-focus-within:text-blue-600 group-focus-within:bg-blue-50 transition-colors">
                        <Smartphone size={18} />
                    </div>
                    <input
                        type="text"
                        placeholder="Mobile Number / User ID"
                        value={username}
                        onChange={(e) => setUsername(e.target.value)}
                        required
                        className="w-full pl-14 pr-4 py-3.5 bg-white border-2 border-slate-100 rounded-2xl focus:border-blue-500 outline-none text-sm font-bold text-slate-900 transition-all"
                    />
                </div>

                <div className="relative group">
                    <div className="absolute left-0 top-0 bottom-0 w-12 flex items-center justify-center text-slate-400 border-r border-slate-200 bg-slate-50/50 rounded-l-2xl group-focus-within:text-blue-600 group-focus-within:bg-blue-50 transition-colors">
                        <Lock size={18} />
                    </div>
                    <input
                        type={showPassword ? 'text' : 'password'}
                        placeholder="Password"
                        value={password}
                        onChange={(e) => setPassword(e.target.value)}
                        required
                        className="w-full pl-14 pr-12 py-3.5 bg-white border-2 border-slate-100 rounded-2xl focus:border-blue-500 outline-none text-sm font-bold text-slate-900 transition-all"
                    />
                    <button
                        type="button"
                        onClick={() => setShowPassword(!showPassword)}
                        className="absolute right-0 top-0 bottom-0 w-12 flex items-center justify-center text-slate-400 hover:text-blue-600 cursor-pointer"
                    >
                        {showPassword ? <EyeOff size={18} /> : <Eye size={18} />}
                    </button>
                </div>

                <button
                    type="submit"
                    disabled={isLoading}
                    className="w-full bg-gradient-to-r from-blue-600 to-blue-700 hover:from-blue-700 hover:to-blue-800 text-white font-black py-4 rounded-2xl text-xs uppercase tracking-[0.2em] shadow-xl shadow-blue-500/20 flex items-center justify-center gap-3 transition-all active:scale-[0.98] disabled:opacity-60 cursor-pointer"
                >
                    {isLoading ? (
                        <>
                            <RefreshCw className="w-4 h-4 animate-spin shrink-0" />
                            <span>Signing in...</span>
                        </>
                    ) : (
                        <>
                            <span>Login to Dashboard</span>
                            <ArrowRight size={16} className="shrink-0" />
                        </>
                    )}
                </button>

                <div className="pt-2.5 border-t border-slate-100 flex items-center justify-between gap-2 text-xs font-bold">
                    <button
                        type="button"
                        onClick={() => navigate('/register')}
                        className="text-blue-600 hover:text-blue-700 uppercase tracking-wider flex items-center gap-1.5 cursor-pointer"
                    >
                        <Users size={14} className="shrink-0" />
                        <span>New User? Create User ID</span>
                    </button>
                    <button
                        type="button"
                        onClick={() => navigate('/')}
                        className="text-slate-500 hover:text-blue-600 uppercase tracking-wider cursor-pointer"
                    >
                        Homepage
                    </button>
                </div>
            </form>
        </div>
    );
};

export default RetailerLogin;
