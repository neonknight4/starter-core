function toggleTheme() {
    var html = document.documentElement;
    var current = html.getAttribute('data-theme') || 'dark';
    var next = current === 'light' ? 'dark' : 'light';
    html.setAttribute('data-theme', next);
    localStorage.setItem('starter-theme', next);
    updateThemeToggleIcons(next);
}

function updateThemeToggleIcons(theme) {
    document.querySelectorAll('.theme-toggle-icon-sun').forEach(function(el) {
        el.style.display = theme === 'dark' ? '' : 'none';
    });
    document.querySelectorAll('.theme-toggle-icon-moon').forEach(function(el) {
        el.style.display = theme === 'light' ? '' : 'none';
    });
}

document.addEventListener('DOMContentLoaded', function() {
    var theme = localStorage.getItem('starter-theme') || 'dark';
    updateThemeToggleIcons(theme);
});
