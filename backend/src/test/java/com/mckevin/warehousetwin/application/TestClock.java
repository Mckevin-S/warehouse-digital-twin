package com.mckevin.warehousetwin.application;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

/** Horloge de test qui avance d'une minute à chaque lecture. */
final class TestClock extends Clock {

    private Instant now = Instant.parse("2026-11-27T08:00:00Z");

    @Override public ZoneId getZone() { return ZoneOffset.UTC; }
    @Override public Clock withZone(ZoneId zone) { return this; }
    @Override public Instant instant() {
        Instant current = now;
        now = now.plus(Duration.ofMinutes(1));
        return current;
    }
}
