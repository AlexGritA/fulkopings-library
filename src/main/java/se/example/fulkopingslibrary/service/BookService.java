package se.example.fulkopingslibrary.service;

import org.hibernate.Session;
import org.hibernate.query.Query;
import se.example.fulkopingslibrary.model.Book;

import java.util.List;

public class BookService {

    // CREATE
    public static void save(Session session, Book book) {
        session.save(book);
    }

    //READ (by id)
    public static Book findById(Session session, int id) {
        return session.get(Book.class, id);
    }

    // READ (all)
    public static List<Book> findAll(Session session) {
        return session.createQuery("FROM Book", Book.class).list();
    }

    // UPDATE
    public static void update(Session session, Book book) {
        session.update(book);
    }

    // DELETE
    public static void delete(Session session, int id) {
        Book book = session.get(Book.class, id);
        if (book != null) {
            session.delete(book);
        }
    }

    // Sök i alla fält: titel, författare, ISBN
    public static List<Book> searchAll(Session session, String keyword) {
        String hql = """
            FROM Book b
            WHERE lower(b.title) LIKE :kw
               OR lower(b.author) LIKE :kw
               OR lower(b.isbn) LIKE :kw
        """;
        Query<Book> query = session.createQuery(hql, Book.class);
        query.setParameter("kw", "%" + keyword.toLowerCase() + "%");
        return query.list();
    }

    // Sök bara på titel eller författare
    public static List<Book> searchByTitleOrAuthor(Session session, String keyword) {
        String hql = """
            FROM Book b
            WHERE lower(b.title) LIKE :kw
               OR lower(b.author) LIKE :kw
        """;
        Query<Book> query = session.createQuery(hql, Book.class);
        query.setParameter("kw", "%" + keyword.toLowerCase() + "%");
        return query.list();
    }

    // Sök och sortera snyggt efter titel (ORDER BY)
    public static List<Book> searchByTitleOrAuthorSorted(Session session, String keyword) {
        String hql = """
            FROM Book b
            WHERE lower(b.title) LIKE :kw
               OR lower(b.author) LIKE :kw
            ORDER BY b.title ASC
        """;
        Query<Book> query = session.createQuery(hql, Book.class);
        query.setParameter("kw", "%" + keyword.toLowerCase() + "%");
        return query.list();
    }
}