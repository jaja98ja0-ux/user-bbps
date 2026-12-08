/** Public service detail pages — images live in /public */
export const SERVICE_PAGES = {
  'bill-payment': {
    slug: 'bill-payment',
    title: 'Bill Payment',
    subtitle: 'BBPS — Bharat Bill Payment System',
    description: 'Pay electricity, gas, water, DTH, broadband, FASTag, credit card, and loan EMI bills from one trusted platform.',
    badge: 'RUPIKSHA BBPS',
    image: '/bill payement.png',
    accent: '#0d9488',
    stats: [
      { value: '34+', label: 'Biller Categories' },
      { value: '24×7', label: 'Availability' },
      { value: '100%', label: 'Secure Payments' },
    ],
    features: [
      { icon: '💡', title: 'All Utility Bills', desc: 'Electricity, gas, water and municipal bills' },
      { icon: '⚡', title: 'Instant Payment', desc: 'Pay in seconds with real-time confirmation' },
      { icon: '📄', title: 'Instant Receipt', desc: 'Digital B-Assured receipt for every payment' },
      { icon: '🔒', title: 'NPCI Powered', desc: 'BBPS-compliant secure infrastructure' },
      { icon: '📺', title: 'DTH & Broadband', desc: 'Recharge and postpaid in one place' },
      { icon: '📊', title: 'BBPS History', desc: 'Track and export Excel, CSV, or PDF statements' },
    ],
    steps: [
      'Select bill category and choose your biller',
      'Fetch bill amount and verify on screen',
      'Pay directly through Bharat Connect (BBPS)',
      'Receive instant confirmation and downloadable receipt',
    ],
  },
  'mobile-recharge': {
    slug: 'mobile-recharge',
    title: 'Mobile Recharge',
    subtitle: 'Instant Prepaid & Postpaid BBPS',
    description: 'Prepaid and postpaid mobile recharges across all major telecom operators with live circle plans.',
    badge: 'RUPIKSHA BBPS',
    image: '/mobile recharge.png',
    accent: '#7c3aed',
    stats: [
      { value: 'All', label: 'Major Operators' },
      { value: 'Instant', label: 'Recharge' },
      { value: '100%', label: 'Secure' },
    ],
    features: [
      { icon: '⚡', title: 'Instant Recharge', desc: 'Lightning-fast top-ups anytime' },
      { icon: '🔒', title: '100% Secure', desc: 'Safe and encrypted transactions' },
      { icon: '✅', title: 'All Operators', desc: 'Airtel, Jio, Vi, BSNL and more' },
      { icon: '📱', title: 'Prepaid & Postpaid', desc: 'Both modes supported via BBPS' },
      { icon: '🎁', title: 'Live Plans', desc: 'Browse circle-wise plans before paying' },
      { icon: '📋', title: 'BBPS History', desc: 'Track every transaction in real time' },
    ],
    steps: [
      'Enter 10-digit mobile number and confirm operator/circle',
      'Browse plans or enter recharge amount',
      'Confirm payment via Bharat Connect (BBPS)',
      'Recharge completes instantly with digital receipt',
    ],
  },
  'electricity-bill': {
    slug: 'electricity-bill',
    title: 'Electricity Bill',
    subtitle: 'BBPS Power & Prepaid Meter Payments',
    description: 'Fetch and settle electricity bills across state DISCOMs with instant BBPS reference confirmation.',
    badge: 'RUPIKSHA BBPS',
    image: '/bill payement.png',
    accent: '#2563eb',
    stats: [
      { value: 'All', label: 'State DISCOMs' },
      { value: 'Instant', label: 'Bill Fetch' },
      { value: '24×7', label: 'Online Pay' },
    ],
    features: [
      { icon: '💡', title: 'Exact Bill Fetch', desc: 'Fetch consumer name, due date, and bill amount' },
      { icon: '🔌', title: 'Prepaid Meters', desc: 'Supports both postpaid and smart prepaid meters' },
      { icon: '📄', title: 'B-Assured Receipt', desc: 'Downloadable PDF receipt after payment' },
      { icon: '⚡', title: 'Zero Queue', desc: 'Instant online processing 24×7' },
    ],
    steps: [
      'Select state and electricity board biller',
      'Enter consumer number and mobile number',
      'Fetch bill details and confirm payment amount',
      'Pay via Bharat Connect (BBPS) and download receipt',
    ],
  },
  'fastag-recharge': {
    slug: 'fastag-recharge',
    title: 'FASTag Recharge',
    subtitle: 'NETC BBPS Vehicle Tag Top-Up',
    description: 'Instant NETC FASTag balance top-up across all major issuing banks using vehicle registration number.',
    badge: 'RUPIKSHA BBPS',
    image: '/Bharat Connect Primary Logo_PNG.png',
    accent: '#0369a1',
    stats: [
      { value: '25+', label: 'Issuing Banks' },
      { value: 'Instant', label: 'Tag Credit' },
      { value: 'NETC', label: 'BBPS Powered' },
    ],
    features: [
      { icon: '🚗', title: 'Vehicle Lookup', desc: 'Top up directly by vehicle registration number' },
      { icon: '🏦', title: 'All NETC Banks', desc: 'Supports major bank-issued FASTag wallets' },
      { icon: '⚡', title: 'Instant Top-Up', desc: 'Highway toll ready in seconds' },
      { icon: '🧾', title: 'History & Receipts', desc: 'Filter FASTag transactions anytime in BBPS History' },
    ],
    steps: [
      'Select your FASTag issuing bank',
      'Enter vehicle registration number and validate details',
      'Choose top-up amount and pay via Bharat Connect (BBPS)',
      'Get instant Bharat Connect confirmation',
    ],
  },
  'credit-card-bill': {
    slug: 'credit-card-bill',
    title: 'Credit Card Bill',
    subtitle: 'BBPS Card Bill Payment',
    description: 'Fetch statement due or pay custom credit card amounts across major Indian banks with zero user surcharge.',
    badge: 'RUPIKSHA BBPS',
    image: '/bill payement.png',
    accent: '#1d4ed8',
    stats: [
      { value: '₹0', label: 'User Surcharge' },
      { value: 'Instant', label: 'Fetch & Pay' },
      { value: 'BBPS', label: 'Secured' },
    ],
    features: [
      { icon: '💳', title: 'Statement Due Fetch', desc: 'View total due, minimum due, and due date' },
      { icon: '🔒', title: 'Secure Input', desc: 'Encrypted BBPS transmission via BillAvenue' },
      { icon: '💸', title: 'Zero Surcharge', desc: 'No extra user convenience fee' },
      { icon: '📄', title: 'Verified Receipt', desc: 'Full payment reference saved in BBPS History' },
    ],
    steps: [
      'Choose credit card issuing bank',
      'Enter card details and registered mobile number',
      'Fetch statement due or enter payable amount',
      'Pay via Bharat Connect (BBPS) with instant confirmation',
    ],
  },
  'loan-repayment': {
    slug: 'loan-repayment',
    title: 'Loan EMI Repayment',
    subtitle: 'BBPS NBFC & Bank EMI Payments',
    description: 'Fetch your loan EMI due amount and pay monthly installments quickly with printable receipts.',
    badge: 'RUPIKSHA BBPS',
    image: '/Bharat Connect Primary Logo_PNG.png',
    accent: '#059669',
    stats: [
      { value: 'NBFC', label: '& Bank Lenders' },
      { value: '₹0', label: 'User Fee' },
      { value: 'Instant', label: 'EMI Receipt' },
    ],
    features: [
      { icon: '🏦', title: 'Leading Lenders', desc: 'Supports major banks, housing finance, and NBFCs' },
      { icon: '🧾', title: 'Instant Receipt', desc: 'Reference ID ready immediately after payment' },
      { icon: '💸', title: 'Zero Surcharge', desc: 'Transparent amount settlement via BBPS' },
      { icon: '📊', title: 'EMI Tracking', desc: 'Filter all loan repayments in BBPS History' },
    ],
    steps: [
      'Select your loan lender/NBFC',
      'Enter Loan Account Number (LAN) and mobile number',
      'Verify fetched EMI amount',
      'Complete payment via Bharat Connect (BBPS)',
    ],
  },
};

export const FOOTER_SERVICES = [
  { label: 'Bill Payment', slug: 'bill-payment' },
  { label: 'Mobile Recharge', slug: 'mobile-recharge' },
  { label: 'Electricity Bill', slug: 'electricity-bill' },
  { label: 'FASTag Recharge', slug: 'fastag-recharge' },
  { label: 'Credit Card Bill', slug: 'credit-card-bill' },
  { label: 'Loan Repayment', slug: 'loan-repayment' },
];

export function getServiceBySlug(slug) {
  return SERVICE_PAGES[slug] || SERVICE_PAGES['bill-payment'];
}

const _preloaded = new Set();

/** Preload a single service hero image and resolve when loaded or errored. */
export function preloadServiceImage(src) {
  return new Promise((resolve) => {
    if (!src) {
      resolve();
      return;
    }
    const img = new Image();
    img.onload = () => resolve();
    img.onerror = () => resolve();
    img.src = src;
  });
}

/** Warm browser cache for all service hero images (footer / service pages). */
export function preloadServiceImages() {
  Object.values(SERVICE_PAGES).forEach((page) => {
    if (_preloaded.has(page.image)) return;
    _preloaded.add(page.image);
    const img = new Image();
    img.src = page.image;
  });
}
