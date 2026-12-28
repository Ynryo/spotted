package fr.ynryo.spotted;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.google.gson.Gson;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import fr.ynryo.spotted.apiResponsesPOJO.markers.SpottedMarkerUnit;
import fr.ynryo.spotted.genericMarkerDatas.MarkerStandardized;
import fr.ynryo.spotted.genericMarkerDatas.MarkerStop;
import fr.ynryo.spotted.utils.Time;
import fr.ynryo.spotted.utils.UmSplitDetector;

public class UmSplitDetectorTest {
    private static final Gson GSON = new Gson();

    private static SpottedMarkerUnit unit(String id, String line) {
        return GSON.fromJson(
                "{\"id\":\"" + id + "\",\"lineNumber\":\"" + line + "\",\"color\":\"#FFFFFF\",\"fillColor\":\"#7A1C55\"}",
                SpottedMarkerUnit.class
        );
    }

    private static MarkerStop stop(String ref, String name, String depHHmm) {
        MarkerStop s = new MarkerStop();
        s.setStopRef(ref);
        s.setStopName(name);
        if (depHHmm != null) {
            s.setDepartureTime(Time.parse(depHHmm));
        }
        return s;
    }

    private static MarkerStandardized marker(String id, String destination, List<SpottedMarkerUnit> units, List<MarkerStop> stops) {
        MarkerStandardized m = new MarkerStandardized();
        m.setId(id);
        m.setDestination(destination);
        m.setUnits(units);
        m.setStops(stops);
        return m;
    }

    @Test
    public void detectsBitrancheSplitWithOutgoingDepartureTime() {
        List<SpottedMarkerUnit> units = Arrays.asList(unit("A", "TGV"), unit("B", "TGV"));
        MarkerStandardized rameA = marker("A", "Lyon Part-Dieu", units, Arrays.asList(
                stop("FRPLY", "Paris Gare de Lyon", "22:00"),
                stop("FRMAC", "Mâcon Loché TGV", "23:40"),
                stop("FRLPD", "Lyon Part-Dieu", null)
        ));
        MarkerStandardized rameB = marker("B", "Marseille Saint-Charles", units, Arrays.asList(
                stop("FRPLY", "Paris Gare de Lyon", "22:00"),
                stop("FRMAC", "Mâcon Loché TGV", "23:45"),
                stop("FRMSC", "Marseille Saint-Charles", null)
        ));

        Map<String, MarkerStandardized> cache = new HashMap<>();
        cache.put("A", rameA);
        cache.put("B", rameB);

        List<UmSplitDetector.UmSplit> splits = UmSplitDetector.detectSplits(rameA, cache);
        assertEquals(1, splits.size());
        UmSplitDetector.UmSplit split = splits.get(0);
        assertEquals(1, split.stopIndex);
        assertEquals(2, split.unitIndex);
        assertEquals("B", split.targetUnit.getId());
        assertEquals("Marseille Saint-Charles", split.destination);
        assertFalse(split.terminatesHere);
        assertNotNull(split.outgoingDepartureTime);
        assertEquals("23:45", split.outgoingDepartureTime.formatHHmm());
    }

    @Test
    public void detectsTerminusSplitWhenOtherUnitEndsAtIntermediateStop() {
        List<SpottedMarkerUnit> units = Arrays.asList(unit("R1", "TER"), unit("R2", "TER"));
        MarkerStandardized rame1 = marker("R1", "Strasbourg", units, Arrays.asList(
                stop("FRPAR", "Paris Est", "08:00"),
                stop("FRSTR", "Strasbourg", null)
        ));
        MarkerStandardized rame2 = marker("R2", "Bâle SBB", units, Arrays.asList(
                stop("FRPAR", "Paris Est", "08:00"),
                stop("FRSTR", "Strasbourg", "10:05"),
                stop("CHBSL", "Bâle SBB", null)
        ));

        Map<String, MarkerStandardized> cache = new HashMap<>();
        cache.put("R1", rame1);
        cache.put("R2", rame2);

        List<UmSplitDetector.UmSplit> splits = UmSplitDetector.detectSplits(rame2, cache);
        assertEquals(1, splits.size());
        UmSplitDetector.UmSplit split = splits.get(0);
        assertEquals(1, split.stopIndex);
        assertEquals(1, split.unitIndex);
        assertEquals("R1", split.targetUnit.getId());
        assertTrue(split.terminatesHere);
        assertFalse(split.continuesAfterTerminus);
        assertNull(split.outgoingDepartureTime);
    }

    @Test
    public void detectsContinuationWhenOtherUnitContinuesAfterCurrentTerminus() {
        List<SpottedMarkerUnit> units = Arrays.asList(unit("R1", "83503"), unit("R2", "83501"));
        MarkerStandardized rame1 = marker("R1", "Strasbourg", units, Arrays.asList(
                stop("FRPAR", "Paris Est", "08:00"),
                stop("FRSTR", "Strasbourg", null)
        ));
        MarkerStandardized rame2 = marker("R2", "Bâle SBB", units, Arrays.asList(
                stop("FRPAR", "Paris Est", "08:00"),
                stop("FRSTR", "Strasbourg", "10:05"),
                stop("CHBSL", "Bâle SBB", null)
        ));

        Map<String, MarkerStandardized> cache = new HashMap<>();
        cache.put("R1", rame1);
        cache.put("R2", rame2);

        List<UmSplitDetector.UmSplit> splits = UmSplitDetector.detectSplits(rame1, cache);
        assertEquals(1, splits.size());
        UmSplitDetector.UmSplit split = splits.get(0);
        assertEquals(1, split.stopIndex);
        assertEquals(2, split.unitIndex);
        assertEquals("R2", split.targetUnit.getId());
        assertEquals("Bâle SBB", split.destination);
        assertFalse(split.terminatesHere);
        assertTrue(split.continuesAfterTerminus);
    }

    @Test
    public void detectsContinuationWhenOnlyOneRemainingStopOnCurrentUnit() {
        List<SpottedMarkerUnit> units = Arrays.asList(unit("12357", "12357"), unit("6277", "6277"));
        MarkerStandardized rameCourte = marker("12357", "Montpellier Sud de France", units, Collections.singletonList(
                stop("FRMSF", "Montpellier Sud de France", null)
        ));
        MarkerStandardized rameLongue = marker("6277", "Perpignan", units, Arrays.asList(
                stop("FRMSF", "Montpellier Sud de France", "20:25"),
                stop("FRSET", "Sète", "20:45"),
                stop("FRPGF", "Perpignan", null)
        ));

        Map<String, MarkerStandardized> cache = new HashMap<>();
        cache.put("12357", rameCourte);
        cache.put("6277", rameLongue);

        List<UmSplitDetector.UmSplit> splits = UmSplitDetector.detectSplits(rameCourte, cache);
        assertEquals(1, splits.size());
        UmSplitDetector.UmSplit split = splits.get(0);
        assertEquals(0, split.stopIndex);
        assertEquals("6277", split.targetUnit.getId());
        assertEquals("Perpignan", split.destination);
        assertFalse(split.terminatesHere);
        assertTrue(split.continuesAfterTerminus);
    }

    @Test
    public void returnsEmptyWhenSameTerminus() {
        List<SpottedMarkerUnit> units = Arrays.asList(unit("A", "TGV"), unit("B", "TGV"));
        List<MarkerStop> sameStops = Arrays.asList(
                stop("FRPLY", "Paris Gare de Lyon", "22:00"),
                stop("FRLPD", "Lyon Part-Dieu", null)
        );
        MarkerStandardized rameA = marker("A", "Lyon Part-Dieu", units, sameStops);
        MarkerStandardized rameB = marker("B", "Lyon Part-Dieu", units, sameStops);

        Map<String, MarkerStandardized> cache = new HashMap<>();
        cache.put("A", rameA);
        cache.put("B", rameB);

        assertTrue(UmSplitDetector.detectSplits(rameA, cache).isEmpty());
    }

    @Test
    public void detectsTwoSplitsAtSameStopInUm3() {
        List<SpottedMarkerUnit> units = Arrays.asList(unit("U1", "TER"), unit("U2", "TER"), unit("U3", "IC"));
        MarkerStandardized u1 = marker("U1", "Orléans", units, Arrays.asList(
                stop("FRPAZ", "Paris Austerlitz", "21:45"),
                stop("FRLAU", "Les Aubrais", "22:50"),
                stop("FRORL", "Orléans", null)
        ));
        MarkerStandardized u2 = marker("U2", "Tours", units, Arrays.asList(
                stop("FRPAZ", "Paris Austerlitz", "21:45"),
                stop("FRLAU", "Les Aubrais", "22:54"),
                stop("FRTOU", "Tours", null)
        ));
        MarkerStandardized u3 = marker("U3", "Bourges", units, Arrays.asList(
                stop("FRPAZ", "Paris Austerlitz", "21:45"),
                stop("FRLAU", "Les Aubrais", "22:58"),
                stop("FRBOU", "Bourges", null)
        ));

        Map<String, MarkerStandardized> cache = new HashMap<>();
        cache.put("U1", u1);
        cache.put("U2", u2);
        cache.put("U3", u3);

        List<UmSplitDetector.UmSplit> splits = UmSplitDetector.detectSplits(u1, cache);
        assertEquals(2, splits.size());
        assertEquals(1, splits.get(0).stopIndex);
        assertEquals("Tours", splits.get(0).destination);
        assertEquals("22:54", splits.get(0).outgoingDepartureTime.formatHHmm());
        assertEquals(1, splits.get(1).stopIndex);
        assertEquals("Bourges", splits.get(1).destination);
        assertEquals("22:58", splits.get(1).outgoingDepartureTime.formatHHmm());
    }

    @Test
    public void returnsEmptyForSingleUnit() {
        MarkerStandardized single = marker("S1", "Chartres", Collections.singletonList(unit("S1", "TER")), Arrays.asList(
                stop("FRPMP", "Paris Montparnasse", "21:50"),
                stop("FRCHA", "Chartres", null)
        ));
        assertTrue(UmSplitDetector.detectSplits(single, Collections.singletonMap("S1", single)).isEmpty());
    }
}
