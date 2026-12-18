package custom;

/**
 * Factory for the license gate. Default is the original HWID check.
 * A dev implementation (custom.DevLicenseChecker) is only loaded
 * reflectively when -Dlineage.license=dev is set and that class is
 * present on the classpath; it is intentionally not part of this
 * repo (CI supplies it via the private patch jar). If it is absent,
 * startup falls back to the HWID check.
 */
public final class LicenseCheckers {
    private LicenseCheckers() {
    }

    public static LicenseChecker create() {
        if ("dev".equalsIgnoreCase(System.getProperty("lineage.license", ""))) {
            try {
                return (LicenseChecker) Class.forName("custom.DevLicenseChecker")
                        .getDeclaredConstructor().newInstance();
            } catch (ReflectiveOperationException | LinkageError e) {
                System.out.println("Dev license checker not available, "
                        + "falling back to HWID check: " + e);
            }
        }
        return new HwidLicenseChecker();
    }
}
