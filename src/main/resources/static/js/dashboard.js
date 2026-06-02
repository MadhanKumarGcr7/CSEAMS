/* ==========================================
   CSEAMS - Dashboard Charts (dashboard.js)
   Uses Chart.js loaded from CDN
   ========================================== */

document.addEventListener('DOMContentLoaded', async () => {
    // Only run if canvas elements exist (i.e. on admin dashboard)
    if (document.getElementById('eventStatusChart')) {
        await loadEventStatusChart();
    }
    if (document.getElementById('eventCategoryChart')) {
        await loadEventCategoryChart();
    }
});

async function loadEventStatusChart() {
    try {
        const events = await API.get('/api/events');
        if (!events) return;

        const counts = {
            Upcoming: 0,
            Ongoing: 0,
            Completed: 0,
            Cancelled: 0
        };

        events.forEach(e => {
            if (counts[e.status] !== undefined) counts[e.status]++;
        });

        const ctx = document.getElementById('eventStatusChart').getContext('2d');
        new Chart(ctx, {
            type: 'doughnut',
            data: {
                labels: Object.keys(counts),
                datasets: [{
                    data: Object.values(counts),
                    backgroundColor: [
                        'rgba(59, 130, 246, 0.8)',   // Upcoming - blue
                        'rgba(139, 92, 246, 0.8)',    // Ongoing - purple
                        'rgba(16, 185, 129, 0.8)',    // Completed - emerald
                        'rgba(244, 63, 94, 0.8)'      // Cancelled - rose
                    ],
                    borderColor: [
                        'rgba(59, 130, 246, 1)',
                        'rgba(139, 92, 246, 1)',
                        'rgba(16, 185, 129, 1)',
                        'rgba(244, 63, 94, 1)'
                    ],
                    borderWidth: 2
                }]
            },
            options: {
                responsive: true,
                plugins: {
                    legend: {
                        labels: {
                            color: '#9ca3af',
                            font: { family: 'Plus Jakarta Sans', size: 12 }
                        }
                    },
                    title: {
                        display: true,
                        text: 'Events by Status',
                        color: '#f3f4f6',
                        font: { size: 15, family: 'Outfit', weight: 'bold' }
                    }
                }
            }
        });
    } catch (e) {
        console.warn('Could not load event status chart:', e.message);
    }
}

async function loadEventCategoryChart() {
    try {
        const events = await API.get('/api/events');
        if (!events) return;

        const counts = {};
        events.forEach(e => {
            const cat = e.category.replace('_', ' ');
            counts[cat] = (counts[cat] || 0) + 1;
        });

        const ctx = document.getElementById('eventCategoryChart').getContext('2d');
        new Chart(ctx, {
            type: 'bar',
            data: {
                labels: Object.keys(counts),
                datasets: [{
                    label: 'Number of Events',
                    data: Object.values(counts),
                    backgroundColor: 'rgba(197, 160, 89, 0.6)',
                    borderColor: 'rgba(197, 160, 89, 1)',
                    borderWidth: 1,
                    borderRadius: 6
                }]
            },
            options: {
                responsive: true,
                scales: {
                    y: {
                        beginAtZero: true,
                        ticks: { color: '#9ca3af', stepSize: 1 },
                        grid: { color: 'rgba(255,255,255,0.05)' }
                    },
                    x: {
                        ticks: { color: '#9ca3af' },
                        grid: { display: false }
                    }
                },
                plugins: {
                    legend: { display: false },
                    title: {
                        display: true,
                        text: 'Events by Category',
                        color: '#f3f4f6',
                        font: { size: 15, family: 'Outfit', weight: 'bold' }
                    }
                }
            }
        });
    } catch (e) {
        console.warn('Could not load event category chart:', e.message);
    }
}
