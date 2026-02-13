package se.example.fulkopingslibrary.test;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import se.example.fulkopingslibrary.model.Book;
import se.example.fulkopingslibrary.model.Loan;
import se.example.fulkopingslibrary.model.User;
import se.example.fulkopingslibrary.model.MediaType;
import se.example.fulkopingslibrary.model.Reservation;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class HibernateTest {
    public static void main(String[] args) {
        try (SessionFactory sessionFactory = new Configuration().configure().buildSessionFactory();
             Session session = sessionFactory.openSession()) {

            System.out.println("Hibernate startade korrekt!");
            session.beginTransaction();

            // --- Skapa testanvändare om den inte finns ---
            User u = session.get(User.class, 1);
            if (u == null) {
                u = new User();
                u.setUsername("testuser");
                u.setFullName("Test User");
                u.setEmail("test@example.com");
                u.setPasswordHash("password");
                u.setRole("USER");
                session.persist(u);
                System.out.println("Skapade testanvändare.");
            }

            // --- Skapa MediaType och testbok om den inte finns ---
            Book b = session.get(Book.class, 1);
            if (b == null) {
                MediaType mt = new MediaType();
                mt.setName("Bok");
                mt.setLoanDays(14);
                session.persist(mt);

                b = new Book();
                b.setTitle("Testbok");
                b.setAuthor("Testförfattare");
                b.setIsbn("1234567890");
                b.setAvailable(true);
                b.setMediaType(mt);
                session.persist(b);
                System.out.println("Skapade testbok med MediaType.");
            }

            // --- Skapa reservation ---
            Reservation r = new Reservation();
            r.setUser(u);
            r.setBook(b);
            r.setActive(true);
            r.setReservationDate(LocalDateTime.now());
            r.setStartDate(LocalDateTime.now().plusDays(1));
            r.setEndDate(LocalDate.now().plusDays(7));
            r.setExpiryDate(LocalDate.now().plusDays(14));
            session.persist(r);
            System.out.println("Reservation skapad!");

            // --- Skapa lån ---
            Loan loan = new Loan();
            loan.setUser(u);
            loan.setBook(b);
            loan.setLoanDate(LocalDate.now());
            loan.setDueDate(LocalDate.now().plusDays(b.getMediaType().getLoanDays()));
            loan.setReturnDate(null); // inte återlämnad än
            session.persist(loan);
            System.out.println("Lån skapad!");

            session.getTransaction().commit();

            // --- Skriv ut böcker ---
            List<Book> books = session.createQuery("from Book", Book.class).list();
            System.out.println("\nBöcker och deras MediaType:");
            for (Book book : books) {
                MediaType mt = book.getMediaType();
                System.out.println("Book: " + book.getTitle() +
                        " | Available: " + book.isAvailable() +
                        " | MediaType: " + (mt != null ? mt.getName() : "Ingen MediaType"));
            }

            // --- Skriv ut lån ---
            List<Loan> loans = session.createQuery("from Loan", Loan.class).list();
            System.out.println("\nLån och deras relationer:");
            for (Loan l : loans) {
                Book loanBook = l.getBook();
                User loanUser = l.getUser();
                System.out.println("Loan ID: " + l.getId() +
                        " | Book: " + (loanBook != null ? loanBook.getTitle() : "Ingen bok") +
                        " | User: " + (loanUser != null ? loanUser.getUsername() : "Ingen användare") +
                        " | LoanDate: " + l.getLoanDate() +
                        " | DueDate: " + l.getDueDate());
            }

            // --- Skriv ut reservationer ---
            List<Reservation> reservations = session.createQuery("from Reservation", Reservation.class).list();
            System.out.println("\nReservationer och deras relationer:");
            for (Reservation reservation : reservations) {
                Book resBook = reservation.getBook();
                User resUser = reservation.getUser();
                System.out.println("Reservation ID: " + reservation.getId() +
                        " | Book: " + (resBook != null ? resBook.getTitle() : "Ingen bok") +
                        " | User: " + (resUser != null ? resUser.getUsername() : "Ingen användare") +
                        " | StartDate: " + reservation.getStartDate() +
                        " | EndDate: " + reservation.getEndDate());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}