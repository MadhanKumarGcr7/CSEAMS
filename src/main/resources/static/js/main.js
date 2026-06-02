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
});
