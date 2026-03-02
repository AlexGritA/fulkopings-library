package se.example.fulkopingslibrary.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.hibernate.Session;
import se.example.fulkopingslibrary.model.User;
import se.example.fulkopingslibrary.service.LoanService;
import se.example.fulkopingslibrary.service.UserService;
import se.example.fulkopingslibrary.util.HibernateUtil;

import java.io.IOException;

@WebServlet("/user")
public class UserServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");

        if (action == null) {
            action = "login"; // standard-action
        }

        switch (action) {
            case "login":
                request.getRequestDispatcher("/WEB-INF/login.jsp").forward(request, response);
                break;

            case "register":
                request.getRequestDispatcher("/WEB-INF/register.jsp").forward(request, response);
                break;

            case "profile":
                HttpSession session = request.getSession(false);
                User currentUser = session != null ? (User) session.getAttribute("user") : null;
                if (currentUser != null) {
                    try (Session hibSession = HibernateUtil.getSessionFactory().openSession()) {
                        request.setAttribute("activeLoans", LoanService.getActiveLoans(hibSession, currentUser));
                        request.setAttribute("loanHistory", LoanService.getLoanHistory(hibSession, currentUser));
                    }
                    request.setAttribute("user", currentUser);
                    request.getRequestDispatcher("/WEB-INF/profile.jsp").forward(request, response);
                } else {
                    response.sendRedirect("user?action=login");
                }
                break;

            case "logout":
                request.getSession().invalidate();
                response.sendRedirect("user?action=login");
                break;

            default:
                // Om action är något okänt, gå till login
                request.getRequestDispatcher("/WEB-INF/login.jsp").forward(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        String action = request.getParameter("action");

        HttpSession httpSession = request.getSession(); // Servlet session

        try (Session hibernateSession = HibernateUtil.getSessionFactory().openSession()) {
            hibernateSession.beginTransaction();

            switch (action != null ? action : "") {
                case "login":
                    String username = request.getParameter("username");
                    String password = request.getParameter("password");
                    User user = UserService.authenticate(hibernateSession, username, password);

                    if (user != null) {
                        System.out.println("DEBUG LOGIN - username: " + user.getUsername() + " role: " + user.getRole());
                        httpSession.setAttribute("user", user);
                        response.sendRedirect(request.getContextPath() + "/index.jsp");
                    } else {
                        request.setAttribute("error", "Fel användarnamn eller lösenord");
                        request.getRequestDispatcher("/WEB-INF/login.jsp").forward(request, response);
                    }
                    break;
                    
                case "logout":
                    if (request.getSession(false) != null) {
                        request.getSession().invalidate(); // loggar ut
                    }
                    response.sendRedirect("index.jsp");
                    break;

                case "register":
                    String fullName = request.getParameter("fullName");
                    String regUsername = request.getParameter("username");
                    String email = request.getParameter("email");
                    String regPassword = request.getParameter("password");

                    User newUser = UserService.register(hibernateSession, fullName, regUsername, email, regPassword);
                    if (newUser != null) {
                        httpSession.setAttribute("user", newUser);
                        response.sendRedirect("index.jsp");
                    } else {
                        request.setAttribute("error", "Registreringen misslyckades (användarnamn/epost upptaget)");
                        request.getRequestDispatcher("/WEB-INF/register.jsp").forward(request, response);
                    }
                    break;

                case "updateProfile":
                    User currentUser = (User) httpSession.getAttribute("user");
                    if (currentUser != null) {
                        String updatedName = request.getParameter("fullName");
                        String updatedEmail = request.getParameter("email");
                        UserService.updateProfile(hibernateSession, currentUser, updatedName, updatedEmail);
                        httpSession.setAttribute("user", currentUser);
                        request.setAttribute("message", "Profil uppdaterad!");
                        request.setAttribute("user", currentUser);
                        request.getRequestDispatcher("/WEB-INF/profile.jsp").forward(request, response);
                    } else {
                        response.sendRedirect("user?action=login");
                    }
                    break;

                default:
                    response.sendRedirect("user?action=login");
            }

            hibernateSession.getTransaction().commit();
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Fel: " + e.getMessage());
            request.getRequestDispatcher("/WEB-INF/user.jsp").forward(request, response);
        }
    }
}