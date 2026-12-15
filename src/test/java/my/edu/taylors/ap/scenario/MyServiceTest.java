package my.edu.taylors.ap.scenario;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MyServiceTest {

    static final ZoneId KL = ZoneId.of("Asia/Kuala_Lumpur");

    static Clock at(String isoLocal) {
        return Clock.fixed(LocalDateTime.parse(isoLocal).atZone(KL).toInstant(), KL);
    }

    @Test
    void fixedClockExample() {
        assertEquals(15, LocalDateTime.now(at("2026-11-02T15:00")).getHour());
    }
}
