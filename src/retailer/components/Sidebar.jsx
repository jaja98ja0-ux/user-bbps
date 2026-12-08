import React from 'react';
import { Zap, History, LogOut, Lock, Unlock, X } from 'lucide-react';
import { motion } from 'framer-motion';
import { useAuth } from '../../context/AuthContext';
import mainLogo from '../../assets/logo rupiksha transprent.png';
import { useMediaQuery } from '../../hooks/useMediaQuery';

const MenuItem = ({ item, isActive, onClick, isSidebarOpen }) => (
    <div className="px-1.5">
        <motion.div
            whileTap={{ scale: 0.98 }}
            onClick={onClick}
            className={`flex items-center ${isSidebarOpen ? 'justify-start px-2.5' : 'justify-center px-0'} py-2.5 my-1 cursor-pointer group transition-all duration-200 rounded-xl relative border ${
                isActive
                    ? 'bg-slate-950 text-white border-slate-900 shadow-sm'
                    : 'border-transparent text-slate-950 hover:bg-gradient-to-r hover:from-blue-50/90 hover:via-indigo-50/80 hover:to-purple-50/80 hover:text-indigo-950 hover:border-indigo-100/80 hover:shadow-xs'
            }`}
            title={!isSidebarOpen ? item.label : undefined}
        >
            <div className={`flex items-center ${isSidebarOpen ? 'space-x-2.5' : 'justify-center'} relative z-10 w-full min-w-0`}>
                {item.iconColor ? (
                    <div className={`p-1.5 rounded-lg shrink-0 transition-all duration-200 ${isActive ? 'bg-white/20 text-white ring-1 ring-white/30' : item.iconColor} group-hover:scale-105`}>
                        <item.icon size={16} strokeWidth={2.5} />
                    </div>
                ) : (
                    <div className={`shrink-0 transition-all duration-200 ${isActive ? 'text-white' : 'text-slate-950 group-hover:text-blue-600'} group-hover:scale-105`}>
                        <item.icon size={19} strokeWidth={isActive ? 2.5 : 2.2} />
                    </div>
                )}

                {isSidebarOpen && (
                    <span className={`font-black text-[13px] tracking-tight truncate flex-1 ${isActive ? 'text-white' : 'text-slate-950 group-hover:text-indigo-950'}`}>
                        {item.label}
                    </span>
                )}
            </div>
        </motion.div>
    </div>
);

const Sidebar = ({ activeTab, setActiveTab, showMobileSidebar, onCloseMobile, isLocked = true, setIsLocked, isHovered = false, setIsHovered }) => {
    const isDesktop = useMediaQuery('(min-width: 1024px)');
    const { user: currentUser } = useAuth();

    const isExpanded = !isDesktop || isLocked || isHovered;

    const toggleLock = (e) => {
        e.stopPropagation();
        const next = !isLocked;
        if (setIsLocked) setIsLocked(next);
        try {
            localStorage.setItem('rupiksha_sidebar_locked', String(next));
        } catch (err) {}
    };

    const navItems = [
        {
            id: 'bharat_connect',
            label: 'BBPS Services',
            icon: Zap,
            iconColor: 'bg-gradient-to-tr from-blue-600 via-indigo-600 to-purple-600 text-white shadow-sm',
        },
        { id: 'bbps_history', label: 'BBPS History', icon: History },
        { id: 'logout', label: 'Sign Out', icon: LogOut },
    ];

    const getInitials = () => {
        const name = currentUser?.fullName || currentUser?.name || currentUser?.businessName;
        if (name) {
            return name.split(' ').filter(Boolean).map(n => n[0]).join('').slice(0, 2).toUpperCase();
        }
        return currentUser?.mobile?.slice(-2) || 'U';
    };

    return (
        <motion.aside
            onMouseEnter={() => isDesktop && setIsHovered && setIsHovered(true)}
            onMouseLeave={() => isDesktop && setIsHovered && setIsHovered(false)}
            initial={false}
            animate={{
                width: isDesktop ? (isExpanded ? 218 : 56) : 256,
                x: isDesktop ? 0 : (showMobileSidebar ? 0 : -270)
            }}
            transition={{ type: 'spring', stiffness: 400, damping: 35 }}
            aria-hidden={!isDesktop && !showMobileSidebar}
            className={`fixed top-0 left-0 flex-shrink-0 border-r border-slate-300 flex flex-col h-dvh font-['Inter',sans-serif] z-[70] lg:z-40 transition-colors duration-300 lg:top-[76px] lg:h-[calc(100dvh-76px)] bg-slate-50 shadow-md max-w-[82vw] ${
                !isDesktop && !showMobileSidebar ? 'pointer-events-none' : 'pointer-events-auto'
            } ${
                !isLocked && isHovered ? 'shadow-2xl ring-1 ring-black/5 lg:z-50' : ''
            }`}
        >
            <div className={`shrink-0 border-b border-slate-200 transition-all duration-300 ${
                isExpanded ? 'px-3 py-3' : 'px-2 py-2.5'
            }`}>
                {isExpanded ? (
                    <motion.div
                        initial={{ opacity: 0 }}
                        animate={{ opacity: 1 }}
                        className="flex items-center justify-between w-full gap-2"
                    >
                        <div className="flex-1 flex justify-center items-center py-1 min-w-0">
                            <img
                                src={mainLogo}
                                alt="Rupiksha"
                                className="h-12 lg:h-16 w-auto object-contain max-w-[135px]"
                            />
                        </div>
                        {isDesktop ? (
                            <button
                                type="button"
                                onClick={toggleLock}
                                className={`p-1.5 rounded-lg transition cursor-pointer flex items-center gap-1 shrink-0 ${
                                    isLocked
                                        ? 'bg-slate-900 text-white hover:bg-slate-800'
                                        : 'bg-slate-200 text-slate-700 hover:bg-slate-300'
                                }`}
                                title={isLocked ? 'Sidebar locked open. Click to enable auto-slide.' : 'Sidebar slideable. Click to lock open.'}
                            >
                                {isLocked ? <Lock size={13} /> : <Unlock size={13} />}
                            </button>
                        ) : (
                            <button
                                type="button"
                                onClick={onCloseMobile}
                                aria-label="Close navigation menu"
                                className="p-2 rounded-xl bg-slate-200/80 text-slate-700 hover:bg-slate-300 transition cursor-pointer shrink-0"
                            >
                                <X size={16} />
                            </button>
                        )}
                    </motion.div>
                ) : (
                    <div className="w-full flex flex-col items-center gap-2">
                        <img
                            src={mainLogo}
                            alt="R"
                            className="w-7 h-7 object-contain rounded"
                        />
                        <button
                            type="button"
                            onClick={toggleLock}
                            className="p-1.5 rounded-lg bg-slate-200 text-slate-700 hover:bg-slate-300 transition cursor-pointer"
                            title="Click to lock sidebar open"
                        >
                            <Unlock size={13} />
                        </button>
                    </div>
                )}
            </div>

            <div className="flex-1 overflow-y-auto py-2 scrollbar-none">
                <div className="flex flex-col">
                    {navItems.map((item) => (
                        <MenuItem
                            key={item.id}
                            item={item}
                            isActive={activeTab === item.id}
                            onClick={() => setActiveTab(item.id)}
                            isSidebarOpen={isExpanded}
                        />
                    ))}
                </div>
            </div>

            <div className="p-2 border-t border-slate-200">
                <div className={`flex items-center ${isExpanded ? 'justify-between' : 'justify-center'} px-1 py-1`}>
                    <div className="flex items-center gap-2">
                        <div className="w-8 h-8 rounded-full bg-white flex items-center justify-center border border-slate-300 overflow-hidden shrink-0 shadow-xs">
                            {(() => {
                                const sideUid = currentUser?.id || currentUser?.userId || currentUser?.username;
                                const sidePhoto = currentUser?.profilePhoto || currentUser?.photoUrl || (sideUid ? localStorage.getItem(`rupiksha_photo_${sideUid}`) : null);
                                return sidePhoto ? (
                                    <img src={sidePhoto} alt="U" className="w-full h-full object-cover" />
                                ) : (
                                    <span className="text-[10px] font-black text-black">{getInitials()}</span>
                                );
                            })()}
                        </div>
                        {isExpanded && (
                            <div className="flex flex-col min-w-0">
                                <span className="text-xs font-black text-black truncate">
                                    {currentUser?.fullName || currentUser?.businessName || currentUser?.mobile || 'User'}
                                </span>
                                <span className="text-[9.5px] text-slate-500 font-bold">User</span>
                            </div>
                        )}
                    </div>
                </div>
            </div>
        </motion.aside>
    );
};

export default Sidebar;
