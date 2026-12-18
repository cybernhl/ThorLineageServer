package custom;

/** Original behavior: HWID allow-list check via ServerHWID. */
public class HwidLicenseChecker implements LicenseChecker {
    @Override
    public boolean check() {
        String hwid = ServerHWID.getHWID();
        return !hwid.isEmpty() && ServerHWID.checkHwid(hwid);
    }

    @Override
    public String identifier() {
        return ServerHWID.getHWID();
    }
}
