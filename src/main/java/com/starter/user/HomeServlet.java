package com.starter.user;

import com.starter.user.avatar.UserAvatarDao;
import com.starter.util.LocaleUtil;
import com.starter.util.SessionKeys;
import java.io.IOException;
import java.util.Locale;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet(name = "HomeServlet", urlPatterns = "/user/home")
public class HomeServlet extends HttpServlet {

    private final UserAvatarDao avatarDao = new UserAvatarDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute(SessionKeys.CURRENT_USER);
        if (user == null) {
            response.sendRedirect(LocaleUtil.appendLanguage(request.getContextPath() + "/login", request));
            return;
        }

        request.setAttribute("userInitials", UserService.getInitials(user));
        request.setAttribute("userId", user.getId());
        request.setAttribute("userFullName", user.getFullName());
        request.setAttribute("userEmail", user.getEmail());
        request.setAttribute("welcomeTitle", LocaleUtil.format(request, "user.home.welcome.title", user.getFullName()));
        request.setAttribute("roleLabel", user.getRole() != null
                ? LocaleUtil.message(request, "role." + user.getRole().name().toLowerCase(Locale.ROOT)) : "");

        boolean hasAvatar = false;
        try { hasAvatar = avatarDao.findByUserId(user.getId()) != null; } catch (Exception ignored) {}
        request.setAttribute("hasAvatar", hasAvatar);

        request.getRequestDispatcher("/user/home.jsp").forward(request, response);
    }
}
