package se.example.fulkopingslibrary.service;

import org.hibernate.Session;
import org.hibernate.query.Query;
import se.example.fulkopingslibrary.model.Book;
import se.example.fulkopingslibrary.model.Loan;
import se.example.fulkopingslibrary.model.Reservation;
import se.example.fulkopingslibrary.model.User;

import java.time.LocalDate;
import java.util.List;

public class LoanService {

    // CREATE - låna bok
    public static Loan borrowBook(Session session, User user, Book book) {
        // Kontrollera reservationer
        if (!canLoan(session, user, book)) {
            System.out.println("Boken är reserverad av annan användare.");
            return null;
        }

        // Kontrollera om användaren redan har ett aktivt lån
        String hql = "FROM Loan l WHERE l.user = :user AND l.returnDate IS NULL";
        if (!session.createQuery(hql, Loan.class).setParameter("user", user).list().isEmpty()) {
            System.out.println("Du har redan ett aktivt lån.");
            return null;
        }

        // Skapa lån
        Loan loan = new Loan();
        loan.setUser(user);
        loan.setBook(book);
        loan.setLoanDate(LocalDate.now());
        loan.setDueDate(LocalDate.now().plusDays(book.getMediaType().getLoanDays()));
        loan.setReturnDate(null);

        book.setAvailable(false); // boken utlånad
        expireUserReservation(session, user, book);

        session.save(loan);
        session.update(book);
        return loan;
    }

    // READ - hämta aktiva lån
    public static List<Loan> getActiveLoans(Session session, User user) {
        String hql = "FROM Loan l WHERE l.user = :user AND l.returnDate IS NULL";
        return session.createQuery(hql, Loan.class).setParameter("user", user).list();
    }

    // READ - hämta lånehistorik
    public static List<Loan> getLoanHistory(Session session, User user) {
        String hql = "FROM Loan l WHERE l.user = :user ORDER BY l.loanDate DESC";
        return session.createQuery(hql, Loan.class).setParameter("user", user).list();
    }

    // UPDATE - återlämna bok
    public static void returnBook(Session session, Loan loan) {
        if (loan.getReturnDate() != null) {
            System.out.println("Boken är redan återlämnad.");
            return;
        }
        loan.setReturnDate(LocalDate.now());
        loan.getBook().setAvailable(true);
        session.update(loan);
        session.update(loan.getBook());
    }

    // DELETE - ta bort lån (t.ex. admin tar bort testlån)
    public static void deleteLoan(Session session, Loan loan) {
        session.remove(loan);
    }

    // Hjälpmetoder
    private static boolean canLoan(Session session, User user, Book book) {
        String hql = "FROM Reservation r WHERE r.book = :book AND r.active = true AND r.user != :user";
        List<?> reservedByOthers = session.createQuery(hql)
                .setParameter("book", book)
                .setParameter("user", user)
                .list();
        return reservedByOthers.isEmpty();
    }

    private static void expireUserReservation(Session session, User user, Book book) {
        String hql = "FROM Reservation r WHERE r.book = :book AND r.user = :user AND r.active = true";
        List<Reservation> reservations = session.createQuery(hql, Reservation.class)
                .setParameter("book", book)
                .setParameter("user", user)
                .list();
        for (Reservation r : reservations) {
            r.setActive(false);
            session.update(r);
        }
    }
}