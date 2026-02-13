package se.example.fulkopingslibrary.service;

import org.hibernate.Session;
import org.hibernate.query.Query;
import se.example.fulkopingslibrary.model.User;

public class UserService {

    // CREATE
    public static void registerUser(Session session, String username, String password, String fullName, String email) {
        String hashed = SecurityService.hashPassword(password);
        User newUser = new User(username, hashed, fullName, email, "user");

        session.save(newUser);
        System.out.println("Användare registrerad: " + username);
    }

    // READ (username)
    public static User findByUsername(Session session, String username) {
        Query<User> query = session.createQuery("FROM User u WHERE u.username = :uname", User.class);
        query.setParameter("uname", username);
        return query.uniqueResult();
    }

    // READ (ID)
    public static User findById(Session session, int id) {
        Query<User> query = session.createQuery("FROM User u WHERE u.id = :uid", User.class);
        query.setParameter("uid", id);
        return query.uniqueResult();
    }

    // UPDATE
    public static void updateUser(Session session, User user, String newName, String newEmail, String newPassword) {
        user.setFullName(newName);
        user.setEmail(newEmail);
        if (newPassword != null && !newPassword.isEmpty()) {
            user.setPasswordHash(SecurityService.hashPassword(newPassword));
        }
        session.update(user);
    }

    // LOGIN
    public static boolean login(Session session, String username, String password) {
        User user = findByUsername(session, username);
        if (user != null && SecurityService.verifyPassword(password, user.getPasswordHash())) {
            AuthContext.login(user);
            System.out.println("Inloggning lyckades! Välkommen " + user.getFullName());
            return true;
        } else {
            System.out.println("Fel: Felaktigt användarnamn eller lösenord.");
            return false;
        }
    }

    // ===== LOGOUT =====
    public static void logout() {
        AuthContext.logout();
    }
}