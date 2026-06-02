/* ==========================================
   CSEAMS - Rankings / Leaderboard JS (rankings.js)
   Handles department tab switching and table sorting
   ========================================== */

document.addEventListener('DOMContentLoaded', () => {
    // --- Department Tab Switching ---
    const tabBtns = document.querySelectorAll('[data-dept-tab]');
    const deptSections = document.querySelectorAll('[data-dept-section]');

    if (tabBtns.length > 0) {
        tabBtns.forEach(btn => {
            btn.addEventListener('click', () => {
                const deptId = btn.getAttribute('data-dept-tab');

                // Update button active states
                tabBtns.forEach(b => b.classList.remove('active'));
                btn.classList.add('active');

                // Show/hide department sections
                deptSections.forEach(section => {
                    section.style.display = section.getAttribute('data-dept-section') === deptId ? '' : 'none';
                });
            });
        });

        // Activate first tab on load
        if (tabBtns[0]) tabBtns[0].click();
    }

    // --- Table Column Sorting ---
    document.querySelectorAll('table.sortable').forEach(table => {
        const headers = table.querySelectorAll('th[data-col]');
        let sortCol = null;
        let sortAsc = true;

        headers.forEach(th => {
            th.style.cursor = 'pointer';
            th.title = 'Click to sort';

            th.addEventListener('click', () => {
                const col = th.getAttribute('data-col');
                sortAsc = sortCol === col ? !sortAsc : true;
                sortCol = col;

                // Update header indicators
                headers.forEach(h => h.removeAttribute('data-sort'));
                th.setAttribute('data-sort', sortAsc ? 'asc' : 'desc');

                sortTable(table, col, sortAsc);
            });
        });
    });
});

function sortTable(table, colName, ascending) {
    const tbody = table.querySelector('tbody');
    const rows = Array.from(tbody.querySelectorAll('tr'));

    rows.sort((a, b) => {
        const aCell = a.querySelector(`[data-val="${colName}"]`);
        const bCell = b.querySelector(`[data-val="${colName}"]`);

        if (!aCell || !bCell) return 0;

        const aVal = aCell.getAttribute('data-raw') || aCell.textContent.trim();
        const bVal = bCell.getAttribute('data-raw') || bCell.textContent.trim();

        const aNum = parseFloat(aVal);
        const bNum = parseFloat(bVal);

        if (!isNaN(aNum) && !isNaN(bNum)) {
            return ascending ? aNum - bNum : bNum - aNum;
        }

        return ascending
            ? aVal.localeCompare(bVal)
            : bVal.localeCompare(aVal);
    });

    rows.forEach(row => tbody.appendChild(row));
}
