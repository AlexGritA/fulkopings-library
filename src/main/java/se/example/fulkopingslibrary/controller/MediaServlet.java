package se.example.fulkopingslibrary.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.hibernate.Session;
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
                // Detaljvy
                int mediaId = Integer.parseInt(idParam);
                Media media = MediaService.findById(session, mediaId);
                req.setAttribute("media", media);

                User user = (User) req.getSession().getAttribute("user");
                if (user != null && media instanceof se.example.fulkopingslibrary.model.Book) {
                    boolean loanedByUser =
                            LoanService.getActiveLoanForMedia(session, media) != null
                                    && LoanService.getActiveLoanForMedia(session, media).getUser().getId() == user.getId();

                    req.setAttribute("loanedByUser", loanedByUser);
                }

                req.getRequestDispatcher("/WEB-INF/detail.jsp").forward(req, resp);
                return;
            }

            // Lista / sök
            List<Media> mediaList;

            if (q != null && !q.trim().isEmpty()) {
                mediaList = MediaService.searchByTitle(session, q);
            } else {
                mediaList = MediaService.findAll(session);
            }

            req.setAttribute("mediaList", mediaList);
            req.getRequestDispatcher("/WEB-INF/list.jsp").forward(req, resp);
        }
    }
}