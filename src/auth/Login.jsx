import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { motion } from 'framer-motion';
import { Phone, Mail, ChevronLeft, Users, Check } from 'lucide-react';
import { useLanguage } from '../context/LanguageContext';
import RetailerLogin from '../retailer/components/RetailerLogin';

const logo = '/logo rupiksha.png';

const Login = () => {
    const navigate = useNavigate();
    const { language: lang, setLanguage: setLang } = useLanguage();
    const [portalFormMode, setPortalFormMode] = useState('login');

    useEffect(() => {
        if (typeof window === 'undefined' || window.innerWidth < 768) return undefined;
        const prevHtml = document.documentElement.style.overflow;
        const prevBody = document.body.style.overflow;
        document.documentElement.style.overflow = 'hidden';
        document.body.style.overflow = 'hidden';
        return () => {
            document.documentElement.style.overflow = prevHtml;
            document.body.style.overflow = prevBody;
        };
    }, [portalFormMode]);

    return (
        <div className="min-h-dvh md:h-dvh md:max-h-[100dvh] overflow-x-clip md:overflow-hidden bg-white flex flex-col font-['Outfit',sans-serif]">
            <header className="shrink-0 bg-white/80 backdrop-blur-md px-4 sm:px-6 md:px-12 py-2.5 flex items-center justify-between gap-2 shadow-sm z-50 border-b border-slate-100">
                <motion.div
                    initial={{ opacity: 0, x: -20 }}
                    animate={{ opacity: 1, x: 0 }}
                    className="flex items-center gap-3 cursor-pointer"
                    onClick={() => navigate('/')}
                >
                    <img src={logo} alt="RUPIKSHA" style={{ height: '44px', width: 'auto' }} className="object-contain" />
                </motion.div>

                <div className="flex items-center gap-3 md:gap-5">
                    <div className="flex items-center bg-slate-100 rounded-full p-0.5">
                        <button
                            onClick={() => setLang('en')}
                            className={`px-3 py-1 rounded-full text-[9px] font-black uppercase tracking-widest transition-all ${
                                lang === 'en' ? 'bg-white text-blue-600 shadow-sm' : 'text-slate-400 hover:text-slate-600'
                            }`}
                        >
                            EN
                        </button>
                        <button
                            onClick={() => setLang('hi')}
                            className={`px-3 py-1 rounded-full text-[9px] font-black uppercase tracking-widest transition-all ${
                                lang === 'hi' ? 'bg-white text-blue-600 shadow-sm' : 'text-slate-400 hover:text-slate-600'
                            }`}
                        >
                            HI
                        </button>
                    </div>
                    <motion.button
                        whileHover={{ scale: 1.05 }}
                        whileTap={{ scale: 0.95 }}
                        onClick={() => navigate('/')}
                        className="bg-blue-50 text-blue-600 text-[9px] font-black uppercase tracking-widest px-3 py-1.5 rounded-full border border-blue-100 flex items-center gap-1.5 transition-all cursor-pointer"
                    >
                        <ChevronLeft size={12} />
                        Home
                    </motion.button>
                    <div className="hidden sm:flex flex-col text-[12px] font-bold text-slate-600 tracking-wide border-l border-slate-200 pl-4 space-y-0.5">
                        <span className="flex items-center gap-2 uppercase">
                            <Phone size={14} className="text-blue-600 fill-blue-50" strokeWidth={2.5} /> 0621-4008548 | 7004128310
                        </span>
                        <span className="flex items-center gap-2 lowercase">
                            <Mail size={14} className="text-blue-600 fill-blue-50" strokeWidth={2.5} /> customercare@rupiksha.com
                        </span>
                    </div>
                </div>
            </header>

            <main className="flex-1 min-h-0 flex flex-col md:flex-row md:overflow-hidden">
                <div className="w-full md:w-1/2 lg:w-[40%] p-4 sm:p-5 md:p-6 flex flex-col items-center bg-[#FFFBF2] min-h-0 md:overflow-y-auto overscroll-y-contain">
                    <motion.div
                        initial={{ opacity: 0, y: 20 }}
                        animate={{ opacity: 1, y: 0 }}
                        className="w-full max-w-[420px] space-y-3 md:space-y-4 my-auto py-3 sm:py-4"
                    >
                        <div className="space-y-1">
                            <h2 className="text-2xl md:text-3xl font-black text-slate-900 tracking-tight">
                                Welcome to <span className="text-blue-600">Rupiksha</span>
                            </h2>
                            <p className="text-xs font-semibold text-slate-500">
                                Sign in with your Mobile Number and Password to access Bharat BillPay (BBPS).
                            </p>
                        </div>

                        <div className="bg-white rounded-3xl shadow-2xl shadow-blue-100/50 border border-blue-50 overflow-hidden">
                            <div className="bg-blue-600 py-3 flex items-center justify-center">
                                <span className="text-white text-[10px] font-black uppercase tracking-[0.2em]">User Login</span>
                            </div>
                            <div className="p-4 sm:p-6 md:p-8">
                                <RetailerLogin onFormModeChange={setPortalFormMode} />
                            </div>
                        </div>
                    </motion.div>
                </div>

                <div className="hidden md:flex flex-1 min-h-0 bg-blue-50 relative overflow-hidden items-center justify-center p-8 md:p-10">
                    <div className="absolute inset-0">
                        <div className="absolute top-0 right-0 w-[40rem] h-[40rem] bg-blue-500/5 rounded-full blur-[100px] -mr-40 -mt-40" />
                        <div className="absolute bottom-0 left-0 w-[30rem] h-[30rem] bg-blue-400/5 rounded-full blur-[100px] -ml-20 -mb-20" />
                    </div>

                    <motion.div
                        initial={{ opacity: 0, scale: 0.95 }}
                        animate={{ opacity: 1, scale: 1 }}
                        transition={{ duration: 0.8 }}
                        className="relative z-10 w-full max-w-lg"
                    >
                        <div className="bg-white rounded-[2.5rem] p-8 md:p-10 shadow-2xl shadow-blue-900/5 border border-white space-y-5">
                            <div className="w-16 h-16 bg-gradient-to-br from-blue-500 to-indigo-600 rounded-2xl flex items-center justify-center shadow-lg shadow-blue-500/20">
                                <Users size={32} className="text-white" />
                            </div>

                            <div className="space-y-3">
                                <h3 className="text-3xl font-black text-slate-900 leading-tight">
                                    Simple, Fast BBPS<br />Bill Payments.
                                </h3>
                                <p className="text-slate-500 font-medium">
                                    Create your User ID directly with just mobile number and password — no OTP or documents required.
                                </p>
                            </div>

                            <div className="grid grid-cols-1 gap-3">
                                {[
                                    'Instant User ID Creation (Mobile + Password)',
                                    '34+ Bharat BillPay (BBPS) Bill Categories',
                                    'Real-Time BBPS Transaction History & Receipts',
                                    'Fast Bharat Connect (BBPS) Checkout Anytime'
                                ].map((f, i) => (
                                    <div key={i} className="flex items-center gap-4 bg-slate-50 rounded-2xl px-5 py-4 border border-slate-100">
                                        <div className="w-6 h-6 bg-blue-100 rounded-full flex items-center justify-center shrink-0">
                                            <Check size={14} className="text-blue-600" />
                                        </div>
                                        <span className="text-sm font-bold text-slate-700">{f}</span>
                                    </div>
                                ))}
                            </div>
                        </div>
                    </motion.div>
                </div>
            </main>
        </div>
    );
};

export default Login;
