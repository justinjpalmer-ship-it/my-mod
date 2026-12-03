package dev.bjreader;

import java.util.List;

public record HandState(List<String> ranks, int unknown, int total, boolean soft) {
    public static final HandState EMPTY = new HandState(List.of(), 0, 0, false);

    public static HandState of(List<String> ranks, int unknown) {
        int total = 0;
        int acesAs11 = 0;
        for (String r : ranks) {
            if (r.equals("A")) acesAs11++;
            total += Ranks.value(r);
        }
        // Turn aces from 11 into 1 while we're bust
        while (total > 21 && acesAs11 > 0) {
            total -= 10;
            acesAs11--;
        }
        return new HandState(List.copyOf(ranks), unknown, total, acesAs11 > 0);
    }

    public boolean isEmpty() {
        return ranks.isEmpty() && unknown == 0;
    }
}
