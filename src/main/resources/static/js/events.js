/* ==========================================
   CSEAMS - Events Page JS (events.js)
   Handles client-side event filtering
   ========================================== */

document.addEventListener('DOMContentLoaded', () => {
    // --- Category filter buttons ---
    const filterBtns = document.querySelectorAll('[data-filter-category]');
    if (filterBtns.length > 0) {
        filterBtns.forEach(btn => {
            btn.addEventListener('click', () => {
                const category = btn.getAttribute('data-filter-category');

                // Update active state
                filterBtns.forEach(b => b.classList.remove('active'));
                btn.classList.add('active');

                // Filter event cards
                const cards = document.querySelectorAll('[data-event-category]');
                cards.forEach(card => {
                    if (category === 'All' || card.getAttribute('data-event-category') === category) {
                        card.style.display = '';
                    } else {
                        card.style.display = 'none';
                    }
                });

                // Show empty state if no cards visible
                const visibleCards = Array.from(cards).filter(c => c.style.display !== 'none');
                const emptyState = document.getElementById('events-empty-state');
                if (emptyState) {
                    emptyState.style.display = visibleCards.length === 0 ? 'block' : 'none';
                }
            });
        });
    }

    // --- Search filter ---
    const eventSearch = document.getElementById('event-search');
    if (eventSearch) {
        eventSearch.addEventListener('keyup', () => {
            const query = eventSearch.value.toLowerCase();
            const cards = document.querySelectorAll('[data-event-name]');
            cards.forEach(card => {
                const name = card.getAttribute('data-event-name').toLowerCase();
                const venue = (card.getAttribute('data-event-venue') || '').toLowerCase();
                const organiser = (card.getAttribute('data-event-organiser') || '').toLowerCase();
                const visible = name.includes(query) || venue.includes(query) || organiser.includes(query);
                card.style.display = visible ? '' : 'none';
            });
        });
    }
});
