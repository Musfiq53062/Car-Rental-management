package rental;

import java.io.IOException;
import java.util.Locale;
import java.util.Objects;

final class AuthService {
    private final RentalStore store;
    AuthService(RentalStore store) { this.store = Objects.requireNonNull(store); }

    static String normalize(String name) {
        if (name == null) throw new IllegalArgumentException("Enter a username.");
        String value = name.strip().toLowerCase(Locale.ROOT);
        if (!value.matches("[a-z0-9_.-]{3,24}"))
            throw new IllegalArgumentException("Use 3–24 letters, digits, dots, underscores or hyphens.");
        return value;
    }

    void register(String input, char[] password) throws IOException {
        String username = normalize(input);
        if (password == null || password.length < 8 || password.length > 128)
            throw new IllegalArgumentException("Use a password of 8–128 characters.");
        if (store.exists(username)) throw new IllegalArgumentException("Username already exists.");
        store.addUser(username, PasswordHasher.hash(password));
    }

    String authenticate(String input, char[] password) {
        final String name;
        try { name = normalize(input); }
        catch (IllegalArgumentException e) { return null; }
        if (password == null || password.length < 8 || password.length > 128) return null;
        return PasswordHasher.verify(password, store.credential(name)) ? name : null;
    }
}
