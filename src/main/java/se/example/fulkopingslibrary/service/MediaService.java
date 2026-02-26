package se.example.fulkopingslibrary.service;

import org.hibernate.Session;
import se.example.fulkopingslibrary.model.Media;
import se.example.fulkopingslibrary.model.MediaType;

import java.util.List;

public class MediaService {

    // Hämta alla media (böcker, tidskrifter, annat media)
    public static List<Media> findAll(Session session) {
        String hql = "FROM Media m ORDER BY m.title";
        return session.createQuery(hql, Media.class).list();
    }

    // Hämta ett mediaobjekt med id
    public static Media findById(Session session, int id) {
        return session.get(Media.class, id);
    }

    // Hämta alla media av en viss typ
    public static List<Media> findByMediaType(Session session, MediaType mediaType) {
        String hql = "FROM Media m WHERE m.mediaType = :mediaType ORDER BY m.title";
        return session.createQuery(hql, Media.class)
                .setParameter("mediaType", mediaType)
                .list();
    }

    // Sök media via titel eller annan kolumn (generisk sökning)
    public static List<Media> searchByTitle(Session session, String keyword) {
        String hql = "FROM Media m WHERE lower(m.title) LIKE :kw ORDER BY m.title";
        return session.createQuery(hql, Media.class)
                .setParameter("kw", "%" + keyword.toLowerCase() + "%")
                .list();
    }

    // Skapa eller uppdatera media
    public static void saveOrUpdate(Session session, Media media) {
        if (media.getId() == 0) {
            session.persist(media);
        } else {
            session.merge(media);
        }
    }

    public static void delete(Session session, Media media) {
        session.remove(session.contains(media) ? media : session.merge(media));
    }
}