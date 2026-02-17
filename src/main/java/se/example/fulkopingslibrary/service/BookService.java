package se.example.fulkopingslibrary.service;

import org.hibernate.Session;
import org.hibernate.query.Query;
import se.example.fulkopingslibrary.model.Book;
import se.example.fulkopingslibrary.model.Media;

import java.util.List;

public class BookService {
    public static List<Book> findAll(Session session) {
        return MediaService.findAll(session).stream()
                .filter(m -> m instanceof Book)
                .map(m -> (Book) m)
                .toList();
    }

    public static Book findById(Session session, int id) {
        Media media = MediaService.findById(session, id);
        return (media instanceof Book) ? (Book) media : null;
    }

    public static void save(Session session, Book book) {
        MediaService.saveOrUpdate(session, book);
    }

    public static void delete(Session session, Book book) {
        MediaService.delete(session, book);
    }

    public static List<Book> searchByTitle(Session session, String keyword) {
        return MediaService.searchByTitle(session, keyword).stream()
                .filter(m -> m instanceof Book)
                .map(m -> (Book) m)
                .toList();
    }
}