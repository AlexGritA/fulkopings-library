package se.example.fulkopingslibrary.service;

import org.hibernate.Session;
import org.hibernate.query.Query;
import se.example.fulkopingslibrary.model.Book;
import se.example.fulkopingslibrary.model.Reservation;
import se.example.fulkopingslibrary.model.User;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class ReservationService {

    // CREATE - reservera bok
    public static Reservation reserveBook(Session session, User user, Book book, int days) {
        // Kontrollera om användaren redan reserverat boken
        String hql = "FROM Reservation r WHERE r.book = :book AND r.user = :user AND r.active = true";
        List<Reservation> existing = session.createQuery(hql, Reservation.class)
                .setParameter("book", book)
                .setParameter("user", user)
                .list();

        if (!existing.isEmpty()) {
            System.out.println("Du har redan reserverat denna bok.");
            return existing.get(0);
        }

        // Kontrollera om boken är tillgänglig
        if (book.isAvailable()) {
            System.out.println("Boken är tillgänglig, behöver inte reserveras.");
            return null;
        }

        // Skapa reservation
        Reservation reservation = new Reservation();
        reservation.setBook(book);
        reservation.setUser(user);
        reservation.setStartDate(LocalDateTime.now());
        reservation.setEndDate(LocalDate.now().plusDays(days));
        reservation.setActive(true);

        session.save(reservation);
        return reservation;
    }

    // READ - hämta alla reservationer för en användare
    public static List<Reservation> getUserReservations(Session session, User user) {
        String hql = "FROM Reservation r WHERE r.user = :user ORDER BY r.startDate DESC";
        Query<Reservation> query = session.createQuery(hql, Reservation.class);
        query.setParameter("user", user);
        return query.list();
    }

    // READ - hämta alla aktiva reservationer för en bok
    public static List<Reservation> getActiveReservationsForBook(Session session, Book book) {
        String hql = "FROM Reservation r WHERE r.book = :book AND r.active = true";
        Query<Reservation> query = session.createQuery(hql, Reservation.class);
        query.setParameter("book", book);
        return query.list();
    }

    // UPDATE - uppdatera reservation (t.ex. förlänga)
    public static void extendReservation(Session session, Reservation reservation, int extraDays) {
        reservation.setEndDate(reservation.getEndDate().plusDays(extraDays));
        session.update(reservation);
    }

    // DELETE - ta bort reservation
    public static void cancelReservation(Session session, Reservation reservation) {
        reservation.setActive(false);
        session.update(reservation);
    }
}