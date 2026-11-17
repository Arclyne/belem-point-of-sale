package mx.uv.fei.belempointofsale.testing;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;


public final class MutableClock extends Clock {

    private static final ZoneId ZONE = ZoneOffset.UTC;

    private LocalDateTime now;

    public MutableClock(LocalDateTime start) {
        this.now = start;
    }

    public void advanceMinutes(long minutes) {
        now = now.plusMinutes(minutes);
    }

    public void moveTo(LocalDateTime moment) {
        now = moment;
    }

    @Override
    public ZoneId getZone() {
        return ZONE;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return this;
    }

    @Override
    public Instant instant() {
        return now.toInstant(ZoneOffset.UTC);
    }
}
