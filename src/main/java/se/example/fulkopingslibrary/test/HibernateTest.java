package se.example.fulkopingslibrary.test;

import org.hibernate.Session;
import se.example.fulkopingslibrary.model.Book;
import se.example.fulkopingslibrary.model.MediaType;
import se.example.fulkopingslibrary.model.Reservation;
import se.example.fulkopingslibrary.model.User;
import se.example.fulkopingslibrary.service.ReservationService;
import se.example.fulkopingslibrary.util.HibernateUtil;

import java.util.List;

public class HibernateTest {
    public static void main(String[] args) {
        System.out.println("===== ReservationService Isolation Test =====");

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            session.beginTransaction();

            // Skapa testanvändare
            User testUser = new User("resuser", "pass", "Reservation Tester", "res@example.com", "user");
            session.save(testUser);

            // Skapa mediakategori
            MediaType mediaType = new MediaType();
            mediaType.setName("Bok");
            mediaType.setLoanDays(14);
            session.save(mediaType);

            // Skapa bok
            String title = "Testbok Reservation";
            String author = "Författare Res";
            String isbn = "1234567890123";

            Book book = new Book(title, true, author, isbn, mediaType);
            book.setAvailable(false); // måsta vara utlånad för att kunna reserveras
            book.setMediaType(mediaType);
            session.save(book);

            // ===== CREATE Reservation =====
            Reservation reservation = ReservationService.createReservation(session, testUser, book, 7);
            if (reservation != null) {
                System.out.println("createReservation: Reservation skapad för " + testUser.getUsername());
            }

            // Försök skapa samma reservation igen (ska blockeras)
            Reservation duplicate = ReservationService.createReservation(session, testUser, book, 7);
            if (duplicate != null && duplicate.getId() == (reservation.getId())) {
                System.out.println("createReservation: Dubbelbokning blockad korrekt");
            }

            // ===== READ User Reservations =====
            List<Reservation> userReservations = ReservationService.getUserReservations(session, testUser);
            System.out.println("getUserReservations: " + userReservations.size() + " reservation(er) hittade för " + testUser.getUsername());

            // ===== READ Active Reservations for Media =====
            List<Reservation> activeRes = ReservationService.getActiveReservations(session, book);
            System.out.println("getActiveReservations: " + activeRes.size() + " aktiva reservationer för boken " + book.getTitle());

            // ===== UPDATE - Extend Reservation =====
            ReservationService.extendReservation(session, reservation, 3);
            System.out.println("extendReservation: Reservation förlängd till " + reservation.getEndDate());

            // ===== DELETE / Expire Reservation =====
            ReservationService.expireReservation(session, reservation);
            System.out.println("expireReservation: Reservation avslutad, aktiv = " + reservation.isActive());

            // Kontrollera att inga aktiva reservationer finns kvar
            List<Reservation> activeAfterExpire = ReservationService.getActiveReservations(session, book);
            System.out.println("getActiveReservations efter expire: " + activeAfterExpire.size() + " aktiva reservationer");

            // ===== DELETE Reservation helt =====
            ReservationService.deleteReservation(session, reservation);
            System.out.println("deleteReservation: Reservation borttagen helt från databasen");

            session.getTransaction().commit();
        }

        System.out.println("===== ReservationService Isolation Test Klar =====");
    }
}