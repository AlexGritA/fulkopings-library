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

    // CREATE - skapa reservation för ett mediaobjekt
    public static Reservation createReservation(Session session, User user, Book media, int days) {
        // Kontrollera om användaren redan reserverat detta media
        String hql = "FROM Reservation r WHERE r.book = :media AND r.user = :user AND r.active = true";
        List<Reservation> existing = session.createQuery(hql, Reservation.class)
                .setParameter("media", media)
                .setParameter("user", user)
                .list();

        if (!existing.isEmpty()) {
            System.out.println("Du har redan en aktiv reservation för detta media.");
            return existing.get(0);
        }

        // Om media är tillgängligt behöver det inte reserveras
        if (media.isAvailable()) {
            System.out.println("Media är tillgängligt, behöver inte reserveras.");
            return null;
        }

        // Skapa reservation
        Reservation reservation = new Reservation();
        reservation.setBook(media);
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

    // READ - hämta alla aktiva reservationer för ett mediaobjekt
    public static List<Reservation> getActiveReservations(Session session, Book media) {
        String hql = "FROM Reservation r WHERE r.book = :media AND r.active = true";
        Query<Reservation> query = session.createQuery(hql, Reservation.class);
        query.setParameter("media", media);
        return query.list();
    }

    // UPDATE - förläng reservation
    public static void extendReservation(Session session, Reservation reservation, int extraDays) {
        reservation.setEndDate(reservation.getEndDate().plusDays(extraDays));
        session.update(reservation);
    }

    // DELETE - avsluta reservation
    public static void expireReservation(Session session, Reservation reservation) {
        reservation.setActive(false);
        session.update(reservation);
    }

    // Alternativ DELETE om man vill ta bort helt
    public static void deleteReservation(Session session, Reservation reservation) {
        session.remove(reservation);
    }
}