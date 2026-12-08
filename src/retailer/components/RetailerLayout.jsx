import React, { useState, useEffect } from 'react';
import { Outlet, useNavigate, useLocation } from 'react-router-dom';
import Sidebar from './Sidebar';
import Header from './Header';
import MobileBottomNav from './MobileBottomNav';
import { useAuth } from '../../context/AuthContext';
import { AnimatePresence, motion } from 'framer-motion';
import { useBodyScrollLock } from '../../hooks/useBodyScrollLock';
import { useMediaQuery } from '../../hooks/useMediaQuery';

const RetailerLayout = () => {
    const navigate = useNavigate();
    const location = useLocation();
    const { user: currentUser, loading: authLoading, logout } = useAuth();
    const isDesktop = useMediaQuery('(min-width: 1024px)');
    const [showMobileSidebar, setShowMobileSidebar] = useState(false);
    useBodyScrollLock(showMobileSidebar && !isDesktop);
    const [isSidebarLocked, setIsSidebarLocked] = useState(() => {
        try {
            return localStorage.getItem('rupiksha_sidebar_locked') !== 'false';
        } catch (e) {
            return true;
        }
    });
    const [isSidebarHovered, setIsSidebarHovered] = useState(false);

    const getActiveTab = () => {
        const path = location.pathname;
        if (path === '/dashboard' || path.startsWith('/bharat-connect')) return 'bharat_connect';
        if (path === '/bbps-history' || path === '/reports/bbps') return 'bbps_history';
        return 'bharat_connect';
    };

    const activeTab = getActiveTab();

    useEffect(() => {
        if (authLoading) return;
        if (!currentUser) {
            navigate('/login', { replace: true });
        }
    }, [currentUser, authLoading, navigate]);

    useEffect(() => {
        setShowMobileSidebar(false);
    }, [location.pathname]);

    const handleTabChange = (tab) => {
        if (tab === 'logout') {
            logout();
            navigate('/login', { replace: true });
            return;
        }
        const routes = {
            dashboard: '/bharat-connect',
            bharat_connect: '/bharat-connect',
            bbps: '/bbps-history',
            bbps_history: '/bbps-history',
        };
        navigate(routes[tab] || '/bharat-connect');
        setShowMobileSidebar(false);
    };

    return (
        <div className="h-dvh bg-[#f8fafc] font-['Inter',sans-serif] overflow-hidden relative">
            <Header
                onLogout={() => {
                    logout();
                    navigate('/login', { replace: true });
                }}
                onMenuClick={() => setShowMobileSidebar(!showMobileSidebar)}
            />

            <AnimatePresence>
                {showMobileSidebar && !isDesktop && (
                    <motion.div
                        initial={{ opacity: 0 }}
                        animate={{ opacity: 1 }}
                        exit={{ opacity: 0 }}
                        onClick={() => setShowMobileSidebar(false)}
                        className="fixed inset-0 bg-slate-900/40 backdrop-blur-sm z-[65] lg:hidden"
                    />
                )}
            </AnimatePresence>

            <Sidebar
                activeTab={activeTab}
                setActiveTab={handleTabChange}
                showMobileSidebar={showMobileSidebar}
                onCloseMobile={() => setShowMobileSidebar(false)}
                isLocked={isSidebarLocked}
                setIsLocked={setIsSidebarLocked}
                isHovered={isSidebarHovered}
                setIsHovered={setIsSidebarHovered}
            />

            <div className={`h-full flex flex-col overflow-hidden relative pt-[72px] sm:pt-[76px] transition-all duration-300 ${
                isSidebarLocked || isSidebarHovered ? 'lg:ml-[218px]' : 'lg:ml-[56px]'
            }`}>
                <main className="flex-1 overflow-y-auto overflow-x-clip scrollbar-thin scrollbar-thumb-slate-200 pb-[calc(5.25rem+env(safe-area-inset-bottom,0px))] lg:pb-4">
                    <AnimatePresence mode="wait">
                        <motion.div
                            key={location.pathname}
                            initial={{ opacity: 0, scale: 0.98 }}
                            animate={{ opacity: 1, scale: 1 }}
                            exit={{ opacity: 0, scale: 0.98 }}
                            transition={{ duration: 0.2 }}
                            className="min-h-full"
                        >
                            <Outlet />
                        </motion.div>
                    </AnimatePresence>
                </main>
            </div>

            <MobileBottomNav />
        </div>
    );
};

export default RetailerLayout;
