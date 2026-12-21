package fr.ynryo.spotted.utils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import fr.ynryo.spotted.apiResponsesPOJO.markers.SpottedMarkerUnit;
import fr.ynryo.spotted.genericMarkerDatas.MarkerStandardized;
import fr.ynryo.spotted.genericMarkerDatas.MarkerStop;

/**
 * Détecte côté client les points de séparation (split) entre la rame affichée
 * et les autres rames couplées d'une UM en comparant leurs listes d'arrêts.
 */
public final class UmSplitDetector {
    private UmSplitDetector() {
    }

    public static final class UmSplit {
        public final int stopIndex;
        public final int unitIndex;
        public final SpottedMarkerUnit targetUnit;
        @Nullable
        public final String destination;
        @Nullable
        public final Time outgoingDepartureTime;
        public final boolean terminatesHere;
        public final boolean continuesAfterTerminus;

        public UmSplit(
                int stopIndex,
                int unitIndex,
                @NonNull SpottedMarkerUnit targetUnit,
                @Nullable String destination,
                @Nullable Time outgoingDepartureTime,
                boolean terminatesHere
        ) {
            this(stopIndex, unitIndex, targetUnit, destination, outgoingDepartureTime, terminatesHere, false);
        }

        public UmSplit(
                int stopIndex,
                int unitIndex,
                @NonNull SpottedMarkerUnit targetUnit,
                @Nullable String destination,
                @Nullable Time outgoingDepartureTime,
                boolean terminatesHere,
                boolean continuesAfterTerminus
        ) {
            this.stopIndex = stopIndex;
            this.unitIndex = unitIndex;
            this.targetUnit = targetUnit;
            this.destination = destination;
            this.outgoingDepartureTime = outgoingDepartureTime;
            this.terminatesHere = terminatesHere;
            this.continuesAfterTerminus = continuesAfterTerminus;
        }
    }

    /**
     * Compare la liste d'arrêts de {@code current} avec celles des autres unités présentes dans
     * {@code loadedUnits}. Retourne un {@link UmSplit} par rame couplée qui se sépare à un arrêt
     * intermédiaire (soit vers une autre destination, soit parce qu'elle y fait son terminus).
     */
    @NonNull
    public static List<UmSplit> detectSplits(
            @Nullable MarkerStandardized current,
            @Nullable Map<String, MarkerStandardized> loadedUnits
    ) {
        List<UmSplit> result = new ArrayList<>();
        if (current == null || loadedUnits == null || loadedUnits.isEmpty()) {
            return result;
        }

        List<MarkerStop> currentStops = current.getStops();
        List<SpottedMarkerUnit> units = current.getUnits();
        if (currentStops == null || currentStops.size() < 2 || units == null || units.size() <= 1) {
            return result;
        }

        for (int i = 0; i < units.size(); i++) {
            SpottedMarkerUnit unit = units.get(i);
            if (unit == null || unit.getId() == null || unit.getId().equals(current.getId())) {
                continue;
            }

            MarkerStandardized other = loadedUnits.get(unit.getId());
            if (other == null || other.getStops() == null || other.getStops().isEmpty()) {
                continue;
            }

            List<MarkerStop> otherStops = other.getStops();
            Map<String, Integer> otherIndexByKey = new HashMap<>();
            for (int oIdx = 0; oIdx < otherStops.size(); oIdx++) {
                String key = stopKey(otherStops.get(oIdx));
                if (key != null) {
                    otherIndexByKey.put(key, oIdx);
                }
            }

            int lastCommonCurrentIndex = -1;
            int lastCommonOtherIndex = -1;
            for (int cIdx = 0; cIdx < currentStops.size(); cIdx++) {
                String key = stopKey(currentStops.get(cIdx));
                if (key != null && otherIndexByKey.containsKey(key)) {
                    lastCommonCurrentIndex = cIdx;
                    lastCommonOtherIndex = otherIndexByKey.get(key);
                }
            }

            // Pas d'arrêt commun
            if (lastCommonCurrentIndex < 0) {
                continue;
            }

            boolean currentEndsHere = lastCommonCurrentIndex >= currentStops.size() - 1;
            boolean otherEndsHere = lastCommonOtherIndex >= otherStops.size() - 1;

            // Les deux rames ont le même terminus : aucune séparation à afficher
            if (currentEndsHere && otherEndsHere) {
                continue;
            }

            boolean terminatesHere = !currentEndsHere && otherEndsHere;
            boolean continuesAfterTerminus = currentEndsHere;
            Time outgoingDeparture = terminatesHere ? null : otherStops.get(lastCommonOtherIndex).getDepartureTime();

            String destination = other.getDestination();
            if ((destination == null || destination.isEmpty()) && !otherStops.isEmpty()) {
                destination = otherStops.get(otherStops.size() - 1).getStopName();
            }

            result.add(new UmSplit(
                    lastCommonCurrentIndex,
                    i + 1,
                    unit,
                    destination,
                    outgoingDeparture,
                    terminatesHere,
                    continuesAfterTerminus
            ));
        }

        return result;
    }

    @Nullable
    private static String stopKey(@Nullable MarkerStop stop) {
        if (stop == null) return null;
        if (stop.getStopRef() != null && !stop.getStopRef().trim().isEmpty()) {
            return stop.getStopRef().trim().toLowerCase(Locale.ROOT);
        }
        if (stop.getStopName() != null && !stop.getStopName().trim().isEmpty()) {
            return stop.getStopName().trim().toLowerCase(Locale.ROOT);
        }
        return null;
    }
}
