package com.itsinbox.starter.beans;

import com.itsinbox.starter.model.User;
import com.itsinbox.starter.service.AuthService;
import com.itsinbox.starter.util.SessionKeys;
import java.io.Serializable;
import java.sql.SQLException;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;

@Named
@SessionScoped
public class AdminLoginBean implements Serializable {

    private final AuthService authService = new AuthService();

    private String email;
    private String password;

    public String login() {
        try {
            User user = authService.loginAdminUser(email, password);
            if (user == null) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR,
                                "Neuspesan login", "Nalog ne postoji ili nema admin pristup."));
                return null;
            }

            HttpSession session = (HttpSession) FacesContext.getCurrentInstance()
                    .getExternalContext().getSession(true);
            session.setAttribute(SessionKeys.CURRENT_USER, user);
            clearCredentials();
            if (user.isMustChangePassword()) {
                return "/user/complete-profile.jsp?faces-redirect=true";
            }
            return "/admin/dashboard.xhtml?faces-redirect=true";
        } catch (SQLException ex) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "DB greska", "Proveri konekciju i query konfiguraciju."));
            return null;
        }
    }

    public User getCurrentUser() {
        return (User) FacesContext.getCurrentInstance().getExternalContext()
                .getSessionMap().get(SessionKeys.CURRENT_USER);
    }

    public String getDisplayRole() {
        User user = getCurrentUser();
        return user == null ? "" : user.getRole().name();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    private void clearCredentials() {
        this.email = null;
        this.password = null;
    }
}
