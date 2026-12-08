package tokokopi;

/** Dilempar ketika username atau password salah. */
public class LoginGagalException extends TokoException {

    private static final long serialVersionUID = 1L;

    public LoginGagalException() {
        super("Username atau password salah.");
    }
}
