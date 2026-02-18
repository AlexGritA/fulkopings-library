package se.example.fulkopingslibrary.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.hibernate.Session;
import se.example.fulkopingslibrary.model.Book;
import se.example.fulkopingslibrary.model.User;
import se.example.fulkopingslibrary.service.ReservationService;
import se.example.fulkopingslibrary.util.HibernateUtil;

import java.io.IOException;

@WebServlet("/reservation")
public class ReservationServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int mediaId = Integer.parseInt(request.getParameter("mediaId"));
        User user = (User) request.getSession().getAttribute("user");
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            session.beginTransaction();
            Book book = session.get(Book.class, mediaId);
            if (book != null) {
                ReservationService.createReservation(session, user, book, book.getMediaType().getLoanDays());
            }
            session.getTransaction().commit();
        }
        response.sendRedirect(request.getContextPath() + "/media?id=" + mediaId);
    }
}