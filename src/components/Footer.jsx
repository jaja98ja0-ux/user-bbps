import React, { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { FOOTER_SERVICES, preloadServiceImages } from '../data/servicePages';

export default function Footer() {
    const navigate = useNavigate();

    useEffect(() => {
        preloadServiceImages();
    }, []);

    const scrollToTop = () => {
        window.scrollTo({ top: 0, behavior: 'smooth' });
    };

    return (
        <footer style={{ background: '#0a1120', color: '#94a3b8' }} id="contact" className="w-full border-t border-slate-800">
            {/* Main Footer Container — Reduced Height by 45% */}
            <div className="max-w-[1440px] w-full mx-auto px-6 sm:px-8 lg:px-12 pt-7 sm:pt-8 pb-5 sm:pb-6">
                <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6 md:gap-7 lg:gap-8 xl:gap-10 items-start w-full">
                    
                    {/* Column 1: Brand */}
                    <div className="flex flex-col items-start w-full">
                        <h3 className="text-xl sm:text-2xl font-bold text-white tracking-tight mb-2 font-serif">
                            Rupiksha
                        </h3>
                    </div>

                    {/* Column 2: Quick Links */}
                    <div className="flex flex-col items-start w-full">
                        <h5 className="text-xs font-bold tracking-wider uppercase text-white mb-2">
                            Quick Links
                        </h5>
                        <nav className="flex flex-col gap-1.5 w-full text-xs sm:text-sm">
                            <button onClick={scrollToTop} className="text-left text-slate-400 hover:text-white transition-colors py-0.5">
                                Home
                            </button>
                            <button onClick={() => { navigate('/about'); scrollToTop(); }} className="text-left text-slate-400 hover:text-white transition-colors py-0.5">
                                About Us
                            </button>
                            <button onClick={() => { navigate('/contact'); scrollToTop(); }} className="text-left text-slate-400 hover:text-white transition-colors py-0.5">
                                Contact Us
                            </button>
                        </nav>
                    </div>

                    {/* Column 3: Our Services */}
                    <div className="flex flex-col items-start w-full">
                        <h5 className="text-xs font-bold tracking-wider uppercase text-white mb-2">
                            Our Services
                        </h5>
                        <nav className="flex flex-col gap-1.5 w-full text-xs sm:text-sm">
                            {FOOTER_SERVICES.map((s) => (
                                <button
                                    key={s.slug}
                                    onMouseEnter={() => preloadServiceImages()}
                                    onFocus={() => preloadServiceImages()}
                                    onClick={() => { navigate(`/services/${s.slug}`); scrollToTop(); }}
                                    className="text-left text-slate-400 hover:text-white transition-colors py-0.5 truncate max-w-full"
                                >
                                    {s.label}
                                </button>
                            ))}
                        </nav>
                    </div>

                    {/* Column 4: Contact Us */}
                    <div className="flex flex-col items-start w-full text-left">
                        <h5 className="text-xs font-bold tracking-wider uppercase text-white mb-2">
                            Contact Us
                        </h5>
                        <div className="flex flex-col gap-2 text-xs sm:text-sm text-slate-400 w-full text-left">
                            {[
                                'Rupiksha Service Pvt Ltd, Muzaffarpur, Bihar, 842001',
                                'Kanke Road, Ranchi, Jharkhand 834008',
                                'Sarjapur Road, Bangalore, Karnataka 562125',
                                'Corporate Office - B 53, Ground Floor, Sector 02, Noida, 201301',
                                'Corporate Office - Office No. 05, 3rd Floor, AM Tower, Badshah Nagar, Lucknow, Uttar Pradesh, 226006',
                            ].map((addr, idx) => (
                                <div key={idx} className="flex items-start gap-2.5 w-full text-left">
                                    <span className="w-4 text-sm shrink-0 mt-0.5 text-center leading-none">📍</span>
                                    <p className="flex-1 text-left leading-snug text-slate-400 m-0">
                                        {addr}
                                    </p>
                                </div>
                            ))}
                            <div className="flex items-center gap-2.5 w-full text-left">
                                <span className="w-4 text-sm shrink-0 text-center leading-none">📞</span>
                                <a 
                                    href="tel:+917004128310" 
                                    className="flex-1 text-left text-slate-400 hover:text-white transition-colors font-medium"
                                >
                                    +91 7004128310
                                </a>
                            </div>
                        </div>
                    </div>

                </div>

                {/* Bottom Bar — Well-proportioned & Elegant */}
                <div className="mt-6 sm:mt-7 pt-4 border-t border-slate-800/90 flex flex-col sm:flex-row items-center justify-between gap-2.5 text-xs text-slate-500">
                    <span className="text-slate-400 text-xs">
                        © 2026 Rupiksha. All rights reserved.
                    </span>

                    <div className="flex items-center gap-4 sm:gap-6 flex-wrap justify-center font-medium text-xs">
                        <button
                            onClick={() => { navigate('/terms-and-conditions'); scrollToTop(); }}
                            className="text-slate-400 hover:text-white transition-colors hover:underline underline-offset-4"
                        >
                            Terms & Condition
                        </button>
                        <span className="text-slate-700">•</span>
                        <button
                            onClick={() => { navigate('/privacy-policy'); scrollToTop(); }}
                            className="text-slate-400 hover:text-white transition-colors hover:underline underline-offset-4"
                        >
                            Privacy Policy
                        </button>
                        <span className="text-slate-700">•</span>
                        <button
                            onClick={() => { navigate('/refund-policy'); scrollToTop(); }}
                            className="text-slate-400 hover:text-white transition-colors hover:underline underline-offset-4"
                        >
                            Refund Policy
                        </button>
                    </div>
                </div>
            </div>
        </footer>
    );
}
