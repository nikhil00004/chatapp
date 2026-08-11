document.getElementById('registerForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  const errorBanner = document.getElementById('errorBanner');
  const submitBtn = document.getElementById('submitBtn');
  errorBanner.classList.remove('visible');

  const username = document.getElementById('username').value.trim();
  const email = document.getElementById('email').value.trim();
  const password = document.getElementById('password').value;

  submitBtn.disabled = true;
  submitBtn.textContent = 'Creating account...';

  try {
    await api.register(username, email, password);
    window.location.href = 'chat.html';
  } catch (err) {
    errorBanner.textContent = err.message;
    errorBanner.classList.add('visible');
    submitBtn.disabled = false;
    submitBtn.textContent = 'Sign Up';
  }
});

api.me().then(() => { window.location.href = 'chat.html'; }).catch(() => {});
