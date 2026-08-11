async function init() {
  const user = await requireAuth();
  if (!user) return;

  const initials = (user.username || '?').slice(0, 2).toUpperCase();
  const joined = user.createdAt ? new Date(user.createdAt).toLocaleDateString() : '-';

  document.getElementById('profileCard').innerHTML = `
    <div class="avatar">${escapeHtml(initials)}</div>
    <div class="profile-field">
      <div class="profile-field-label">Username</div>
      <div class="profile-field-value">${escapeHtml(user.username)}</div>
    </div>
    <div class="profile-field">
      <div class="profile-field-label">Email</div>
      <div class="profile-field-value">${escapeHtml(user.email)}</div>
    </div>
    <div class="profile-field">
      <div class="profile-field-label">Status</div>
      <div class="profile-field-value">${user.status === 'online' ? '🟢 Online' : '⚪ Offline'}</div>
    </div>
    <div class="profile-field">
      <div class="profile-field-label">Member since</div>
      <div class="profile-field-value">${joined}</div>
    </div>
  `;

  document.getElementById('logoutBtn').addEventListener('click', async () => {
    await api.logout();
    window.location.href = 'login.html';
  });
}

init();
