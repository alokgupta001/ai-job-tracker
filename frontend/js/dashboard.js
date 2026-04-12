// Dashboard Logic
async function loadDashboardData() {
  try {
    const res = await window.apiFetch('/api/dashboard/stats');
    if (!res || !res.ok) return;

    const d = res.data;
    const container = document.getElementById('stats-container');
    container.innerHTML = `
      <div class="stat-card animate-in stagger-1">
        <div class="stat-icon">📋</div>
        <div class="stat-label">Total Applications</div>
        <div class="stat-value">${d.totalApplications || 0}</div>
      </div>
      <div class="stat-card animate-in stagger-2">
        <div class="stat-icon">💬</div>
        <div class="stat-label">Interviews</div>
        <div class="stat-value">${d.interviews || 0}</div>
      </div>
      <div class="stat-card animate-in stagger-3">
        <div class="stat-icon">🏆</div>
        <div class="stat-label">Offers</div>
        <div class="stat-value">${d.offers || 0}</div>
      </div>
      <div class="stat-card animate-in stagger-4">
        <div class="stat-icon">⛔</div>
        <div class="stat-label">Rejected</div>
        <div class="stat-value">${d.rejections || 0}</div>
      </div>
    `;

    renderChart(d.applied || 0, d.interviews || 0, d.rejections || 0, d.offers || 0);
    loadActivity();
    loadAiTips(d);
  } catch (err) {
    console.error(err);
  }
}

function renderChart(applied, interviews, rejected, offers) {
  const ctx = document.getElementById('applicationsChart');
  if (!ctx) return;
  new Chart(ctx, {
    type: 'doughnut',
    data: {
      labels: ['Applied', 'Interviewing', 'Rejected', 'Offers'],
      datasets: [{
        data: [applied, interviews, rejected, offers],
        backgroundColor: [
          'rgba(0, 212, 255, 0.75)',
          'rgba(123, 97, 255, 0.75)',
          'rgba(255, 23, 68, 0.75)',
          'rgba(0, 230, 118, 0.75)'
        ],
        borderColor: 'transparent',
        borderWidth: 0,
        hoverOffset: 8,
        spacing: 3
      }]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      cutout: '72%',
      plugins: {
        legend: {
          position: 'bottom',
          labels: { color: '#8892b0', font: { family: 'Inter', size: 12 }, padding: 20, usePointStyle: true, pointStyleWidth: 8 }
        }
      }
    }
  });
}

async function loadActivity() {
  try {
    const res = await window.apiFetch('/api/applications');
    const feed = document.getElementById('activity-feed');
    if (!res || !res.ok) { feed.innerHTML = '<p style="color:var(--text-dim)">No activity yet.</p>'; return; }

    const apps = res.data.slice(0, 6);
    feed.innerHTML = apps.map(app => {
      let dotClass = 'neutral';
      if (app.sentimentResult === 'Positive') dotClass = 'positive';
      if (app.sentimentResult === 'Negative') dotClass = 'negative';
      return `
        <div class="activity-item">
          <div class="activity-dot ${dotClass}"></div>
          <div class="activity-text"><strong style="color:var(--text-primary)">${app.companyName}</strong> — ${app.jobRole} <span class="badge badge-${app.status === 'Applied' ? 'warning' : app.status === 'Rejected' ? 'danger' : app.status === 'Offer Received' ? 'success' : 'info'}" style="margin-left:6px">${app.status}</span></div>
          <div class="activity-time">${app.applicationDate ? new Date(app.applicationDate).toLocaleDateString('en-US', {month:'short', day:'numeric'}) : ''}</div>
        </div>`;
    }).join('');
  } catch (e) { console.error(e); }
}

function loadAiTips(data) {
  const container = document.getElementById('ai-tips-list');
  const tips = [];
  const total = data.totalApplications || 0;
  const rate = total > 0 ? Math.round((data.interviews / total) * 100) : 0;

  if (rate < 20) tips.push("🎯 Your interview rate is " + rate + "%. Try tailoring resumes using the ATS tool to improve keyword match.");
  if (data.rejections > data.interviews) tips.push("📝 You have more rejections than interviews. Consider getting feedback analyzed in AI Insights.");
  if (data.offers === 0 && total > 5) tips.push("💡 No offers yet from " + total + " applications. Focus on quality over quantity.");
  if (total < 5) tips.push("🚀 Keep going! You have " + total + " applications. Aim for 10+ per week for best results.");
  tips.push("✨ Use the ATS Simulation tool to score your resume against job descriptions before applying.");

  container.innerHTML = tips.map(t => `<div class="ai-tip-item">${t}</div>`).join('');
}

document.addEventListener('DOMContentLoaded', loadDashboardData);
