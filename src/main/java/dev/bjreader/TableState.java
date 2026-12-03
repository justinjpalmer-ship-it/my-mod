package dev.bjreader;

/**
 * Hands on the table. VIEWER = left side, HOST = right side.
 * When the viewer plays two hands, viewer = hand 1 (left column), viewer2 = hand 2 (right column).
 */
public record TableState(HandState viewer, HandState viewer2, HandState host, boolean split) {
    public static final TableState EMPTY = new TableState(HandState.EMPTY, HandState.EMPTY, HandState.EMPTY, false);

    public boolean isEmpty() {
        return viewer.isEmpty() && viewer2.isEmpty() && host.isEmpty();
    }
}
