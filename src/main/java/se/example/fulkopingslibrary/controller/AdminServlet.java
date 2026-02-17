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
import se.example.fulkopingslibrary.service.MediaService;
import se.example.fulkopingslibrary.service.UserService;
import se.example.fulkopingslibrary.util.HibernateUtil;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@WebServlet("/admin")
public class AdminServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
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
                case "listUsers":
                    List<User> users = UserService.findAll(hibSession);
                    request.setAttribute("users", users);
                    break;

                case "editBook":
                    String idParam = request.getParameter("id");
                    if (idParam != null) {
                        int bookId = Integer.parseInt(idParam);
                        Book book = hibSession.get(Book.class, bookId);
                        request.setAttribute("book", book);
                    }

                    // Hämta unika MediaType för dropdown i admin.jsp
                    List<MediaType> mediaTypes = MediaService.findAll(hibSession).stream()
                            .filter(m -> m instanceof Book)
                            .map(Media::getMediaType)
                            .distinct()
                            .collect(Collectors.toList());
                    request.setAttribute("mediaTypes", mediaTypes);
                    break;

                default:
                    List<Media> allMedia = MediaService.findAll(hibSession);
                    request.setAttribute("mediaList", allMedia);
            }

            hibSession.getTransaction().commit();
            request.getRequestDispatcher("/WEB-INF/admin.jsp").forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Fel: " + e.getMessage());
            request.getRequestDispatcher("/WEB-INF/admin.jsp").forward(request, response);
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
                    String idStr = request.getParameter("id");
                    String title = request.getParameter("title");
                    String author = request.getParameter("author");
                    String isbn = request.getParameter("isbn");
                    String mediaTypeIdStr = request.getParameter("mediaTypeId");

                    MediaType mediaType = hibSession.get(MediaType.class, Integer.parseInt(mediaTypeIdStr));

                    if (idStr == null || idStr.isEmpty()) {
                        // Skapa ny bok
                        Book newBook = new Book(title, true, author, isbn, mediaType);
                        MediaService.saveOrUpdate(hibSession, newBook);
                    } else {
                        // Uppdatera befintlig bok
                        int bookId = Integer.parseInt(idStr);
                        Book existingBook = hibSession.get(Book.class, bookId);
                        existingBook.setTitle(title);
                        existingBook.setAuthor(author);
                        existingBook.setIsbn(isbn);
                        existingBook.setMediaType(mediaType);
                        MediaService.saveOrUpdate(hibSession, existingBook);
                    }

                    hibSession.getTransaction().commit();
                    response.sendRedirect(request.getContextPath() + "/admin");
                    return;

                case "deleteBook":
                    int delId = Integer.parseInt(request.getParameter("id"));
                    Book delBook = hibSession.get(Book.class, delId);
                    if (delBook != null) {
                        MediaService.delete(hibSession, delBook);
                    }
                    hibSession.getTransaction().commit();
                    response.sendRedirect(request.getContextPath() + "/admin");
                    return;

                default:
                    response.sendRedirect(request.getContextPath() + "/admin");
            }

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Fel: " + e.getMessage());
            request.getRequestDispatcher("/WEB-INF/admin.jsp").forward(request, response);
        }
    }
}