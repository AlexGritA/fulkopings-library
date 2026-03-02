package se.example.fulkopingslibrary.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.hibernate.Session;
import se.example.fulkopingslibrary.model.Book;
import se.example.fulkopingslibrary.model.Media;
import se.example.fulkopingslibrary.model.MediaType;
import se.example.fulkopingslibrary.model.User;
import se.example.fulkopingslibrary.service.LoanService;
import se.example.fulkopingslibrary.service.MediaService;
import se.example.fulkopingslibrary.service.UserService;
import se.example.fulkopingslibrary.util.HibernateUtil;
import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@WebServlet("/admin")
public class AdminServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();

        User currentUser = (User) session.getAttribute("user");
        System.out.println("DEBUG - currentUser: " + currentUser);
        if (currentUser != null) {
            System.out.println("DEBUG - role: " + currentUser.getRole());
        }
            if (currentUser == null || !"ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            response.sendRedirect(request.getContextPath() + "/user?action=login");
            return;
        }

        String action = request.getParameter("action");

        try (Session hibSession = HibernateUtil.getSessionFactory().openSession()) {
            hibSession.beginTransaction();

            switch (action != null ? action : "") {
                case "editBook":
                    String idParam = request.getParameter("id");
                    if (idParam != null) {
                        int bookId = Integer.parseInt(idParam);
                        Book book = hibSession.get(Book.class, bookId);
                        request.setAttribute("book", book);
                    }

                    // Hämta unika MediaType för dropdown i admin.jsp
                    List<MediaType> mediaTypes = hibSession.createQuery("FROM MediaType", MediaType.class).list();
                    request.setAttribute("mediaTypes", mediaTypes);
                    break;

                case "userLoans":
                    // Hämta användar-id från request
                    String userIdParam = request.getParameter("userId");
                    if (userIdParam != null) {
                        int userId = Integer.parseInt(userIdParam);
                        User selectedUser = hibSession.get(User.class, userId);

                        if (selectedUser != null) {
                            // Hämta lån via LoanService
                            request.setAttribute("selectedUser", selectedUser);
                            request.setAttribute("activeLoans", LoanService.getActiveLoans(hibSession, selectedUser));
                            request.setAttribute("loanHistory", LoanService.getLoanHistory(hibSession, selectedUser));
                        } else {
                            request.setAttribute("error", "Användaren finns inte.");
                        }
                    } else {
                        request.setAttribute("error", "Ingen användare vald.");
                    }
                    break;

                case "searchUsers":
                    String q = request.getParameter("q");
                    List<User> searchResults = (q != null && !q.isEmpty())
                            ? UserService.search(hibSession, q)
                            : UserService.findAll(hibSession);
                    request.setAttribute("users", searchResults);
                    request.setAttribute("searchQuery", q);
                    request.setAttribute("mediaList", hibSession.createQuery("FROM Book b ORDER BY b.title", Book.class).list());
                    break;

                case "editUser":
                    String uid = request.getParameter("id");
                    if (uid != null) {
                        request.setAttribute("editUser", hibSession.get(User.class, Integer.parseInt(uid)));
                    }
                    request.setAttribute("mediaList", hibSession.createQuery("FROM Book b ORDER BY b.title", Book.class).list());
                    request.setAttribute("users", UserService.findAll(hibSession));
                    break;

                default:
                    List<Book> allBooks = hibSession.createQuery("FROM Book b ORDER BY b.title", Book.class).list();
                    request.setAttribute("mediaList", allBooks);

                    List<User> users = UserService.findAll(hibSession);
                    request.setAttribute("users", users);
                    break;
            }

            hibSession.getTransaction().commit();
            request.getRequestDispatcher("/WEB-INF/admin.jsp").forward(request, response);

        } catch (Exception e) {
            // Logga internt
            System.err.println("AdminServlet-fel: " + e.getMessage());

            // Visa användarvänligt meddelande
            request.getSession().setAttribute("error", "Ett fel uppstod. Försök igen.");

            // Redirect så sidan inte fastnar
            response.sendRedirect(request.getContextPath() + "/admin");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        User currentUser = (User) session.getAttribute("user");

        if (currentUser == null || !"ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            response.sendRedirect(request.getContextPath() + "/user?action=login");
            return;
        }

        String action = request.getParameter("action");

        try (Session hibSession = HibernateUtil.getSessionFactory().openSession()) {
            hibSession.beginTransaction();

            switch (action != null ? action : "") {
                case "saveBook":
                    try {
                        String idStr = request.getParameter("id");
                        String title = request.getParameter("title");
                        String author = request.getParameter("author");
                        String isbn = request.getParameter("isbn");
                        String mediaTypeIdStr = request.getParameter("mediaTypeId");

                        MediaType mediaType = hibSession.get(MediaType.class, Integer.parseInt(mediaTypeIdStr));

                        if (idStr == null || idStr.isEmpty()) {
                            Book newBook = new Book(title, true, author, isbn, mediaType);
                            MediaService.saveOrUpdate(hibSession, newBook);
                            session.setAttribute("message", "Boken har lagts till!");
                        } else {
                            int bookId = Integer.parseInt(idStr);
                            Book existingBook = hibSession.get(Book.class, bookId);
                            existingBook.setTitle(title);
                            existingBook.setAuthor(author);
                            existingBook.setIsbn(isbn);
                            existingBook.setMediaType(mediaType);
                            MediaService.saveOrUpdate(hibSession, existingBook);
                            session.setAttribute("message", "Boken har uppdaterats!");
                        }
                    } catch (Exception e) {
                        session.setAttribute("error", "Fel vid sparande av bok: " + e.getMessage());
                    }
                    hibSession.getTransaction().commit();
                    response.sendRedirect(request.getContextPath() + "/admin");
                    return;

                case "deleteBook":
                    try {
                        int delId = Integer.parseInt(request.getParameter("id"));
                        Book delBook = hibSession.get(Book.class, delId);
                        if (delBook != null) {

                            // Delete reservations first
                            hibSession.createMutationQuery("DELETE FROM Reservation r WHERE r.book.id = :id")
                                    .setParameter("id", delId)
                                    .executeUpdate();

                            // Delete loans
                            hibSession.createMutationQuery("DELETE FROM Loan l WHERE l.media.id = :id")
                                    .setParameter("id", delId)
                                    .executeUpdate();
                            MediaService.delete(hibSession, delBook);
                            session.setAttribute("message", "Boken har tagits bort!");
                        }
                    } catch (Exception e) {
                        session.setAttribute("error", "Fel vid borttagning av bok: " + e.getMessage());
                    }
                    hibSession.getTransaction().commit();
                    response.sendRedirect(request.getContextPath() + "/admin");
                    return;

                case "saveUser":
                    try {
                        String uidStr = request.getParameter("id");
                        String fullName = request.getParameter("fullName");
                        String username = request.getParameter("username");
                        String email = request.getParameter("email");
                        String role = request.getParameter("role");
                        String password = request.getParameter("password");

                        if (uidStr == null || uidStr.isEmpty()) {
                            User created = UserService.createUser(hibSession, fullName, username, email, password, role);
                            if (created == null) {
                                session.setAttribute("error", "Användarnamn eller e-post finns redan.");
                            } else {
                                session.setAttribute("message", "Användaren har skapats!");
                            }
                        } else {
                            User existing = hibSession.get(User.class, Integer.parseInt(uidStr));
                            existing.setFullName(fullName);
                            existing.setUsername(username);
                            existing.setEmail(email);
                            existing.setRole(role);
                            if (password != null && !password.isEmpty()) {
                                existing.setPasswordHash(BCrypt.hashpw(password, BCrypt.gensalt()));
                            }
                            hibSession.update(existing);
                            session.setAttribute("message", "Användaren har uppdaterats!");
                        }
                    } catch (Exception e) {
                        session.setAttribute("error", "Fel vid sparande av användare: " + e.getMessage());
                    }
                    hibSession.getTransaction().commit();
                    response.sendRedirect(request.getContextPath() + "/admin");
                    return;

                case "deleteUser":
                    try {
                        int delUserId = Integer.parseInt(request.getParameter("id"));
                        User loggedInUser = (User) session.getAttribute("user");
                        if (delUserId == loggedInUser.getId()) {
                            session.setAttribute("error", "Du kan inte radera dig själv!");
                        } else {
                            UserService.delete(hibSession, delUserId);
                            session.setAttribute("message", "Användaren har tagits bort!");
                        }
                    } catch (Exception e) {
                        session.setAttribute("error", "Fel vid borttagning av användare: " + e.getMessage());
                    }
                    hibSession.getTransaction().commit();
                    response.sendRedirect(request.getContextPath() + "/admin");
                    return;
            }

        } catch (Exception e) {
            // Om något allvarligt går fel
            session.setAttribute("error", "Ett oväntat fel inträffade: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/admin");
        }
    }
}