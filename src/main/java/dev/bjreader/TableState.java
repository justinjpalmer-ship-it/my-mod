package dev.bjreader;

/** Both hands on the table: VIEWER = left side, HOST = right side. */
public record TableState(HandState viewer, HandState host) {
    public static final TableState EMPTY = new TableState(HandState.EMPTY, HandState.EMPTY);

    public boolean isEmpty() {
        return viewer.isEmpty() && host.isEmpty();
    }
}
