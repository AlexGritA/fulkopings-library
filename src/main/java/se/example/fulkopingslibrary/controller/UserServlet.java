package se.example.fulkopingslibrary.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.hibernate.Session;
import se.example.fulkopingslibrary.model.User;
import se.example.fulkopingslibrary.service.UserService;
import se.example.fulkopingslibrary.util.HibernateUtil;

import java.io.IOException;

@WebServlet("/user")
public class UserServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");

        HttpSession session = request.getSession();
        User currentUser = (User) session.getAttribute("user");

        switch (action != null ? action : "") {
            case "logout":
                session.invalidate();
                response.sendRedirect("user?action=login");
                return;

            case "login":
                request.getRequestDispatcher("/WEB-INF/login.jsp").forward(request, response);
                return;
            case "register":
                request.getRequestDispatcher("/WEB-INF/register.jsp").forward(request, response);
                return;

            case "profile":
                if (currentUser != null) {
                    request.setAttribute("user", currentUser);
                    request.getRequestDispatcher("/WEB-INF/profile.jsp").forward(request, response);
                } else {
                    response.sendRedirect("user?action=login");
                }
                return;

            default:
                response.sendRedirect("user?action=login");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            session.beginTransaction();

            switch (action != null ? action : "") {
                case "login":
                    String username = request.getParameter("username");
                    String password = request.getParameter("password");
                    User user = UserService.authenticate(session, username, password);
                    if (user != null) {
                        request.getSession().setAttribute("user", user);
                        response.sendRedirect("books");
                        return;
                    } else {
                        request.setAttribute("error", "Fel användarnamn eller lösenord");
                        request.getRequestDispatcher("/WEB-INF/user.jsp").forward(request, response);
                        return;
                    }

                case "register":
                    String fullName = request.getParameter("fullName");
                    String regUsername = request.getParameter("username");
                    String email = request.getParameter("email");
                    String regPassword = request.getParameter("password");

                    User newUser = UserService.register(session, fullName, regUsername, email, regPassword);
                    if (newUser != null) {
                        request.getSession().setAttribute("user", newUser);
                        response.sendRedirect("books");
                        return;
                    } else {
                        request.setAttribute("error", "Registreringen misslyckades (användarnamn/epost upptaget)");
                        request.getRequestDispatcher("/WEB-INF/user.jsp").forward(request, response);
                        return;
                    }

                case "updateProfile":
                    User currentUser = (User) request.getSession().getAttribute("user");
                    if (currentUser != null) {
                        String updatedName = request.getParameter("fullName");
                        String updatedEmail = request.getParameter("email");

                        UserService.updateProfile(session, currentUser, updatedName, updatedEmail);

                        request.getSession().setAttribute("user", currentUser);
                        request.setAttribute("message", "Profil uppdaterad!");
                        request.setAttribute("user", currentUser);
                        request.getRequestDispatcher("/WEB-INF/profile.jsp").forward(request, response);
                        return;
                    }
                    break;

                default:
                    response.sendRedirect("user?action=login");
            }

            session.getTransaction().commit();
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Fel: " + e.getMessage());
            request.getRequestDispatcher("/WEB-INF/user.jsp").forward(request, response);
        }
    }
}