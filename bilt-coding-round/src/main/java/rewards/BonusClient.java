package rewards;

@FunctionalInterface
public interface BonusClient {
    int pointsFor(String transactionId) throws Unavailable;

    final class Unavailable extends Exception {
        private final boolean retryable;

        public Unavailable(boolean retryable) {
            super(retryable ? "Temporary bonus-service error" : "Permanent bonus-service error");
            this.retryable = retryable;
        }

        public boolean isRetryable() {
            return retryable;
        }
    }
}
