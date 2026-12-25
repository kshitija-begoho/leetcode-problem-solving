package transfers;

/** The travel partner's API. In production this is an HTTP call. */
@FunctionalInterface
public interface PartnerClient {

    /** Credits miles to the member's account at the partner. */
    void credit(String memberId, String partnerCode, int miles) throws Unavailable;

    /** The partner could not be reached, or refused the request. Nothing was credited. */
    final class Unavailable extends Exception {
        public Unavailable(String message) {
            super(message);
        }
    }
}
