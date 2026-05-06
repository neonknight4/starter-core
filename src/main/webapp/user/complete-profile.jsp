<%@page import="com.starter.util.LocaleUtil"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="${lang}" data-role="user">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>${i18n['onboarding.meta.title']}</title>
        <link rel="preconnect" href="https://fonts.googleapis.com">
        <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
        <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=JetBrains+Mono:wght@400;500&display=swap" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app.css">
        <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/assets/favicon.svg">
        <script src="${pageContext.request.contextPath}/assets/js/theme.js" defer></script>
    </head>
    <body>

        <div class="onboarding-page">
            <div class="onboarding-card">

                <div class="onboarding-icon">
                    <svg width="20" height="20"><use href="${pageContext.request.contextPath}/assets/icons.svg#lock"></use></svg>
                </div>

                <h1 class="onboarding-title">${i18n['onboarding.heading']}</h1>
                <p class="onboarding-desc"><%= LocaleUtil.format(request, "onboarding.subheading", request.getAttribute("displayName"))%></p>

                <form method="post" action="${pageContext.request.contextPath}/complete-profile?lang=${lang}" class="onboarding-form">
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

                    <% if (request.getAttribute("errorMessage") != null) { %>
                    <div class="alert-error">${requestScope.errorMessage}</div>
                    <% }%>

                    <div class="field-group">
                        <label class="field-label" for="newPassword">${i18n['onboarding.new_password.label']}</label>
                        <input class="field-input" id="newPassword" name="newPassword" type="password"
                               placeholder="${i18n['onboarding.new_password.placeholder']}" autocomplete="new-password" required>
                        <div class="pw-strength" id="pwStrength">
                            <div class="pw-bars" id="pwBars">
                                <div class="pw-bar" id="bar0"></div>
                                <div class="pw-bar" id="bar1"></div>
                                <div class="pw-bar" id="bar2"></div>
                                <div class="pw-bar" id="bar3"></div>
                            </div>
                            <span class="pw-strength-label" id="pwLabel"></span>
                        </div>
                    </div>

                    <div class="field-group">
                        <label class="field-label" for="confirmPassword">${i18n['onboarding.confirm_password.label']}</label>
                        <input class="field-input" id="confirmPassword" name="confirmPassword" type="password"
                               placeholder="${i18n['onboarding.confirm_password.placeholder']}" autocomplete="new-password" required>
                        <div class="pw-match-hint" id="pwMatchHint"></div>
                    </div>

                    <div class="pw-requirements">
                        <div class="pw-req-eyebrow">${i18n['onboarding.requirements.label']}</div>
                        <div class="pw-req-item" id="req-len">
                            <span class="pw-req-icon">
                                <span class="pw-req-dot"></span>
                                <svg class="pw-req-check" width="13" height="13"><use href="${pageContext.request.contextPath}/assets/icons.svg#check"></use></svg>
                            </span>
                            ${i18n['onboarding.req.length']}
                        </div>
                        <div class="pw-req-item" id="req-upper">
                            <span class="pw-req-icon">
                                <span class="pw-req-dot"></span>
                                <svg class="pw-req-check" width="13" height="13"><use href="${pageContext.request.contextPath}/assets/icons.svg#check"></use></svg>
                            </span>
                            ${i18n['onboarding.req.uppercase']}
                        </div>
                        <div class="pw-req-item" id="req-digit">
                            <span class="pw-req-icon">
                                <span class="pw-req-dot"></span>
                                <svg class="pw-req-check" width="13" height="13"><use href="${pageContext.request.contextPath}/assets/icons.svg#check"></use></svg>
                            </span>
                            ${i18n['onboarding.req.digit']}
                        </div>
                        <div class="pw-req-item" id="req-special">
                            <span class="pw-req-icon">
                                <span class="pw-req-dot"></span>
                                <svg class="pw-req-check" width="13" height="13"><use href="${pageContext.request.contextPath}/assets/icons.svg#check"></use></svg>
                            </span>
                            ${i18n['onboarding.req.special']}
                        </div>
                    </div>

                    <button type="submit" class="onboarding-submit">
                        ${i18n['onboarding.submit']}
                    </button>

                </form>

                <div class="onboarding-footer">
                    <a href="${pageContext.request.contextPath}/logout?lang=${lang}">${i18n['common.logout']}</a>
                </div>

            </div>
        </div>

        <script>
            (function () {
                var pw = document.getElementById('newPassword');
                var confirm = document.getElementById('confirmPassword');
                var strength = document.getElementById('pwStrength');
                var bars = [
                    document.getElementById('bar0'),
                    document.getElementById('bar1'),
                    document.getElementById('bar2'),
                    document.getElementById('bar3')
                ];
                var label = document.getElementById('pwLabel');
                var matchHint = document.getElementById('pwMatchHint');

                var reqs = {
                    'req-len': function (v) {
                        return v.length >= 8;
                    },
                    'req-upper': function (v) {
                        return /[A-Z]/.test(v);
                    },
                    'req-digit': function (v) {
                        return /[0-9]/.test(v);
                    },
                    'req-special': function (v) {
                        return /[^A-Za-z0-9]/.test(v);
                    }
                };

                var colors = ['var(--text-quaternary)', 'var(--danger)', 'var(--danger)', 'var(--warning)', 'var(--success)'];
                var labels = ['', 'SLABA', 'SLABA', 'SREDNJA', 'JAKA'];

                function updatePw() {
                    var v = pw.value;
                    var score = 0;

                    Object.keys(reqs).forEach(function (id) {
                        var ok = reqs[id](v);
                        if (ok)
                            score++;
                        var el = document.getElementById(id);
                        if (ok)
                            el.classList.add('is-ok');
                        else
                            el.classList.remove('is-ok');
                    });

                    if (v) {
                        strength.classList.add('is-visible');
                        var color = colors[score];
                        bars.forEach(function (bar, i) {
                            bar.style.background = i < score ? color : 'var(--bg-3)';
                        });
                        label.textContent = labels[score];
                        label.style.color = color;
                    } else {
                        strength.classList.remove('is-visible');
                    }
                }

                function updateMatch() {
                    if (!confirm.value) {
                        matchHint.textContent = '';
                        return;
                    }
                    if (pw.value !== confirm.value) {
                        matchHint.textContent = 'Lozinke se ne poklapaju.';
                    } else {
                        matchHint.textContent = '';
                    }
                }

                pw.addEventListener('input', updatePw);
                confirm.addEventListener('input', updateMatch);
                pw.addEventListener('input', updateMatch);
            })();
        </script>

    </body>
</html>
