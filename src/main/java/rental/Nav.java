package rental;

interface Nav {
    void signIn();
    void signUp();
    void signedIn(String username);
    void cars();
    void car(Car car);
    void bookings();
    void signOut();
    String username();
}
