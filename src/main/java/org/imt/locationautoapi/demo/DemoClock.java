package org.imt.locationautoapi.demo;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.atomic.AtomicInteger;

@Component
@Profile("demo")
public class DemoClock extends Clock {

    private final AtomicInteger daysAhead = new AtomicInteger();

    public int daysAhead() {
        return daysAhead.get();
    }

    public void setDaysAhead(int days) {
        daysAhead.set(days);
    }

    public void reset() {
        daysAhead.set(0);
    }

    @Override
    public Instant instant() {
        return Instant.now().atZone(getZone()).plus(daysAhead.get(), ChronoUnit.DAYS).toInstant();
    }

    @Override
    public ZoneId getZone() {
        return ZoneId.systemDefault();
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return Clock.fixed(instant(), zone);
    }
}
