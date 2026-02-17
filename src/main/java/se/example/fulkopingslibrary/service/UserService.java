package se.example.fulkopingslibrary.service;

import org.hibernate.Session;
import se.example.fulkopingslibrary.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.util.List;

public class UserService {

    // Autentisering: login
    public static User authenticate(Session session, String username, String password) {
        String hql = "FROM User u WHERE u.username = :username";
        List<User> users = session.createQuery(hql, User.class)
                .setParameter("username", username)
                .list();

        if (users.isEmpty()) return null;

        User user = users.get(0);
        if (BCrypt.checkpw(password, user.getPasswordHash())) {
            return user;
        }
        return null;
    }

    // Registrering
    public static User register(Session session, String fullName, String username, String email, String password) {
        // Kontrollera om användarnamn eller e-post redan finns
        String hql = "FROM User u WHERE u.username = :username OR u.email = :email";
        List<User> existing = session.createQuery(hql, User.class)
                .setParameter("username", username)
                .setParameter("email", email)
                .list();
        if (!existing.isEmpty()) return null;

        User user = new User();
        user.setFullName(fullName);
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(BCrypt.hashpw(password, BCrypt.gensalt()));
        user.setRole("USER"); // standardroll

        session.save(user);
        return user;
    }

    // Uppdatera profil
    public static void updateProfile(Session session, User user, String fullName, String email) {
        user.setFullName(fullName);
        user.setEmail(email);
        session.update(user);
    }

    // Hämta alla användare (för admin)
    public static List<User> findAll(Session session) {
        String hql = "FROM User u ORDER BY u.username";
        return session.createQuery(hql, User.class).list();
    }
}