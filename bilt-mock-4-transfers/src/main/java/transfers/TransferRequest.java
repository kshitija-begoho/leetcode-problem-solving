package transfers;

/** One row of the transfer file: move {@code points} from a member's balance to a travel partner. */
record TransferRequest(String id, String memberId, String partnerCode, int points) {
}
