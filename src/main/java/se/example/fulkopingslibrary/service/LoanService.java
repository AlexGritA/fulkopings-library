    package se.example.fulkopingslibrary.service;

    import org.hibernate.Session;
    import se.example.fulkopingslibrary.model.Loan;
    import se.example.fulkopingslibrary.model.Media;
    import se.example.fulkopingslibrary.model.User;

    import java.time.LocalDate;
    import java.util.List;

    public class LoanService {

        // CREATE - skapa ett nytt lån
        public static Loan createLoan(Session session, User user, Media media) {

            // Kontrollera om användaren redan har ett aktivt lån för samma media
            List<Loan> activeLoans = getActiveLoans(session, user);
            for (Loan l : activeLoans) {
                if (l.getMedia().equals(media)) {
                    System.out.println("Du har redan lånat detta media.");
                    return null;
                }
            }

            // Kontrollera om media är tillgängligt
            if (!media.isAvailable()) {
                System.out.println("Media är redan utlånat.");
                return null;
            }

            Loan loan = new Loan();
            loan.setMedia(media);
            loan.setUser(user);
            loan.setLoanDate(LocalDate.now());
            loan.setDueDate(LocalDate.now().plusDays(media.getMediaType().getLoanDays()));
            loan.setReturnDate(null);

            media.setAvailable(false); // markera media som utlånat
            session.update(media);
            session.save(loan);

            return loan;
        }

        // UPDATE - återlämna ett lån
        public static void expireLoan(Session session, Loan loan) {
            loan.setReturnDate(LocalDate.now());

            loan.getMedia().setAvailable(true); // markera media som tillgänglig
            session.update(loan.getMedia());
            session.update(loan);
        }

        // READ - hämta alla aktiva lån för en användare
        public static List<Loan> getActiveLoans(Session session, User user) {
            String hql = "FROM Loan l WHERE l.user = :user AND l.returnDate IS NULL";
            return session.createQuery(hql, Loan.class)
                    .setParameter("user", user)
                    .list();
        }

        // READ - hämta alla lån (historik) för en användare
        public static List<Loan> getLoanHistory(Session session, User user) {
            String hql = "FROM Loan l WHERE l.user = :user ORDER BY l.loanDate DESC";
            return session.createQuery(hql, Loan.class)
                    .setParameter("user", user)
                    .list();
        }

        // READ - hämta aktivt lån för ett specifikt media
        public static Loan getActiveLoanForMedia(Session session, Media media) {
            String hql = "FROM Loan l WHERE l.media = :media AND l.returnDate IS NULL";
            return session.createQuery(hql, Loan.class)
                    .setParameter("media", media)
                    .uniqueResult();
        }
    }