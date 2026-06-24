/* ==========================================
   CSEAMS - Global Javascript
   Utilities, AJAX Wrappers, Toast system
   ========================================== */

const API = {
    // Standard Fetch wrapper
    async request(url, options = {}) {
        const defaultHeaders = {
            'Content-Type': 'application/json',
        };

        // Retrieve JWT from local storage if available
        const token = localStorage.getItem('jwt_token');
        if (token) {
            defaultHeaders['Authorization'] = `Bearer ${token}`;
        }

        options.headers = {
            ...defaultHeaders,
            ...options.headers
        };

        try {
            const response = await fetch(url, options);
            
            // Check if unauthorized
            if (response.status === 401) {
                // Token expired or invalid, redirect to login
                localStorage.removeItem('jwt_token');
                window.location.href = '/login?expired';
                return null;
            }

            const contentType = response.headers.get('content-type');
            if (contentType && contentType.includes('application/json')) {
                const data = await response.json();
                if (!response.ok) {
                    throw new Error(data.message || 'Something went wrong');
                }
                return data;
            } else {
                if (!response.ok) {
                    throw new Error('HTTP Error: ' + response.status);
                }
                return response; // Return raw response for downloads/files
            }
        } catch (error) {
            console.error('API Error:', error);
            throw error;
        }
    },

    get(url) {
        return this.request(url, { method: 'GET' });
    },

    post(url, body) {
        return this.request(url, {
            method: 'POST',
            body: JSON.stringify(body)
        });
    },

    put(url, body) {
        return this.request(url, {
            method: 'PUT',
            body: JSON.stringify(body)
        });
    },

    delete(url) {
        return this.request(url, { method: 'DELETE' });
    }
};

// --- Toast Notifications System ---
const Toast = {
    init() {
        if (document.getElementById('toast-container')) return;
        const container = document.createElement('div');
        container.id = 'toast-container';
        container.style.cssText = `
            position: fixed;
            top: 20px;
            right: 20px;
            z-index: 9999;
            display: flex;
            flex-direction: column;
            gap: 10px;
        `;
        document.body.appendChild(container);

        // Inject toast styles
        const style = document.createElement('style');
        style.textContent = `
            .toast {
                background: rgba(17, 24, 39, 0.95);
                border: 1px solid rgba(255,255,255,0.08);
                color: #fff;
                padding: 14px 20px;
                border-radius: 10px;
                box-shadow: 0 4px 12px rgba(0,0,0,0.5);
                font-family: 'Plus Jakarta Sans', sans-serif;
                font-size: 14px;
                min-width: 280px;
                max-width: 400px;
                display: flex;
                align-items: center;
                justify-content: space-between;
                backdrop-filter: blur(10px);
                animation: toastSlideIn 0.3s ease forwards;
            }
            .toast.success { border-left: 4px solid #10b981; }
            .toast.error { border-left: 4px solid #f43f5e; }
            .toast.info { border-left: 4px solid #3b82f6; }
            .toast-close {
                background: none;
                border: none;
                color: #9ca3af;
                cursor: pointer;
                font-size: 16px;
                padding-left: 10px;
            }
            @keyframes toastSlideIn {
                from { transform: translateX(100%); opacity: 0; }
                to { transform: translateX(0); opacity: 1; }
            }
            @keyframes toastFadeOut {
                to { transform: translateY(-10px); opacity: 0; }
            }
        `;
        document.head.appendChild(style);
    },

    show(message, type = 'info', duration = 4000) {
        this.init();
        const container = document.getElementById('toast-container');
        
        const toast = document.createElement('div');
        toast.className = `toast ${type}`;
        
        const textSpan = document.createElement('span');
        textSpan.textContent = message;
        toast.appendChild(textSpan);
        
        const closeBtn = document.createElement('button');
        closeBtn.className = 'toast-close';
        closeBtn.innerHTML = '&times;';
        closeBtn.onclick = () => this.dismiss(toast);
        toast.appendChild(closeBtn);
        
        container.appendChild(toast);
        
        setTimeout(() => {
            this.dismiss(toast);
        }, duration);
    },

    success(message, duration) {
        this.show(message, 'success', duration);
    },

    error(message, duration) {
        this.show(message, 'error', duration);
    },

    info(message, duration) {
        this.show(message, 'info', duration);
    },

    dismiss(toast) {
        toast.style.animation = 'toastFadeOut 0.3s ease forwards';
        setTimeout(() => {
            if (toast.parentNode) {
                toast.parentNode.removeChild(toast);
            }
        }, 300);
    }
};

// --- Page & UI Helpers ---
document.addEventListener('DOMContentLoaded', () => {
    // Initialize tab switching on leaderboard or other pages
    const tabButtons = document.querySelectorAll('.tab-btn');
    tabButtons.forEach(btn => {
        btn.addEventListener('click', () => {
            const tabId = btn.getAttribute('data-tab');
            const tabsContainer = btn.closest('.tabs-container').parentNode;
            
            // Remove active state
            tabsContainer.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
            tabsContainer.querySelectorAll('.tab-content').forEach(c => c.classList.remove('active'));
            
            // Add active state
            btn.classList.add('active');
            tabsContainer.querySelector(`#${tabId}`).classList.add('active');
        });
    });

    // Mobile sidebar toggle if hamburger exists
    const menuToggle = document.getElementById('menu-toggle');
    if (menuToggle) {
        menuToggle.addEventListener('click', () => {
            const sidebar = document.querySelector('.sidebar');
            if (sidebar) {
                sidebar.style.transform = sidebar.style.transform === 'translateX(0px)' ? 'translateX(-100%)' : 'translateX(0)';
            }
        });
    }

    // ============================================================
    //  MOUSE EFFECTS
    // ============================================================

    // --- 1. Custom Dual-Ring Cursor ---
    const cursorStyle = document.createElement('style');
    cursorStyle.textContent = `
        *, *::before, *::after { cursor: none !important; }
        #cseams-cursor-dot {
            position: fixed; top: 0; left: 0; width: 8px; height: 8px;
            background: #f97316; border-radius: 50%; pointer-events: none;
            z-index: 999999; transform: translate(-50%, -50%);
            transition: width 0.15s, height 0.15s, background 0.15s;
            will-change: transform;
        }
        #cseams-cursor-ring {
            position: fixed; top: 0; left: 0; width: 32px; height: 32px;
            border: 2px solid rgba(249,115,22,0.6); border-radius: 50%;
            pointer-events: none; z-index: 999998;
            transform: translate(-50%, -50%);
            transition: width 0.2s, height 0.2s, border-color 0.2s, opacity 0.2s;
            will-change: transform;
        }
        body.cursor-hover #cseams-cursor-dot  { width: 12px; height: 12px; background: #fb923c; }
        body.cursor-hover #cseams-cursor-ring  { width: 44px; height: 44px; border-color: rgba(251,146,60,0.8); }
        body.cursor-click #cseams-cursor-dot  { width: 6px; height: 6px; }
        body.cursor-click #cseams-cursor-ring  { width: 52px; height: 52px; opacity: 0.3; }
    `;
    document.head.appendChild(cursorStyle);

    const dot  = document.createElement('div'); dot.id  = 'cseams-cursor-dot';
    const ring = document.createElement('div'); ring.id = 'cseams-cursor-ring';
    document.body.appendChild(dot);
    document.body.appendChild(ring);

    let mx = -100, my = -100, rx = -100, ry = -100;

    document.addEventListener('mousemove', e => { mx = e.clientX; my = e.clientY; });

    // Smooth ring follows with lerp
    (function animateCursor() {
        rx += (mx - rx) * 0.12;
        ry += (my - ry) * 0.12;
        dot.style.transform  = `translate(${mx}px, ${my}px) translate(-50%,-50%)`;
        ring.style.transform = `translate(${rx}px, ${ry}px) translate(-50%,-50%)`;
        requestAnimationFrame(animateCursor);
    })();

    // Hover & click states
    document.querySelectorAll('a, button, .nav-item, .stat-card, .glass-card, input, select, textarea, [role="button"]')
        .forEach(el => {
            el.addEventListener('mouseenter', () => document.body.classList.add('cursor-hover'));
            el.addEventListener('mouseleave', () => document.body.classList.remove('cursor-hover'));
        });
    document.addEventListener('mousedown', () => document.body.classList.add('cursor-click'));
    document.addEventListener('mouseup',   () => document.body.classList.remove('cursor-click'));

    // --- 2. Particle Sparkle Trail ---
    const COLORS = ['#f97316','#fb923c','#fbbf24','#f43f5e','#a78bfa'];
    function spawnParticle(x, y) {
        const p = document.createElement('div');
        const size = Math.random() * 6 + 3;
        const color = COLORS[Math.floor(Math.random() * COLORS.length)];
        const angle = Math.random() * 2 * Math.PI;
        const speed = Math.random() * 60 + 30;
        p.style.cssText = `
            position:fixed; left:${x}px; top:${y}px;
            width:${size}px; height:${size}px;
            background:${color}; border-radius:50%;
            pointer-events:none; z-index:999997;
            transform:translate(-50%,-50%);
            animation: particleFade 0.7s ease-out forwards;
            --dx:${Math.cos(angle)*speed}px; --dy:${Math.sin(angle)*speed}px;
        `;
        document.body.appendChild(p);
        setTimeout(() => p.remove(), 700);
    }

    const particleAnim = document.createElement('style');
    particleAnim.textContent = `
        @keyframes particleFade {
            0%   { opacity:1; transform: translate(-50%,-50%) translate(0,0) scale(1); }
            100% { opacity:0; transform: translate(-50%,-50%) translate(var(--dx), var(--dy)) scale(0); }
        }
    `;
    document.head.appendChild(particleAnim);

    let lastParticle = 0;
    document.addEventListener('mousemove', e => {
        const now = Date.now();
        if (now - lastParticle > 40) {
            spawnParticle(e.clientX, e.clientY);
            lastParticle = now;
        }
    });

    // --- 3. Click Ripple Burst ---
    const rippleStyle = document.createElement('style');
    rippleStyle.textContent = `
        .cseams-ripple {
            position: fixed; border-radius: 50%; pointer-events: none; z-index: 999996;
            border: 2px solid rgba(249,115,22,0.8);
            transform: translate(-50%,-50%) scale(0);
            animation: rippleBurst 0.6s ease-out forwards;
        }
        @keyframes rippleBurst {
            to { transform: translate(-50%,-50%) scale(4); opacity: 0; }
        }
    `;
    document.head.appendChild(rippleStyle);

    document.addEventListener('click', e => {
        for (let i = 0; i < 3; i++) {
            const r = document.createElement('div');
            r.className = 'cseams-ripple';
            const baseSize = 20 + i * 15;
            r.style.cssText += `left:${e.clientX}px; top:${e.clientY}px; width:${baseSize}px; height:${baseSize}px; animation-delay:${i * 0.08}s;`;
            document.body.appendChild(r);
            setTimeout(() => r.remove(), 800);
        }
    });

    // --- 4. Card Spotlight Glow on Mouse Move ---
    document.querySelectorAll('.glass-card, .stat-card').forEach(card => {
        card.addEventListener('mousemove', e => {
            const rect  = card.getBoundingClientRect();
            const relX  = e.clientX - rect.left;
            const relY  = e.clientY - rect.top;
            card.style.background = `radial-gradient(circle at ${relX}px ${relY}px,
                rgba(249,115,22,0.12) 0%, rgba(15,23,42,0.6) 70%)`;
        });
        card.addEventListener('mouseleave', () => {
            card.style.background = '';
        });
    });

    // --- 5. Magnetic Pull on Sidebar Nav Items ---
    document.querySelectorAll('.nav-item a').forEach(el => {
        el.addEventListener('mousemove', e => {
            const rect   = el.getBoundingClientRect();
            const relX   = e.clientX - rect.left - rect.width  / 2;
            const relY   = e.clientY - rect.top  - rect.height / 2;
            el.style.transform = `translate(${relX * 0.18}px, ${relY * 0.18}px)`;
        });
        el.addEventListener('mouseleave', () => {
            el.style.transform = 'translate(0,0)';
            el.style.transition = 'transform 0.4s cubic-bezier(0.23,1,0.32,1)';
            setTimeout(() => el.style.transition = '', 400);
        });
    });

});
