document.getElementById('loginForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  const errorBanner = document.getElementById('errorBanner');
  const submitBtn = document.getElementById('submitBtn');
  errorBanner.classList.remove('visible');

  const usernameOrEmail = document.getElementById('usernameOrEmail').value.trim();
  const password = document.getElementById('password').value;

  submitBtn.disabled = true;
  submitBtn.textContent = 'Logging in...';

  try {
    await api.login(usernameOrEmail, password);
    window.location.href = 'chat.html';
  } catch (err) {
    errorBanner.textContent = err.message;
    errorBanner.classList.add('visible');
    submitBtn.disabled = false;
    submitBtn.textContent = 'Log In';
  }
});

// If already logged in, skip straight to chat.
api.me().then(() => { window.location.href = 'chat.html'; }).catch(() => {});
