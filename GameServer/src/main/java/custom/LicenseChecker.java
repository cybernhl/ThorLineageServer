package custom;

/**
 * License gate boundary for Server.main (stage G). The default
 * implementation is the original HWID check; see LicenseCheckers.
 */
public interface LicenseChecker {
    /** @return true if this machine may start the server. */
    boolean check();

    /** Human-readable identifier shown when the check fails. */
    String identifier();
}
