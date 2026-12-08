import React, { useState } from 'react';
import { Bell, ChevronDown, Menu, LogOut } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { useNavigate } from 'react-router-dom';
import { motion, AnimatePresence } from 'framer-motion';

const Header = ({ onLogout, onMenuClick }) => {
    const navigate = useNavigate();
    const { user: currentUser } = useAuth();
    const [showProfileMenu, setShowProfileMenu] = useState(false);
    const [showNotifications, setShowNotifications] = useState(false);

    const userDisplayName = currentUser?.fullName || currentUser?.name || currentUser?.businessName || currentUser?.username || currentUser?.mobile || 'User';

    const getInitials = () => {
        return String(userDisplayName).split(' ').filter(Boolean).map(n => n[0]).join('').slice(0, 2).toUpperCase() || 'U';
    };

    return (
        <header className="fixed top-0 left-0 right-0 h-[72px] sm:h-[76px] bg-white border-b border-slate-200 shadow-sm z-[60] font-['Inter',sans-serif]">
            <div className="h-full flex items-center justify-between px-2 sm:px-4 md:px-5 gap-1.5 sm:gap-3 min-w-0">
                <div className="flex items-center gap-1.5 sm:gap-3 min-w-0 shrink-0">
                    <button
                        type="button"
                        onClick={onMenuClick}
                        aria-label="Open navigation menu"
                        className="p-1.5 sm:p-2 hover:bg-slate-100 rounded-xl lg:hidden text-slate-600 transition-colors border border-slate-200 shrink-0"
                    >
                        <Menu size={18} />
                    </button>
                    <button type="button" onClick={() => navigate('/dashboard')} className="flex items-center shrink-0">
                        <p className="text-xs min-[380px]:text-sm sm:text-[15px] font-black text-blue-700 tracking-wider">RUPIKSHA</p>
                    </button>
                </div>

                <div className="hidden md:flex flex-1 justify-center px-4 min-w-0">
                    <div className="w-full max-w-[560px] bg-blue-50 border border-blue-100 rounded-2xl px-5 py-2.5 text-center">
                        <p className="text-[13px] font-black text-slate-700 truncate">
                            Welcome <span className="text-blue-700">{userDisplayName}</span> to Rupiksha User Portal
                        </p>
                    </div>
                </div>

                <div className="flex items-center gap-1.5 sm:gap-3 shrink-0 min-w-0">
                    <div className="relative shrink-0">
                        <button
                            type="button"
                            aria-label="Notifications"
                            className="relative cursor-pointer p-1.5 sm:p-2 rounded-full border border-slate-200 hover:bg-slate-100 transition-colors"
                            onClick={() => { setShowNotifications(!showNotifications); setShowProfileMenu(false); }}
                        >
                            <Bell size={17} className="text-slate-500" />
                        </button>
                        <AnimatePresence>
                            {showNotifications && (
                                <>
                                    <div className="fixed inset-0 z-40" onClick={() => setShowNotifications(false)} />
                                    <motion.div
                                        initial={{ opacity: 0, y: 15, scale: 0.95 }}
                                        animate={{ opacity: 1, y: 0, scale: 1 }}
                                        exit={{ opacity: 0, y: 15, scale: 0.95 }}
                                        className="fixed sm:absolute right-2 sm:right-0 top-[74px] sm:top-auto sm:mt-3 w-[calc(100vw-1rem)] sm:w-72 max-w-[320px] bg-white rounded-[24px] shadow-[0_20px_50px_rgba(0,0,0,0.15)] border border-slate-200 z-50 overflow-hidden"
                                    >
                                        <div className="p-4 border-b border-slate-100 bg-slate-50/50">
                                            <h3 className="text-sm font-black text-slate-800 uppercase tracking-widest">Notifications</h3>
                                        </div>
                                        <div className="flex flex-col items-center justify-center py-10">
                                            <p className="text-xs font-bold text-slate-400 uppercase tracking-widest text-center">No Notifications Yet</p>
                                        </div>
                                    </motion.div>
                                </>
                            )}
                        </AnimatePresence>
                    </div>

                    <div className="relative shrink-0">
                        <motion.button
                            whileHover={{ scale: 1.02 }}
                            onClick={() => setShowProfileMenu(!showProfileMenu)}
                            aria-label="Open user menu"
                            className="flex items-center gap-1 sm:gap-2 cursor-pointer bg-slate-50 border border-slate-200 pl-1 pr-2 sm:pl-1.5 sm:pr-4 py-1 sm:py-1.5 rounded-full transition-all hover:bg-slate-100 shadow-sm"
                        >
                            <div className="w-7 h-7 sm:w-9 sm:h-9 rounded-full bg-gradient-to-br from-blue-400 to-indigo-600 p-0.5 shadow-sm shrink-0">
                                <div className="w-full h-full rounded-full bg-white overflow-hidden flex items-center justify-center">
                                    <span className="text-[10px] font-black text-slate-800 uppercase">{getInitials()}</span>
                                </div>
                            </div>
                            <div className="hidden md:block text-left">
                                <span className="text-sm font-black text-slate-800 tracking-tight block">{userDisplayName.split(' ')[0]}</span>
                                <span className="text-[10px] font-bold text-slate-400 uppercase tracking-tighter">User</span>
                            </div>
                            <ChevronDown size={13} className={`text-slate-400 transition-transform duration-300 ${showProfileMenu ? 'rotate-180 text-blue-600' : ''}`} />
                        </motion.button>

                        <AnimatePresence>
                            {showProfileMenu && (
                                <>
                                    <div className="fixed inset-0 z-40" onClick={() => setShowProfileMenu(false)} />
                                    <motion.div
                                        initial={{ opacity: 0, y: 15, scale: 0.95 }}
                                        animate={{ opacity: 1, y: 0, scale: 1 }}
                                        exit={{ opacity: 0, y: 15, scale: 0.95 }}
                                        className="fixed sm:absolute right-2 sm:right-0 top-[74px] sm:top-auto sm:mt-3 w-[calc(100vw-1rem)] sm:w-64 max-w-[280px] bg-white rounded-[24px] shadow-[0_20px_50px_rgba(0,0,0,0.15)] border border-slate-200 z-50 overflow-hidden"
                                    >
                                        <div className="p-2">
                                            <div className="px-5 py-5 bg-slate-50 rounded-t-[20px] mb-2 border-b border-slate-100 flex items-center gap-3">
                                                <div className="w-10 h-10 rounded-full bg-gradient-to-br from-blue-400 to-indigo-600 p-0.5 shadow-sm shrink-0">
                                                    <div className="w-full h-full rounded-full bg-white overflow-hidden flex items-center justify-center">
                                                        <span className="text-[11px] font-black text-blue-700 uppercase">{getInitials()}</span>
                                                    </div>
                                                </div>
                                                <div className="min-w-0 flex-1">
                                                    <p className="text-[10px] font-black text-blue-600 uppercase tracking-widest mb-0.5">Session Active</p>
                                                    <p className="text-sm font-black text-slate-800 truncate">{userDisplayName}</p>
                                                    <p className="text-[11px] font-bold text-slate-400 mt-0.5 truncate">{currentUser?.username || currentUser?.mobile}</p>
                                                </div>
                                            </div>
                                            <div className="px-1">
                                                <button
                                                    type="button"
                                                    onClick={() => { setShowProfileMenu(false); onLogout?.(); }}
                                                    className="w-full flex items-center gap-3 px-4 py-3 rounded-xl hover:bg-slate-50 transition-colors group cursor-pointer"
                                                >
                                                    <div className="p-2 rounded-lg text-rose-600 bg-rose-50 group-hover:scale-110 transition-transform">
                                                        <LogOut size={16} />
                                                    </div>
                                                    <span className="text-[11px] font-bold text-slate-700 uppercase tracking-tight">Sign Out</span>
                                                </button>
                                            </div>
                                        </div>
                                    </motion.div>
                                </>
                            )}
                        </AnimatePresence>
                    </div>
                </div>
            </div>
        </header>
    );
};

export default Header;
