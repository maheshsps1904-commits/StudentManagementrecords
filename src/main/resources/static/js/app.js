(function () {
  const root = document.documentElement;

  // Theme toggle
  const themeBtn = document.getElementById('themeToggle');
  const syncIcon = () => {
    if (!themeBtn) return;
    themeBtn.querySelector('i').className =
      root.getAttribute('data-theme') === 'dark' ? 'bi bi-sun' : 'bi bi-moon-stars';
  };
  syncIcon();
  if (themeBtn) {
    themeBtn.addEventListener('click', () => {
      const dark = root.getAttribute('data-theme') === 'dark';
      if (dark) root.removeAttribute('data-theme');
      else root.setAttribute('data-theme', 'dark');
      try { localStorage.setItem('theme', dark ? 'light' : 'dark'); } catch (e) {}
      syncIcon();
    });
  }

  // Mobile sidebar
  const sidebar = document.getElementById('sidebar');
  const menuBtn = document.getElementById('menuToggle');
  if (menuBtn && sidebar) {
    menuBtn.addEventListener('click', (e) => { e.stopPropagation(); sidebar.classList.toggle('open'); });
    document.addEventListener('click', (e) => {
      if (sidebar.classList.contains('open') && !sidebar.contains(e.target)) sidebar.classList.remove('open');
    });
  }

  // Count-up numbers
  const reduce = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  document.querySelectorAll('[data-count]').forEach((el) => {
    const target = parseInt(el.dataset.count, 10) || 0;
    if (reduce || target === 0) { el.textContent = target; return; }
    const start = performance.now(), dur = 1100;
    const tick = (now) => {
      const p = Math.min((now - start) / dur, 1);
      el.textContent = Math.round(target * (1 - Math.pow(1 - p, 3)));
      if (p < 1) requestAnimationFrame(tick);
    };
    requestAnimationFrame(tick);
  });

  // Department bars grow to their width
  requestAnimationFrame(() => {
    document.querySelectorAll('.bar-fill').forEach((bar) => { bar.style.width = bar.style.getPropertyValue('--w'); });
  });

  // Delete confirmation modal
  const delModal = document.getElementById('deleteModal');
  if (delModal) {
    delModal.addEventListener('show.bs.modal', (ev) => {
      const btn = ev.relatedTarget;
      delModal.querySelector('#deleteName').textContent = btn.dataset.name;
      delModal.querySelector('form').action = btn.dataset.action;
    });
  }

  // Toasts
  document.querySelectorAll('.toast').forEach((t) => new bootstrap.Toast(t, { delay: 4000 }).show());

  // Reopen department modal after a failed save
  const reopen = document.getElementById('reopenModal');
  if (reopen) new bootstrap.Modal(document.getElementById('deptModal')).show();
})();

// Carousel: don't auto-advance when the visitor prefers reduced motion
(function () {
  const el = document.getElementById('heroCarousel');
  if (el && window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
    bootstrap.Carousel.getOrCreateInstance(el).pause();
    el.removeAttribute('data-bs-ride');
  }
})();

// Show / hide password
document.querySelectorAll('[data-toggle-password]').forEach((btn) => {
  btn.addEventListener('click', () => {
    const input = document.getElementById(btn.dataset.togglePassword);
    const show = input.type === 'password';
    input.type = show ? 'text' : 'password';
    btn.querySelector('i').className = show ? 'bi bi-eye-slash' : 'bi bi-eye';
    btn.setAttribute('aria-label', show ? 'Hide password' : 'Show password');
  });
});
