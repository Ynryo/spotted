package fr.ynryo.spotted;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import fr.ynryo.spotted.utils.Time;

public class TimeTest {

    @Test
    public void calculateTimeWithoutDelaySubtractsDelayMinutes() {
        Time expected = Time.parse("14:15");
        assertNotNull(expected);

        Time aimed = Time.calculateTimeWithoutDelay(expected, 5L);
        assertNotNull(aimed);
        assertEquals("14:10", aimed.formatHHmm());
    }

    @Test
    public void calculateTimeWithoutAdvanceAddsAbsoluteAdvanceMinutes() {
        Time expected = Time.parse("14:08");
        assertNotNull(expected);

        // delay is negative when early (-2 min -> expected 14:08, aimed 14:10)
        Time aimed = Time.calculateTimeWithoutAdvance(expected, -2L);
        assertNotNull(aimed);
        assertEquals("14:10", aimed.formatHHmm());
    }

    @Test
    public void calculateTimeWithoutAdvanceHandlesMidnightWrap() {
        Time expected = Time.parse("23:58");
        assertNotNull(expected);

        Time aimed = Time.calculateTimeWithoutAdvance(expected, -5L);
        assertNotNull(aimed);
        assertEquals("00:03", aimed.formatHHmm());
    }

    @Test
    public void calculateTimeWithoutAdvanceRejectsPositiveDelay() {
        Time expected = Time.parse("14:15");
        assertNotNull(expected);

        assertNull(Time.calculateTimeWithoutAdvance(expected, 5L));
    }
}
