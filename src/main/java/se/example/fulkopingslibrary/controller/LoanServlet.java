package se.example.fulkopingslibrary.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.hibernate.Session;
import se.example.fulkopingslibrary.model.Book;
import se.example.fulkopingslibrary.model.User;
import se.example.fulkopingslibrary.model.Loan;
import se.example.fulkopingslibrary.service.BookService;
import se.example.fulkopingslibrary.service.LoanService;
import se.example.fulkopingslibrary.util.HibernateUtil;

import java.io.IOException;

@WebServlet("/loan")
public class LoanServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action"); // "borrow" eller "return"
        int bookId = Integer.parseInt(request.getParameter("bookId"));

        User currentUser = (User) request.getSession().getAttribute("user");

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            session.beginTransaction();

            Book book = BookService.findById(session, bookId);
            if (book == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Boken finns inte.");
                return;
            }

            if ("return".equals(action)) {
                Loan activeLoan = LoanService.getActiveLoanForBook(session, book);
                if (activeLoan != null && activeLoan.getUser().equals(currentUser)) {
                    LoanService.expireLoan(session, activeLoan);
                    request.setAttribute("message", "Boken återlämnad!");
                } else {
                    request.setAttribute("message", "Du kan inte återlämna denna bok.");
                }
            } else {
                // default = borrow
                Loan newLoan = LoanService.createLoan(session, currentUser, book);
                if (newLoan != null) {
                    request.setAttribute("message", "Boken utlånad!");
                } else {
                    request.setAttribute("message", "Boken kunde inte lånas (kanske redan utlånad eller reserverad).");
                }
            }

            session.getTransaction().commit();
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("message", "Fel uppstod: " + e.getMessage());
        }

        // Skicka tillbaka till detaljvy
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            request.setAttribute("book", BookService.findById(session, bookId));
        }
        request.getRequestDispatcher("/WEB-INF/detail.jsp").forward(request, response);
    }
}