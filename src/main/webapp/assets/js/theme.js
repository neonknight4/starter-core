function toggleTheme() {
    var html = document.documentElement;
    var current = html.getAttribute('data-theme') || 'dark';
    var next = current === 'light' ? 'dark' : 'light';
    html.setAttribute('data-theme', next);
    updateThemeToggleIcons(next);

    var ctx = document.documentElement.dataset.ctx || '';
    var body = new URLSearchParams();
    body.append('theme', next);
    fetch(ctx + '/update-theme', {
        method: 'POST',
        headers: {'Content-Type': 'application/x-www-form-urlencoded'},
        body: body.toString()
    });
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
    var theme = document.documentElement.getAttribute('data-theme') || 'dark';
    updateThemeToggleIcons(theme);
});
