package se.example.fulkopingslibrary.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.hibernate.Session;
import se.example.fulkopingslibrary.model.Book;
import se.example.fulkopingslibrary.model.Media;
import se.example.fulkopingslibrary.model.User;
import se.example.fulkopingslibrary.service.LoanService;
import se.example.fulkopingslibrary.service.MediaService;
import se.example.fulkopingslibrary.util.HibernateUtil;

import java.io.IOException;
import java.util.List;

@WebServlet({"/media", "/media/detail"})
public class MediaServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            String idParam = req.getParameter("id");
            String q = req.getParameter("q");

            if (idParam != null) {
                // -----------------------------
                // Detaljvy för ett enskilt media
                // -----------------------------
                int mediaId = Integer.parseInt(idParam);
                Media media = MediaService.findById(session, mediaId);

                if (media == null) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Media finns inte.");
                    return;
                }

                req.setAttribute("media", media);

                // Kolla om användaren har ett aktivt lån
                User user = (User) req.getSession().getAttribute("user");
                if (user != null && media instanceof Book) {
                    var activeLoan = LoanService.getActiveLoanForMedia(session, media);
                    boolean loanedByUser = activeLoan != null && activeLoan.getUser().getId() == user.getId();
                    req.setAttribute("loanedByUser", loanedByUser);
                }

                req.getRequestDispatcher("/WEB-INF/detail.jsp").forward(req, resp);
                return;
            }

            // -----------------------------
            // Lista / sök media
            // -----------------------------
            List<Media> mediaList;
            if (q != null && !q.trim().isEmpty()) {
                mediaList = MediaService.searchByTitle(session, q.trim());
            } else {
                mediaList = MediaService.findAll(session);
            }

            req.setAttribute("mediaList", mediaList);
            req.getRequestDispatcher("/WEB-INF/list.jsp").forward(req, resp);

        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("errorMessage", "Fel vid hämtning av media: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/list.jsp").forward(req, resp);
        }
    }
}