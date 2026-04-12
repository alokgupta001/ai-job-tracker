async function loadApplications() {
    const search = document.getElementById('search-input')?.value || '';
    const status = document.getElementById('status-filter')?.value || '';
    let url = '/api/applications?';
    if (search) url += `search=${encodeURIComponent(search)}&`;
    if (status) url += `status=${encodeURIComponent(status)}&`;

    try {
        const res = await window.apiFetch(url);
        const tbody = document.querySelector('#applications-table tbody');
        if (!res || !res.ok) { tbody.innerHTML = '<tr><td colspan="6" style="text-align:center;padding:2rem;color:var(--text-dim)">Failed to load.</td></tr>'; return; }

        if (res.data.length === 0) {
            tbody.innerHTML = '<tr><td colspan="6" style="text-align:center;padding:2rem;color:var(--text-dim)">No applications found. Click "+ New Application" to get started!</td></tr>';
            return;
        }

        tbody.innerHTML = res.data.map(app => {
            let statusClass = 'info';
            if (app.status === 'Applied') statusClass = 'warning';
            if (app.status === 'Offer Received') statusClass = 'success';
            if (app.status === 'Rejected') statusClass = 'danger';

            let sentimentBadge = '<span style="color:var(--text-dim)">—</span>';
            if (app.sentimentResult === 'Positive') sentimentBadge = '<span class="badge badge-success">Positive</span>';
            if (app.sentimentResult === 'Negative') sentimentBadge = '<span class="badge badge-danger">Negative</span>';
            if (app.sentimentResult === 'Neutral') sentimentBadge = '<span class="badge badge-info">Neutral</span>';

            return `
                <tr>
                    <td><strong style="color:var(--text-primary)">${app.companyName}</strong></td>
                    <td style="color:var(--text-secondary)">${app.jobRole}</td>
                    <td style="color:var(--text-dim)">${app.applicationDate ? new Date(app.applicationDate).toLocaleDateString('en-US', {month:'short', day:'numeric', year:'numeric'}) : '—'}</td>
                    <td><span class="badge badge-${statusClass}">${app.status}</span></td>
                    <td>${sentimentBadge}</td>
                    <td><button onclick="deleteApp(${app.id})" class="btn btn-ghost" style="padding:0.3rem 0.6rem;font-size:0.8rem;color:var(--accent-red)">Delete</button></td>
                </tr>`;
        }).join('');
    } catch (e) { console.error(e); }
}

window.deleteApp = async function(id) {
    if (!confirm('Delete this application?')) return;
    const res = await window.apiFetch(`/api/applications/${id}`, { method: 'DELETE' });
    if (res && res.ok) { window.ui.showToast('Deleted', 'success'); loadApplications(); }
    else { window.ui.showToast('Failed to delete', 'error'); }
};

document.addEventListener('DOMContentLoaded', () => {
    loadApplications();
    let timer;
    document.getElementById('search-input')?.addEventListener('input', () => { clearTimeout(timer); timer = setTimeout(loadApplications, 300); });
    document.getElementById('status-filter')?.addEventListener('change', loadApplications);
});
