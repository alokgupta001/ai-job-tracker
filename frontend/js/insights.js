let charts = {};

async function loadInsights() {
    try {
        const res = await window.apiFetch('/api/insights/summary');
        if (!res || !res.ok) return;
        const data = res.data;

        // Metrics
        document.getElementById('m-analyzed').textContent = data.totalFeedbackAnalyzed || 0;
        document.getElementById('m-strengths').textContent = data.topStrengths?.length || 0;
        document.getElementById('m-weaknesses').textContent = data.topWeaknesses?.length || 0;

        // Recommendations
        const rc = document.getElementById('recs-container');
        if (data.aiRecommendations?.length) {
            rc.innerHTML = data.aiRecommendations.map((r, i) =>
                `<div class="rec-card" style="animation-delay:${i * 0.1}s">
                    <div class="rec-icon">🎯</div>
                    <div><div class="rec-title">Action Item</div><div class="rec-text">${r}</div></div>
                </div>`
            ).join('');
        } else {
            rc.innerHTML = '<p style="color:var(--text-dim);padding:1rem;">Add recruiter feedback to your applications to get AI-powered recommendations.</p>';
        }

        renderWeaknessChart(data.topWeaknesses);
        renderRadarChart(data.topStrengths, data.topWeaknesses);
        loadTimeline();
    } catch (err) { console.error(err); }
}

async function loadTimeline() {
    try {
        const res = await window.apiFetch('/api/applications');
        const box = document.getElementById('timeline-box');
        if (!res || !res.ok) { box.innerHTML = '<p style="color:var(--text-dim);text-align:center;padding:2rem;">No data.</p>'; return; }

        const apps = res.data.filter(a => a.recruiterFeedback);
        if (!apps.length) { box.innerHTML = '<p style="color:var(--text-dim);text-align:center;padding:2rem;">No feedback records yet. Add recruiter feedback to your applications to see the timeline.</p>'; return; }

        box.innerHTML = apps.map(app => {
            let cls = 'neutral';
            if (app.sentimentResult === 'Positive') cls = 'positive';
            if (app.sentimentResult === 'Negative') cls = 'negative';
            return `
                <div class="tl-item ${cls}">
                    <div class="tl-content">
                        <div class="tl-header">
                            <div class="tl-company">${app.companyName} — ${app.jobRole}</div>
                            <div class="tl-date">${app.updatedAt ? new Date(app.updatedAt).toLocaleDateString('en-US', {month:'short', day:'numeric'}) : ''}</div>
                        </div>
                        <span class="badge badge-${cls === 'positive' ? 'success' : cls === 'negative' ? 'danger' : 'info'}" style="margin-bottom:0.5rem;">${app.sentimentResult || 'Mixed'}</span>
                        <div class="tl-feedback">"${app.recruiterFeedback}"</div>
                    </div>
                </div>`;
        }).join('');
    } catch (e) { console.error(e); }
}

function renderWeaknessChart(weaknesses) {
    const ctx = document.getElementById('weaknessChart');
    if (charts.weakness) charts.weakness.destroy();
    if (!weaknesses?.length) { ctx.parentElement.innerHTML = '<p style="color:var(--text-dim);text-align:center;margin-top:3rem;">No weakness data yet.</p>'; return; }

    charts.weakness = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: weaknesses.map(w => w.area),
            datasets: [{ data: weaknesses.map(w => w.count), backgroundColor: 'rgba(233, 69, 96, 0.6)', borderColor: 'rgba(233, 69, 96, 1)', borderWidth: 1, borderRadius: 6 }]
        },
        options: {
            indexAxis: 'y', responsive: true, maintainAspectRatio: false,
            plugins: { legend: { display: false } },
            scales: {
                x: { grid: { color: 'rgba(255,255,255,0.04)' }, ticks: { color: '#8892b0' } },
                y: { grid: { display: false }, ticks: { color: '#fff', font: { weight: 600 } } }
            }
        }
    });
}

function renderRadarChart(strengths, weaknesses) {
    const ctx = document.getElementById('radarChart');
    if (charts.radar) charts.radar.destroy();
    const cats = ['DSA', 'System Design', 'Communication', 'Behavioral', 'Domain Knowledge', 'Cultural Fit'];
    const sData = cats.map(c => strengths?.find(s => s.area.toLowerCase() === c.toLowerCase())?.count || 0);
    const wData = cats.map(c => weaknesses?.find(w => w.area.toLowerCase() === c.toLowerCase())?.count || 0);

    charts.radar = new Chart(ctx, {
        type: 'radar',
        data: {
            labels: cats,
            datasets: [
                { label: 'Strengths', data: sData, backgroundColor: 'rgba(0, 230, 118, 0.15)', borderColor: 'rgba(0, 230, 118, 0.8)', pointBackgroundColor: 'rgba(0, 230, 118, 1)' },
                { label: 'Weaknesses', data: wData, backgroundColor: 'rgba(255, 23, 68, 0.15)', borderColor: 'rgba(255, 23, 68, 0.8)', pointBackgroundColor: 'rgba(255, 23, 68, 1)' }
            ]
        },
        options: {
            responsive: true, maintainAspectRatio: false,
            scales: { r: { grid: { color: 'rgba(255,255,255,0.06)' }, angleLines: { color: 'rgba(255,255,255,0.06)' }, pointLabels: { color: '#8892b0', font: { size: 10 } }, ticks: { display: false } } },
            plugins: { legend: { position: 'bottom', labels: { color: '#8892b0', font: { family: 'Inter' }, usePointStyle: true } } }
        }
    });
}

document.addEventListener('DOMContentLoaded', loadInsights);
