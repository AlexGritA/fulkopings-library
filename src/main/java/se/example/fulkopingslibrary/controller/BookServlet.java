package se.example.fulkopingslibrary.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.hibernate.Session;
import se.example.fulkopingslibrary.model.Book;
import se.example.fulkopingslibrary.model.Loan;
import se.example.fulkopingslibrary.model.User;
import se.example.fulkopingslibrary.service.BookService;
import se.example.fulkopingslibrary.service.LoanService;
import se.example.fulkopingslibrary.service.ReservationService;
import se.example.fulkopingslibrary.util.HibernateUtil;

import java.io.IOException;
import java.util.List;

@WebServlet({"/books", "/book"})
public class BookServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String idParam = req.getParameter("id");

            if (idParam != null) {
                // Detaljvy
                int bookId = Integer.parseInt(idParam);
                Book book = BookService.findById(session, bookId);
                req.setAttribute("book", book);

                // Kontrollera om användaren är inloggad
                User user = (User) req.getSession().getAttribute("user");
                if (user != null) {
                    // Kontrollera om boken är lånad av denna användare
                    List<Loan> activeLoans = LoanService.getActiveLoans(session, user);
                    boolean loanedByUser = activeLoans.stream()
                            .anyMatch(loan -> loan.getBook().getId() == bookId);
                    req.setAttribute("loanedByUser", loanedByUser);
                }

                req.getRequestDispatcher("/WEB-INF/detail.jsp").forward(req, resp);
            } else {
                // Lista alla böcker
                List<Book> books = BookService.findAll(session);
                req.setAttribute("books", books);
                req.getRequestDispatcher("/WEB-INF/list.jsp").forward(req, resp);
            }
        }
    }
}