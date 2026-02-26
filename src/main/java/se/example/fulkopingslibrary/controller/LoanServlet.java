package se.example.fulkopingslibrary.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.hibernate.Session;
import se.example.fulkopingslibrary.model.Loan;
import se.example.fulkopingslibrary.model.Media;
import se.example.fulkopingslibrary.model.User;
import se.example.fulkopingslibrary.service.LoanService;
import se.example.fulkopingslibrary.service.MediaService;
import se.example.fulkopingslibrary.util.HibernateUtil;

import java.io.IOException;

@WebServlet("/loan")
public class LoanServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        String action = request.getParameter("action"); // "return" eller null
        int mediaId = Integer.parseInt(request.getParameter("mediaId"));

        User currentUser = (User) request.getSession().getAttribute("user");

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            session.beginTransaction();

            Media media = session.createQuery(
                            "SELECT m FROM Media m JOIN FETCH m.mediaType WHERE m.id = :id", Media.class)
                    .setParameter("id", mediaId)
                    .uniqueResult();

            if (media == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Media finns inte.");
                return;
            }

            if ("return".equals(action)) {
                Loan activeLoan = LoanService.getActiveLoanForMedia(session, media);

                if (activeLoan != null && activeLoan.getUser().getId() == currentUser.getId()) {
                    LoanService.expireLoan(session, activeLoan);
                    request.setAttribute("message", "Återlämnad!");
                } else {
                    request.setAttribute("message", "Du kan inte återlämna detta media.");
                }

            } else {
                // default = borrow
                Loan newLoan = LoanService.createLoan(session, currentUser, media);

                if (newLoan != null) {
                    request.setAttribute("message", "Utlånad!");
                } else {
                    request.setAttribute("message", "Kunde inte lånas (kanske redan utlånad).");
                }
            }

            session.getTransaction().commit();

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("message", "Fel uppstod: " + e.getMessage());
        }

        // Skicka tillbaka till detaljvy
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Media updatedMedia = session.createQuery(
                            "SELECT m FROM Media m JOIN FETCH m.mediaType WHERE m.id = :id", Media.class)
                    .setParameter("id", mediaId)
                    .uniqueResult();
            request.setAttribute("media", updatedMedia);

            // ADD THIS — set loanedByUser so the correct button shows
            if (updatedMedia != null && currentUser != null) {
                var activeLoan = LoanService.getActiveLoanForMedia(session, updatedMedia);
                boolean loanedByUser = activeLoan != null && activeLoan.getUser().getId() == currentUser.getId();
                request.setAttribute("loanedByUser", loanedByUser);
            }
        }

        request.getRequestDispatcher("/WEB-INF/detail.jsp").forward(request, response);
    }
}