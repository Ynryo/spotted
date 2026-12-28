package fr.ynryo.spotted.managers.fetchers;

import com.google.android.gms.maps.model.LatLng;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import fr.ynryo.spotted.apiResponsesPOJO.journey.SpottedJourneyDetails;
import fr.ynryo.spotted.apiResponsesPOJO.markers.SpottedMarkerData;
import fr.ynryo.spotted.genericMarkerDatas.MarkerStandardized;
import fr.ynryo.spotted.genericMarkerDatas.VehicleType;

/**
 * Jeu de données de test (DEBUG uniquement) couvrant :
 * - UM2 bitranche (SNCF::MOCK_UM2_A / SNCF::MOCK_UM2_B)
 * - UM2 avec terminus intermédiaire (SNCF::MOCK_UM_TERM_LONG / SNCF::MOCK_UM_TERM_SHORT)
 * - UM3 multi-lignes (SNCF::MOCK_UM3_1 / _2 / _3)
 * - Cas limite UM avec units vide mais coupledUnits renseigné (SNCF::MOCK_UM_EDGE)
 * - Véhicule simple non-UM (BUS::MOCK_SINGLE)
 */
public final class SpottedMockData {
    public static final boolean MOCK_UM_ENABLED = false;
    public static final LatLng MOCK_CENTER = new LatLng(48.8443, 2.3744);

    private static final Gson GSON = new Gson();

    private static final String MOCK_MARKERS_JSON = "["
            + "{"
            + "  \"id\": \"SNCF::MOCK_UM2_A\","
            + "  \"lineNumber\": \"TGV\","
            + "  \"vehicleNumber\": \"4712\","
            + "  \"fillColor\": \"#7A1C55\","
            + "  \"color\": \"#FFFFFF\","
            + "  \"position\": {\"latitude\": 48.8443, \"longitude\": 2.3744, \"bearing\": 145.0, \"atStop\": true, \"distanceTraveled\": 0.0, \"type\": \"GPS\", \"recordedAt\": \"2026-12-08T22:00:00Z\"},"
            + "  \"units\": ["
            + "    {\"id\": \"SNCF::MOCK_UM2_A\", \"lineNumber\": \"TGV\", \"color\": \"#FFFFFF\", \"fillColor\": \"#7A1C55\"},"
            + "    {\"id\": \"SNCF::MOCK_UM2_B\", \"lineNumber\": \"TGV\", \"color\": \"#FFFFFF\", \"fillColor\": \"#7A1C55\"}"
            + "  ]"
            + "},"
            + "{"
            + "  \"id\": \"SNCF::MOCK_UM_TERM_LONG\","
            + "  \"lineNumber\": \"83501\","
            + "  \"vehicleNumber\": \"83501\","
            + "  \"fillColor\": \"#1565C0\","
            + "  \"color\": \"#FFFFFF\","
            + "  \"position\": {\"latitude\": 48.8455, \"longitude\": 2.3715, \"bearing\": 85.0, \"atStop\": false, \"distanceTraveled\": 25.0, \"type\": \"GPS\", \"recordedAt\": \"2026-12-08T08:15:00Z\"},"
            + "  \"units\": ["
            + "    {\"id\": \"SNCF::MOCK_UM_TERM_LONG\", \"lineNumber\": \"83501\", \"color\": \"#FFFFFF\", \"fillColor\": \"#1565C0\"},"
            + "    {\"id\": \"SNCF::MOCK_UM_TERM_SHORT\", \"lineNumber\": \"83503\", \"color\": \"#FFFFFF\", \"fillColor\": \"#E91E63\"}"
            + "  ]"
            + "},"
            + "{"
            + "  \"id\": \"SNCF::MOCK_UM3_1\","
            + "  \"lineNumber\": \"TER\","
            + "  \"vehicleNumber\": \"86011\","
            + "  \"fillColor\": \"#00695C\","
            + "  \"color\": \"#FFFFFF\","
            + "  \"position\": {\"latitude\": 48.8465, \"longitude\": 2.3785, \"bearing\": 195.0, \"atStop\": false, \"distanceTraveled\": 42.5, \"type\": \"GPS\", \"recordedAt\": \"2026-12-08T22:05:00Z\"},"
            + "  \"units\": ["
            + "    {\"id\": \"SNCF::MOCK_UM3_1\", \"lineNumber\": \"TER\", \"color\": \"#FFFFFF\", \"fillColor\": \"#00695C\"},"
            + "    {\"id\": \"SNCF::MOCK_UM3_2\", \"lineNumber\": \"TER\", \"color\": \"#FFFFFF\", \"fillColor\": \"#00695C\"},"
            + "    {\"id\": \"SNCF::MOCK_UM3_3\", \"lineNumber\": \"IC\", \"color\": \"#FFFFFF\", \"fillColor\": \"#1565C0\"}"
            + "  ]"
            + "},"
            + "{"
            + "  \"id\": \"SNCF::MOCK_UM_EDGE\","
            + "  \"lineNumber\": \"REMI\","
            + "  \"vehicleNumber\": \"16805\","
            + "  \"fillColor\": \"#2E7D32\","
            + "  \"color\": \"#FFFFFF\","
            + "  \"position\": {\"latitude\": 48.8420, \"longitude\": 2.3710, \"bearing\": 90.0, \"atStop\": false, \"distanceTraveled\": 12.0, \"type\": \"COMPUTED\", \"recordedAt\": \"2026-12-08T22:02:00Z\"},"
            + "  \"units\": []"
            + "},"
            + "{"
            + "  \"id\": \"BUS::MOCK_SINGLE\","
            + "  \"lineNumber\": \"63\","
            + "  \"vehicleNumber\": \"2045\","
            + "  \"fillColor\": \"#E65100\","
            + "  \"color\": \"#FFFFFF\","
            + "  \"position\": {\"latitude\": 48.8430, \"longitude\": 2.3690, \"bearing\": 270.0, \"atStop\": true, \"distanceTraveled\": 5.4, \"type\": \"THEORETICAL\", \"recordedAt\": \"2026-12-08T22:03:00Z\"},"
            + "  \"units\": [{\"id\": \"BUS::MOCK_SINGLE\", \"lineNumber\": \"63\", \"color\": \"#FFFFFF\", \"fillColor\": \"#E65100\"}]"
            + "}"
            + "]";

    private static final Map<String, String> MOCK_JOURNEYS_JSON = new HashMap<>();

    static {
        MOCK_JOURNEYS_JSON.put("SNCF::MOCK_UM2_A", "{"
                + "\"id\": \"SNCF::MOCK_UM2_A\","
                + "\"line\": {\"id\": 101, \"lineRef\": \"SNCF:TGV\", \"lineNumber\": \"TGV\", \"networkId\": 1, \"color\": \"#7A1C55\", \"textColor\": \"#FFFFFF\"},"
                + "\"destination\": \"Lyon Part-Dieu\","
                + "\"coupledUnits\": [\"SNCF::MOCK_UM2_B\"],"
                + "\"serviceDate\": \"2026-12-08\","
                + "\"occupancy\": \"LOW\","
                + "\"wheelchairAccessibility\": \"ACCESSIBLE\","
                + "\"bikeAccessibility\": \"ACCESSIBLE\","
                + "\"position\": {\"latitude\": 48.8443, \"longitude\": 2.3744, \"bearing\": 145.0, \"atStop\": true, \"distanceTraveled\": 0.0, \"type\": \"GPS\", \"recordedAt\": \"2026-12-08T22:00:00Z\"},"
                + "\"network\": {\"id\": 1, \"ref\": \"SNCF\", \"name\": \"TGV INOUI\", \"regionId\": 11, \"authority\": \"SNCF Voyageurs\", \"countryCode\": \"FR\", \"color\": \"#7A1C55\", \"textColor\": \"#FFFFFF\", \"hasVehiclesFeature\": true},"
                + "\"vehicle\": {\"id\": \"RAME-201\", \"number\": \"201\", \"designation\": \"TGV Duplex\", \"tcId\": \"87001\", \"type\": \"TRAIN\", \"airConditioning\": \"YES\", \"usbPorts\": true},"
                + "\"stops\": ["
                + "  {\"stopName\": \"Paris Gare de Lyon\", \"stopOrder\": 1, \"stopRef\": \"FRPLY\", \"stopUIC\": \"87686006\", \"stopType\": \"START\", \"departureAimedTime\": \"2026-12-08T22:00:00+01:00\", \"departureExpectedTime\": \"2026-12-08T22:00:00+01:00\", \"departureTimeDifference\": 0, \"callStatus\": \"SCHEDULED\", \"distanceTraveled\": 0.0, \"latitude\": 48.8443, \"longitude\": 2.3744, \"platform\": {\"name\": \"A\", \"percentage\": 95}, \"flags\": [\"NO_DROP_OFF\"]},"
                + "  {\"stopName\": \"Mâcon Loché TGV\", \"stopOrder\": 2, \"stopRef\": \"FRMAC\", \"stopUIC\": \"87725689\", \"stopType\": \"SPLIT\", \"arrivalAimedTime\": \"2026-12-08T23:32:00+01:00\", \"arrivalExpectedTime\": \"2026-12-08T23:37:00+01:00\", \"arrivalTimeDifference\": 5, \"stopDuration\": 3, \"departureAimedTime\": \"2026-12-08T23:35:00+01:00\", \"departureExpectedTime\": \"2026-12-08T23:40:00+01:00\", \"departureTimeDifference\": 5, \"callStatus\": \"SCHEDULED\", \"distanceTraveled\": 340.0, \"latitude\": 46.2830, \"longitude\": 4.7820, \"platform\": {\"name\": \"1\", \"percentage\": 80}},"
                + "  {\"stopName\": \"Lyon Part-Dieu\", \"stopOrder\": 3, \"stopRef\": \"FRLPD\", \"stopUIC\": \"87723197\", \"stopType\": \"END\", \"arrivalAimedTime\": \"2026-12-09T00:05:00+01:00\", \"arrivalExpectedTime\": \"2026-12-09T00:10:00+01:00\", \"arrivalTimeDifference\": 5, \"callStatus\": \"SCHEDULED\", \"distanceTraveled\": 427.0, \"latitude\": 45.7606, \"longitude\": 4.8594, \"platform\": {\"name\": \"G\", \"percentage\": 100}, \"flags\": [\"NO_PICKUP\"]}"
                + "],"
                + "\"path\": {\"id\": \"PATH_UM2_A\", \"segments\": [[{\"lat\": 48.8443, \"long\": 2.3744, \"dist\": 0.0}, {\"lat\": 47.5000, \"long\": 3.5500, \"dist\": 180.0}, {\"lat\": 46.2830, \"long\": 4.7820, \"dist\": 340.0}, {\"lat\": 45.7606, \"long\": 4.8594, \"dist\": 427.0}]]},"
                + "\"updatedAt\": \"2026-12-08T22:00:00Z\""
                + "}");

        MOCK_JOURNEYS_JSON.put("SNCF::MOCK_UM2_B", "{"
                + "\"id\": \"SNCF::MOCK_UM2_B\","
                + "\"line\": {\"id\": 101, \"lineRef\": \"SNCF:TGV\", \"lineNumber\": \"TGV\", \"networkId\": 1, \"color\": \"#7A1C55\", \"textColor\": \"#FFFFFF\"},"
                + "\"destination\": \"Marseille Saint-Charles\","
                + "\"coupledUnits\": [\"SNCF::MOCK_UM2_A\"],"
                + "\"serviceDate\": \"2026-12-08\","
                + "\"occupancy\": \"MEDIUM\","
                + "\"wheelchairAccessibility\": \"NON_ACCESSIBLE\","
                + "\"bikeAccessibility\": \"ACCESSIBLE\","
                + "\"position\": {\"latitude\": 48.8443, \"longitude\": 2.3744, \"bearing\": 145.0, \"atStop\": true, \"distanceTraveled\": 0.0, \"type\": \"COMPUTED\", \"recordedAt\": \"2026-12-08T22:00:00Z\"},"
                + "\"network\": {\"id\": 1, \"ref\": \"SNCF\", \"name\": \"TGV INOUI\", \"regionId\": 11, \"authority\": \"SNCF Voyageurs\", \"countryCode\": \"FR\", \"color\": \"#7A1C55\", \"textColor\": \"#FFFFFF\", \"hasVehiclesFeature\": true},"
                + "\"vehicle\": {\"id\": \"RAME-202\", \"number\": \"202\", \"designation\": \"TGV Duplex\", \"tcId\": \"87002\", \"type\": \"TRAIN\", \"airConditioning\": \"YES\", \"usbPorts\": false},"
                + "\"stops\": ["
                + "  {\"stopName\": \"Paris Gare de Lyon\", \"stopOrder\": 1, \"stopRef\": \"FRPLY\", \"stopUIC\": \"87686006\", \"stopType\": \"START\", \"departureAimedTime\": \"2026-12-08T22:00:00+01:00\", \"departureExpectedTime\": \"2026-12-08T22:00:00+01:00\", \"departureTimeDifference\": 0, \"callStatus\": \"SCHEDULED\", \"distanceTraveled\": 0.0, \"latitude\": 48.8443, \"longitude\": 2.3744, \"platform\": {\"name\": \"A\", \"percentage\": 95}},"
                + "  {\"stopName\": \"Le Creusot TGV\", \"stopOrder\": 2, \"stopRef\": \"FRCRU\", \"stopType\": \"INTERMEDIATE\", \"arrivalAimedTime\": \"2026-12-08T23:12:00+01:00\", \"callStatus\": \"SKIPPED\", \"distanceTraveled\": 280.0, \"latitude\": 46.7686, \"longitude\": 4.4608},"
                + "  {\"stopName\": \"Mâcon Loché TGV\", \"stopOrder\": 3, \"stopRef\": \"FRMAC\", \"stopUIC\": \"87725689\", \"stopType\": \"SPLIT\", \"arrivalAimedTime\": \"2026-12-08T23:32:00+01:00\", \"arrivalExpectedTime\": \"2026-12-08T23:37:00+01:00\", \"arrivalTimeDifference\": 5, \"stopDuration\": 8, \"departureAimedTime\": \"2026-12-08T23:40:00+01:00\", \"departureExpectedTime\": \"2026-12-08T23:45:00+01:00\", \"departureTimeDifference\": 5, \"callStatus\": \"SCHEDULED\", \"distanceTraveled\": 340.0, \"latitude\": 46.2830, \"longitude\": 4.7820, \"platform\": {\"name\": \"1\", \"percentage\": 80}},"
                + "  {\"stopName\": \"Valence TGV\", \"stopOrder\": 4, \"stopRef\": \"FRVLG\", \"stopType\": \"INTERMEDIATE\", \"arrivalAimedTime\": \"2026-12-09T00:18:00+01:00\", \"arrivalExpectedTime\": \"2026-12-09T00:18:00+01:00\", \"callStatus\": \"UNSCHEDULED\", \"distanceTraveled\": 510.0, \"latitude\": 44.9919, \"longitude\": 4.9786, \"platform\": {\"name\": \"3\", \"percentage\": 70}},"
                + "  {\"stopName\": \"Marseille Saint-Charles\", \"stopOrder\": 5, \"stopRef\": \"FRMSC\", \"stopType\": \"END\", \"arrivalAimedTime\": \"2026-12-09T01:20:00+01:00\", \"arrivalExpectedTime\": \"2026-12-09T01:25:00+01:00\", \"arrivalTimeDifference\": 5, \"callStatus\": \"SCHEDULED\", \"distanceTraveled\": 750.0, \"latitude\": 43.3026, \"longitude\": 5.3804, \"platform\": {\"name\": \"B\", \"percentage\": 100}}"
                + "],"
                + "\"path\": {\"id\": \"PATH_UM2_B\", \"segments\": [[{\"lat\": 48.8443, \"long\": 2.3744, \"dist\": 0.0}, {\"lat\": 44.9919, \"long\": 4.9786, \"dist\": 510.0}, {\"lat\": 43.3026, \"long\": 5.3804, \"dist\": 750.0}]], \"deviatedSegments\": [[{\"lat\": 47.2, \"long\": 4.1}, {\"lat\": 46.7686, \"long\": 4.4608}, {\"lat\": 46.0, \"long\": 4.7}]]},"
                + "\"updatedAt\": \"2026-12-08T22:00:00Z\""
                + "}");

        MOCK_JOURNEYS_JSON.put("SNCF::MOCK_UM_TERM_LONG", "{"
                + "\"id\": \"SNCF::MOCK_UM_TERM_LONG\","
                + "\"line\": {\"id\": 102, \"lineRef\": \"SNCF:TER\", \"lineNumber\": \"83501\", \"networkId\": 1, \"color\": \"#1565C0\", \"textColor\": \"#FFFFFF\"},"
                + "\"destination\": \"Bâle SBB\","
                + "\"coupledUnits\": [\"SNCF::MOCK_UM_TERM_SHORT\"],"
                + "\"serviceDate\": \"2026-12-08\","
                + "\"occupancy\": \"LOW\","
                + "\"wheelchairAccessibility\": \"ACCESSIBLE\","
                + "\"bikeAccessibility\": \"ACCESSIBLE\","
                + "\"position\": {\"latitude\": 48.8455, \"longitude\": 2.3715, \"bearing\": 85.0, \"atStop\": false, \"distanceTraveled\": 25.0, \"type\": \"GPS\", \"recordedAt\": \"2026-12-08T08:15:00Z\"},"
                + "\"network\": {\"id\": 1, \"ref\": \"SNCF\", \"name\": \"TER Grand Est\", \"regionId\": 44, \"authority\": \"SNCF Voyageurs\", \"countryCode\": \"FR\", \"color\": \"#1565C0\", \"textColor\": \"#FFFFFF\", \"hasVehiclesFeature\": true},"
                + "\"stops\": ["
                + "  {\"stopName\": \"Paris Est\", \"stopOrder\": 1, \"stopRef\": \"FRPAR\", \"stopUIC\": \"87113001\", \"stopType\": \"START\", \"departureAimedTime\": \"2026-12-08T08:00:00+01:00\", \"departureExpectedTime\": \"2026-12-08T08:00:00+01:00\", \"callStatus\": \"SCHEDULED\", \"distanceTraveled\": 0.0, \"latitude\": 48.8763, \"longitude\": 2.3594, \"platform\": {\"name\": \"4\", \"percentage\": 100}},"
                + "  {\"stopName\": \"Nancy\", \"stopOrder\": 2, \"stopRef\": \"FRENC\", \"stopUIC\": \"87141002\", \"stopType\": \"INTERMEDIATE\", \"arrivalAimedTime\": \"2026-12-08T09:15:00+01:00\", \"arrivalExpectedTime\": \"2026-12-08T09:15:00+01:00\", \"departureAimedTime\": \"2026-12-08T09:18:00+01:00\", \"departureExpectedTime\": \"2026-12-08T09:18:00+01:00\", \"stopDuration\": 3, \"callStatus\": \"SCHEDULED\", \"distanceTraveled\": 280.0, \"latitude\": 48.6898, \"longitude\": 6.1743, \"platform\": {\"name\": \"2\", \"percentage\": 90}},"
                + "  {\"stopName\": \"Strasbourg\", \"stopOrder\": 3, \"stopRef\": \"FRSTR\", \"stopUIC\": \"87212027\", \"stopType\": \"SPLIT\", \"arrivalAimedTime\": \"2026-12-08T10:00:00+01:00\", \"arrivalExpectedTime\": \"2026-12-08T10:00:00+01:00\", \"departureAimedTime\": \"2026-12-08T10:05:00+01:00\", \"departureExpectedTime\": \"2026-12-08T10:05:00+01:00\", \"stopDuration\": 5, \"callStatus\": \"SCHEDULED\", \"distanceTraveled\": 400.0, \"latitude\": 48.5851, \"longitude\": 7.7346, \"platform\": {\"name\": \"1\", \"percentage\": 100}},"
                + "  {\"stopName\": \"Colmar\", \"stopOrder\": 4, \"stopRef\": \"FRCOL\", \"stopUIC\": \"87182014\", \"stopType\": \"INTERMEDIATE\", \"arrivalAimedTime\": \"2026-12-08T10:35:00+01:00\", \"arrivalExpectedTime\": \"2026-12-08T10:35:00+01:00\", \"departureAimedTime\": \"2026-12-08T10:37:00+01:00\", \"departureExpectedTime\": \"2026-12-08T10:37:00+01:00\", \"stopDuration\": 2, \"callStatus\": \"SCHEDULED\", \"distanceTraveled\": 465.0, \"latitude\": 48.0736, \"longitude\": 7.3478, \"platform\": {\"name\": \"A\", \"percentage\": 95}},"
                + "  {\"stopName\": \"Bâle SBB\", \"stopOrder\": 5, \"stopRef\": \"CHBSL\", \"stopUIC\": \"85000109\", \"stopType\": \"END\", \"arrivalAimedTime\": \"2026-12-08T11:20:00+01:00\", \"arrivalExpectedTime\": \"2026-12-08T11:20:00+01:00\", \"callStatus\": \"SCHEDULED\", \"distanceTraveled\": 540.0, \"latitude\": 47.5474, \"longitude\": 7.5896, \"platform\": {\"name\": \"31\", \"percentage\": 100}}"
                + "],"
                + "\"path\": {\"id\": \"PATH_UM_TERM_LONG\", \"segments\": [[{\"lat\": 48.8763, \"long\": 2.3594, \"dist\": 0.0}, {\"lat\": 48.6898, \"long\": 6.1743, \"dist\": 280.0}, {\"lat\": 48.5851, \"long\": 7.7346, \"dist\": 400.0}, {\"lat\": 48.0736, \"long\": 7.3478, \"dist\": 465.0}, {\"lat\": 47.5474, \"long\": 7.5896, \"dist\": 540.0}]]},"
                + "\"updatedAt\": \"2026-12-08T08:15:00Z\""
                + "}");

        MOCK_JOURNEYS_JSON.put("SNCF::MOCK_UM_TERM_SHORT", "{"
                + "\"id\": \"SNCF::MOCK_UM_TERM_SHORT\","
                + "\"line\": {\"id\": 102, \"lineRef\": \"SNCF:TER\", \"lineNumber\": \"83503\", \"networkId\": 1, \"color\": \"#E91E63\", \"textColor\": \"#FFFFFF\"},"
                + "\"destination\": \"Strasbourg\","
                + "\"coupledUnits\": [\"SNCF::MOCK_UM_TERM_LONG\"],"
                + "\"serviceDate\": \"2026-12-08\","
                + "\"occupancy\": \"MEDIUM\","
                + "\"wheelchairAccessibility\": \"ACCESSIBLE\","
                + "\"bikeAccessibility\": \"ACCESSIBLE\","
                + "\"position\": {\"latitude\": 48.8455, \"longitude\": 2.3715, \"bearing\": 85.0, \"atStop\": false, \"distanceTraveled\": 25.0, \"type\": \"GPS\", \"recordedAt\": \"2026-12-08T08:15:00Z\"},"
                + "\"network\": {\"id\": 1, \"ref\": \"SNCF\", \"name\": \"TER Grand Est\", \"regionId\": 44, \"authority\": \"SNCF Voyageurs\", \"countryCode\": \"FR\", \"color\": \"#E91E63\", \"textColor\": \"#FFFFFF\", \"hasVehiclesFeature\": true},"
                + "\"stops\": ["
                + "  {\"stopName\": \"Paris Est\", \"stopOrder\": 1, \"stopRef\": \"FRPAR\", \"stopUIC\": \"87113001\", \"stopType\": \"START\", \"departureAimedTime\": \"2026-12-08T08:00:00+01:00\", \"departureExpectedTime\": \"2026-12-08T08:00:00+01:00\", \"callStatus\": \"SCHEDULED\", \"distanceTraveled\": 0.0, \"latitude\": 48.8763, \"longitude\": 2.3594, \"platform\": {\"name\": \"4\", \"percentage\": 100}},"
                + "  {\"stopName\": \"Nancy\", \"stopOrder\": 2, \"stopRef\": \"FRENC\", \"stopUIC\": \"87141002\", \"stopType\": \"INTERMEDIATE\", \"arrivalAimedTime\": \"2026-12-08T09:15:00+01:00\", \"arrivalExpectedTime\": \"2026-12-08T09:15:00+01:00\", \"departureAimedTime\": \"2026-12-08T09:18:00+01:00\", \"departureExpectedTime\": \"2026-12-08T09:18:00+01:00\", \"stopDuration\": 3, \"callStatus\": \"SCHEDULED\", \"distanceTraveled\": 280.0, \"latitude\": 48.6898, \"longitude\": 6.1743, \"platform\": {\"name\": \"2\", \"percentage\": 90}},"
                + "  {\"stopName\": \"Strasbourg\", \"stopOrder\": 3, \"stopRef\": \"FRSTR\", \"stopUIC\": \"87212027\", \"stopType\": \"END\", \"arrivalAimedTime\": \"2026-12-08T10:00:00+01:00\", \"arrivalExpectedTime\": \"2026-12-08T10:00:00+01:00\", \"callStatus\": \"SCHEDULED\", \"distanceTraveled\": 400.0, \"latitude\": 48.5851, \"longitude\": 7.7346, \"platform\": {\"name\": \"1\", \"percentage\": 100}}"
                + "],"
                + "\"path\": {\"id\": \"PATH_UM_TERM_SHORT\", \"segments\": [[{\"lat\": 48.8763, \"long\": 2.3594, \"dist\": 0.0}, {\"lat\": 48.6898, \"long\": 6.1743, \"dist\": 280.0}, {\"lat\": 48.5851, \"long\": 7.7346, \"dist\": 400.0}]]},"
                + "\"updatedAt\": \"2026-12-08T08:15:00Z\""
                + "}");

        MOCK_JOURNEYS_JSON.put("SNCF::MOCK_UM3_1", "{"
                + "\"id\": \"SNCF::MOCK_UM3_1\","
                + "\"line\": {\"id\": 201, \"lineRef\": \"SNCF:TER\", \"lineNumber\": \"TER\", \"networkId\": 2, \"color\": \"#00695C\", \"textColor\": \"#FFFFFF\"},"
                + "\"destination\": \"Orléans\","
                + "\"coupledUnits\": [\"SNCF::MOCK_UM3_2\", \"SNCF::MOCK_UM3_3\"],"
                + "\"serviceDate\": \"2026-12-08\","
                + "\"occupancy\": \"LOW\","
                + "\"wheelchairAccessibility\": \"ACCESSIBLE\","
                + "\"bikeAccessibility\": \"ACCESSIBLE\","
                + "\"position\": {\"latitude\": 48.8465, \"longitude\": 2.3785, \"bearing\": 195.0, \"atStop\": false, \"distanceTraveled\": 42.5, \"type\": \"GPS\", \"recordedAt\": \"2026-12-08T22:05:00Z\"},"
                + "\"network\": {\"id\": 2, \"ref\": \"REMI\", \"name\": \"Rémi Centre\", \"regionId\": 24, \"authority\": \"Région Centre-Val de Loire\", \"countryCode\": \"FR\", \"color\": \"#00695C\", \"textColor\": \"#FFFFFF\", \"hasVehiclesFeature\": true},"
                + "\"stops\": ["
                + "  {\"stopName\": \"Paris Austerlitz\", \"stopOrder\": 1, \"stopType\": \"START\", \"departureAimedTime\": \"2026-12-08T21:45:00+01:00\", \"departureExpectedTime\": \"2026-12-08T21:45:00+01:00\", \"callStatus\": \"SCHEDULED\", \"distanceTraveled\": 0.0, \"latitude\": 48.8423, \"longitude\": 2.3652, \"platform\": {\"name\": \"12\", \"percentage\": 90}},"
                + "  {\"stopName\": \"Les Aubrais\", \"stopOrder\": 2, \"stopType\": \"SPLIT\", \"arrivalAimedTime\": \"2026-12-08T22:48:00+01:00\", \"arrivalExpectedTime\": \"2026-12-08T22:48:00+01:00\", \"callStatus\": \"SCHEDULED\", \"distanceTraveled\": 118.0, \"latitude\": 47.9267, \"longitude\": 1.9069, \"platform\": {\"name\": \"2\", \"percentage\": 85}},"
                + "  {\"stopName\": \"Orléans\", \"stopOrder\": 3, \"stopType\": \"END\", \"arrivalAimedTime\": \"2026-12-08T22:55:00+01:00\", \"arrivalExpectedTime\": \"2026-12-08T22:55:00+01:00\", \"callStatus\": \"SCHEDULED\", \"distanceTraveled\": 121.0, \"latitude\": 47.9079, \"longitude\": 1.9044, \"platform\": {\"name\": \"E\", \"percentage\": 100}}"
                + "],"
                + "\"path\": {\"id\": \"PATH_UM3_1\", \"segments\": [[{\"lat\": 48.8423, \"long\": 2.3652}, {\"lat\": 47.9267, \"long\": 1.9069}, {\"lat\": 47.9079, \"long\": 1.9044}]]},"
                + "\"updatedAt\": \"2026-12-08T22:05:00Z\""
                + "}");

        MOCK_JOURNEYS_JSON.put("SNCF::MOCK_UM3_2", "{"
                + "\"id\": \"SNCF::MOCK_UM3_2\","
                + "\"line\": {\"id\": 201, \"lineRef\": \"SNCF:TER\", \"lineNumber\": \"TER\", \"networkId\": 2, \"color\": \"#00695C\", \"textColor\": \"#FFFFFF\"},"
                + "\"destination\": \"Tours\","
                + "\"coupledUnits\": [\"SNCF::MOCK_UM3_1\", \"SNCF::MOCK_UM3_3\"],"
                + "\"serviceDate\": \"2026-12-08\","
                + "\"occupancy\": \"HIGH\","
                + "\"wheelchairAccessibility\": \"NON_ACCESSIBLE\","
                + "\"bikeAccessibility\": \"NON_ACCESSIBLE\","
                + "\"position\": {\"latitude\": 48.8465, \"longitude\": 2.3785, \"bearing\": 195.0, \"atStop\": false, \"distanceTraveled\": 42.5, \"type\": \"THEORETICAL\", \"recordedAt\": \"2026-12-08T22:05:00Z\"},"
                + "\"network\": {\"id\": 2, \"ref\": \"REMI\", \"name\": \"Rémi Centre\", \"regionId\": 24, \"authority\": \"Région Centre-Val de Loire\", \"countryCode\": \"FR\", \"color\": \"#00695C\", \"textColor\": \"#FFFFFF\", \"hasVehiclesFeature\": true},"
                + "\"stops\": ["
                + "  {\"stopName\": \"Paris Austerlitz\", \"stopOrder\": 1, \"stopType\": \"START\", \"departureAimedTime\": \"2026-12-08T21:45:00+01:00\", \"departureExpectedTime\": \"2026-12-08T21:45:00+01:00\", \"callStatus\": \"SCHEDULED\", \"distanceTraveled\": 0.0, \"latitude\": 48.8423, \"longitude\": 2.3652},"
                + "  {\"stopName\": \"Les Aubrais\", \"stopOrder\": 2, \"stopType\": \"SPLIT\", \"arrivalAimedTime\": \"2026-12-08T22:48:00+01:00\", \"arrivalExpectedTime\": \"2026-12-08T22:48:00+01:00\", \"departureAimedTime\": \"2026-12-08T22:54:00+01:00\", \"departureExpectedTime\": \"2026-12-08T22:54:00+01:00\", \"callStatus\": \"SCHEDULED\", \"distanceTraveled\": 118.0, \"latitude\": 47.9267, \"longitude\": 1.9069, \"platform\": {\"name\": \"2\", \"percentage\": 85}},"
                + "  {\"stopName\": \"Blois - Chambord\", \"stopOrder\": 3, \"stopType\": \"INTERMEDIATE\", \"arrivalAimedTime\": \"2026-12-08T23:20:00+01:00\", \"arrivalExpectedTime\": \"2026-12-08T23:28:00+01:00\", \"arrivalTimeDifference\": 8, \"callStatus\": \"SCHEDULED\", \"distanceTraveled\": 178.0, \"latitude\": 47.5858, \"longitude\": 1.3247, \"platform\": {\"name\": \"1\", \"percentage\": 75}},"
                + "  {\"stopName\": \"Tours\", \"stopOrder\": 4, \"stopType\": \"END\", \"arrivalAimedTime\": \"2026-12-08T23:55:00+01:00\", \"arrivalExpectedTime\": \"2026-12-09T00:03:00+01:00\", \"arrivalTimeDifference\": 8, \"callStatus\": \"SCHEDULED\", \"distanceTraveled\": 235.0, \"latitude\": 47.3897, \"longitude\": 0.6939, \"platform\": {\"name\": \"F\", \"percentage\": 100}}"
                + "],"
                + "\"path\": {\"id\": \"PATH_UM3_2\", \"segments\": [[{\"lat\": 48.8423, \"long\": 2.3652}, {\"lat\": 47.5858, \"long\": 1.3247}, {\"lat\": 47.3897, \"long\": 0.6939}]]},"
                + "\"updatedAt\": \"2026-12-08T22:05:00Z\""
                + "}");

        MOCK_JOURNEYS_JSON.put("SNCF::MOCK_UM3_3", "{"
                + "\"id\": \"SNCF::MOCK_UM3_3\","
                + "\"line\": {\"id\": 202, \"lineRef\": \"SNCF:IC\", \"lineNumber\": \"IC\", \"networkId\": 3, \"color\": \"#1565C0\", \"textColor\": \"#FFFFFF\"},"
                + "\"destination\": \"Bourges\","
                + "\"coupledUnits\": [\"SNCF::MOCK_UM3_1\", \"SNCF::MOCK_UM3_2\"],"
                + "\"serviceDate\": \"2026-12-08\","
                + "\"occupancy\": \"UNKNOWN\","
                + "\"wheelchairAccessibility\": \"UNKNOWN\","
                + "\"bikeAccessibility\": \"UNKNOWN\","
                + "\"position\": {\"latitude\": 48.8465, \"longitude\": 2.3785, \"bearing\": 195.0, \"atStop\": false, \"distanceTraveled\": 42.5, \"type\": \"UNKNOWN\", \"recordedAt\": \"2026-12-08T22:05:00Z\"},"
                + "\"network\": {\"id\": 3, \"ref\": \"INTERCITES\", \"name\": \"Intercités\", \"regionId\": 24, \"authority\": \"SNCF\", \"countryCode\": \"FR\", \"color\": \"#1565C0\", \"textColor\": \"#FFFFFF\", \"hasVehiclesFeature\": true},"
                + "\"stops\": ["
                + "  {\"stopName\": \"Paris Austerlitz\", \"stopOrder\": 1, \"stopType\": \"START\", \"departureAimedTime\": \"2026-12-08T21:45:00+01:00\", \"departureExpectedTime\": \"2026-12-08T21:45:00+01:00\", \"callStatus\": \"SCHEDULED\", \"distanceTraveled\": 0.0, \"latitude\": 48.8423, \"longitude\": 2.3652},"
                + "  {\"stopName\": \"Les Aubrais\", \"stopOrder\": 2, \"stopType\": \"SPLIT\", \"arrivalAimedTime\": \"2026-12-08T22:48:00+01:00\", \"arrivalExpectedTime\": \"2026-12-08T22:48:00+01:00\", \"departureAimedTime\": \"2026-12-08T22:58:00+01:00\", \"departureExpectedTime\": \"2026-12-08T22:58:00+01:00\", \"callStatus\": \"SCHEDULED\", \"distanceTraveled\": 118.0, \"latitude\": 47.9267, \"longitude\": 1.9069, \"platform\": {\"name\": \"2\", \"percentage\": 85}},"
                + "  {\"stopName\": \"Vierzon\", \"stopOrder\": 3, \"stopType\": \"INTERMEDIATE\", \"arrivalAimedTime\": \"2026-12-08T23:25:00+01:00\", \"arrivalExpectedTime\": \"2026-12-08T23:25:00+01:00\", \"callStatus\": \"SCHEDULED\", \"distanceTraveled\": 200.0, \"latitude\": 47.2266, \"longitude\": 2.0597},"
                + "  {\"stopName\": \"Bourges\", \"stopOrder\": 4, \"stopType\": \"END\", \"arrivalAimedTime\": \"2026-12-08T23:48:00+01:00\", \"arrivalExpectedTime\": \"2026-12-08T23:48:00+01:00\", \"callStatus\": \"SCHEDULED\", \"distanceTraveled\": 232.0, \"latitude\": 47.0942, \"longitude\": 2.3944}"
                + "],"
                + "\"path\": {\"id\": \"PATH_UM3_3\", \"segments\": [[{\"lat\": 48.8423, \"long\": 2.3652}, {\"lat\": 47.2266, \"long\": 2.0597}, {\"lat\": 47.0942, \"long\": 2.3944}]]},"
                + "\"updatedAt\": \"2026-12-08T22:05:00Z\""
                + "}");

        MOCK_JOURNEYS_JSON.put("SNCF::MOCK_UM_EDGE", "{"
                + "\"id\": \"SNCF::MOCK_UM_EDGE\","
                + "\"line\": {\"id\": 203, \"lineRef\": \"SNCF:REMI\", \"lineNumber\": \"REMI\", \"networkId\": 2, \"color\": \"#2E7D32\", \"textColor\": \"#FFFFFF\"},"
                + "\"destination\": \"Chartres (units vide)\","
                + "\"coupledUnits\": [\"SNCF::MOCK_UM_EDGE_B\"],"
                + "\"serviceDate\": \"2026-12-08\","
                + "\"occupancy\": \"MEDIUM\","
                + "\"wheelchairAccessibility\": \"ACCESSIBLE\","
                + "\"bikeAccessibility\": \"NON_ACCESSIBLE\","
                + "\"position\": {\"latitude\": 48.8420, \"longitude\": 2.3710, \"bearing\": 90.0, \"atStop\": false, \"distanceTraveled\": 12.0, \"type\": \"COMPUTED\", \"recordedAt\": \"2026-12-08T22:02:00Z\"},"
                + "\"network\": {\"id\": 2, \"ref\": \"REMI\", \"name\": \"Rémi\", \"regionId\": 24, \"authority\": \"SNCF\", \"countryCode\": \"FR\", \"color\": \"#2E7D32\", \"textColor\": \"#FFFFFF\", \"hasVehiclesFeature\": true},"
                + "\"stops\": ["
                + "  {\"stopName\": \"Paris Montparnasse\", \"stopOrder\": 1, \"stopType\": \"START\", \"departureAimedTime\": \"2026-12-08T21:50:00+01:00\", \"departureExpectedTime\": \"2026-12-08T21:50:00+01:00\", \"callStatus\": \"SCHEDULED\", \"distanceTraveled\": 0.0, \"latitude\": 48.8412, \"longitude\": 2.3204},"
                + "  {\"stopName\": \"Chartres\", \"stopOrder\": 2, \"stopType\": \"END\", \"arrivalAimedTime\": \"2026-12-08T22:58:00+01:00\", \"arrivalExpectedTime\": \"2026-12-08T22:58:00+01:00\", \"callStatus\": \"SCHEDULED\", \"distanceTraveled\": 88.0, \"latitude\": 48.4480, \"longitude\": 1.4810}"
                + "],"
                + "\"path\": {\"id\": \"PATH_EDGE\", \"segments\": [[{\"lat\": 48.8412, \"long\": 2.3204}, {\"lat\": 48.4480, \"long\": 1.4810}]]},"
                + "\"updatedAt\": \"2026-12-08T22:02:00Z\""
                + "}");

        MOCK_JOURNEYS_JSON.put("BUS::MOCK_SINGLE", "{"
                + "\"id\": \"BUS::MOCK_SINGLE\","
                + "\"line\": {\"id\": 301, \"lineRef\": \"RATP:63\", \"lineNumber\": \"63\", \"networkId\": 10, \"color\": \"#E65100\", \"textColor\": \"#FFFFFF\"},"
                + "\"destination\": \"Porte de la Muette\","
                + "\"coupledUnits\": [],"
                + "\"serviceDate\": \"2026-12-08\","
                + "\"occupancy\": \"HIGH\","
                + "\"wheelchairAccessibility\": \"ACCESSIBLE\","
                + "\"bikeAccessibility\": \"NON_ACCESSIBLE\","
                + "\"position\": {\"latitude\": 48.8430, \"longitude\": 2.3690, \"bearing\": 270.0, \"atStop\": true, \"distanceTraveled\": 5.4, \"type\": \"THEORETICAL\", \"recordedAt\": \"2026-12-08T22:03:00Z\"},"
                + "\"network\": {\"id\": 10, \"ref\": \"RATP\", \"name\": \"RATP\", \"regionId\": 11, \"authority\": \"IDFM\", \"countryCode\": \"FR\", \"color\": \"#E65100\", \"textColor\": \"#FFFFFF\", \"hasVehiclesFeature\": true},"
                + "\"stops\": ["
                + "  {\"stopName\": \"Gare de Lyon\", \"stopOrder\": 1, \"stopType\": \"START\", \"departureAimedTime\": \"2026-12-08T22:00:00+01:00\", \"departureExpectedTime\": \"2026-12-08T22:00:00+01:00\", \"callStatus\": \"SCHEDULED\", \"distanceTraveled\": 0.0, \"latitude\": 48.8430, \"longitude\": 2.3690},"
                + "  {\"stopName\": \"Porte de la Muette\", \"stopOrder\": 2, \"stopType\": \"END\", \"arrivalAimedTime\": \"2026-12-08T22:42:00+01:00\", \"arrivalExpectedTime\": \"2026-12-08T22:42:00+01:00\", \"callStatus\": \"SCHEDULED\", \"distanceTraveled\": 9.5, \"latitude\": 48.8647, \"longitude\": 2.2738}"
                + "],"
                + "\"path\": {\"id\": \"PATH_BUS_63\", \"segments\": [[{\"lat\": 48.8430, \"long\": 2.3690}, {\"lat\": 48.8647, \"long\": 2.2738}]]},"
                + "\"updatedAt\": \"2026-12-08T22:03:00Z\""
                + "}");
    }

    private SpottedMockData() {
    }

    public static boolean isMockMarkerId(String id) {
        return id != null && MOCK_JOURNEYS_JSON.containsKey(id);
    }

    public static List<MarkerStandardized> getMockMarkers() {
        Type listType = new TypeToken<List<SpottedMarkerData>>() {}.getType();
        List<SpottedMarkerData> rawMarkers = GSON.fromJson(MOCK_MARKERS_JSON, listType);
        List<MarkerStandardized> result = new ArrayList<>();
        if (rawMarkers == null) return result;

        for (SpottedMarkerData data : rawMarkers) {
            VehicleType type = VehicleType.guessFromMarkerId(data.getId());
            result.add(MarkerStandardized.createNewMarkerFrom(data, type));
        }
        return result;
    }

    public static SpottedJourneyDetails getMockJourneyDetails(String id) {
        String json = MOCK_JOURNEYS_JSON.get(id);
        if (json == null) return null;
        return GSON.fromJson(json, SpottedJourneyDetails.class);
    }
}
