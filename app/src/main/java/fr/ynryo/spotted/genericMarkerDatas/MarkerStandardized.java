package fr.ynryo.spotted.genericMarkerDatas;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import fr.ynryo.spotted.apiResponsesPOJO.journey.SpottedJourneyDetails;
import fr.ynryo.spotted.apiResponsesPOJO.journey.SpottedStopDetails;
import fr.ynryo.spotted.apiResponsesPOJO.markers.SpottedMarkerData;
import fr.ynryo.spotted.apiResponsesPOJO.markers.SpottedMarkerUnit;
import fr.ynryo.spotted.apiResponsesPOJO.path.SpottedPathPoint;
import fr.ynryo.spotted.utils.Time;

public class MarkerStandardized {

    // ==================== DONNÉES D'IDENTIFICATION ====================
    private VehicleType vehicleType;
    private String id = "";
    private int lineId = 0;
    private String lineNumber = null;

    // ==================== DONNÉES D'AFFICHAGE ====================
    private String fillColor = "#424242";
    private String textColor = "#FFFFFF";

    // ==================== POSITION ET DIRECTION ====================
    private double latitude = 0.0;
    private double longitude = 0.0;
    private float bearing = 0.0f;
    private JourneyTrackingType positionType;

    // ==================== DONNÉES DE VOYAGE ====================
    private String destination = "";
    private List<MarkerStop> stops = new ArrayList<>();
    private boolean atStop = false;
    private float distanceTraveled = 0.0f;
    private Object markerDataRoute = null;
    private URI networkLogoHref = null;
    private JourneyOccupancy occupancy;
    private JourneyAccessibilityFlags wheelchairAccessibility;
    private JourneyAccessibilityFlags bikeAccessibility;

    // ==================== NETWORK ====================
    private int networkId = 0;
    private String networkRef = "";
    private String networkName;

    // ==================== VÉHICULE ====================
    private String vehicleId = "";
    private String vehicleNumber = "";
    private String vehicleDesignation = "";
    private String vehicleTcId = "";
    private String vehicleTypeStr = "";
    private String vehicleAirConditioning = "";
    private boolean vehicleUsbPorts = false;

    // ==================== PATH ====================
    private String pathRef = "";
    private List<List<SpottedPathPoint>> pathSegments = new ArrayList<>();
    private List<List<SpottedPathPoint>> pathDeviated = new ArrayList<>();

    // ==================== MÉTADONNÉES ====================
    private boolean isFollowed = false;
    private Time createdAt;
    private Time lastUpdatedAt;
    private boolean detailsLoaded = false;

    // ==================== UNITÉS MULTIPLES (UM) ====================
    private List<SpottedMarkerUnit> units = new ArrayList<>();
    private List<String> coupledUnits = new ArrayList<>();

    private final static String TAG = "MarkerStandardized";

    // ==================== CONSTRUCTEURS ====================
    public MarkerStandardized() {
        this.createdAt = Time.now();
        this.lastUpdatedAt = Time.now();
        this.isFollowed = false;
        this.detailsLoaded = false;
    }

    // ==================== CONVERSION & FACTORY ====================
    public static MarkerStandardized createNewMarkerFrom(@NonNull SpottedMarkerData markerData, @NonNull VehicleType type) {
        MarkerStandardized marker = new MarkerStandardized();

        marker.vehicleType = type;
        marker.id = markerData.getId();
        marker.lineNumber = markerData.getLineNumber();
        marker.networkRef = markerData.getNetworkRef();

        if (markerData.getPosition() != null) {
            marker.latitude = markerData.getPosition().getLatitude();
            marker.longitude = markerData.getPosition().getLongitude();
            marker.bearing = markerData.getPosition().getBearing();
            marker.positionType = markerData.getPosition().getType();
            marker.atStop = markerData.getPosition().isAtStop();
            marker.distanceTraveled = markerData.getPosition().getDistanceTraveled();
        }

        marker.textColor = markerData.getColor();
        marker.fillColor = markerData.getFillColor();

        if (markerData.getUnits() != null) {
            marker.units = new ArrayList<>(markerData.getUnits());
        }

        marker.createdAt = Time.now();
        marker.lastUpdatedAt = Time.now();
        marker.detailsLoaded = false;

        return marker;
    }

    // ==================== HYDRATATION DES DONNÉES ====================
    public void setJourneyDetails(@NonNull SpottedJourneyDetails journeyDetails) {
        this.id = journeyDetails.getId();
        this.destination = journeyDetails.getDestination();
        this.occupancy = journeyDetails.getOccupancy();
        this.wheelchairAccessibility = journeyDetails.getWheelchairAccessibility();
        this.bikeAccessibility = journeyDetails.getBikeAccessibility();

        if (journeyDetails.getCoupledUnits() != null) {
            this.coupledUnits = new ArrayList<>(journeyDetails.getCoupledUnits());
        }

        if (journeyDetails.getLine() != null) {
            this.lineId = journeyDetails.getLine().getId();
            this.lineNumber = journeyDetails.getLine().getLineNumber();
        }

        if (journeyDetails.getNetwork() != null) {
            this.networkId = journeyDetails.getNetwork().getId();
            this.networkRef = journeyDetails.getNetwork().getRef();
            this.networkName = journeyDetails.getNetwork().getName();
            this.networkLogoHref = journeyDetails.getNetwork().getLogoHref();
        }

        if (journeyDetails.getPosition() != null) {
            this.latitude = journeyDetails.getPosition().getLatitude();
            this.longitude = journeyDetails.getPosition().getLongitude();
            this.bearing = journeyDetails.getPosition().getBearing();
            this.distanceTraveled = journeyDetails.getPosition().getDistanceTraveled();
            this.atStop = journeyDetails.getPosition().isAtStop();
            this.positionType = journeyDetails.getPosition().getType();
        }

        if (journeyDetails.getPath() != null) {
            this.pathRef = journeyDetails.getPath().getId();
            this.pathSegments = journeyDetails.getPath().getSegments();
            this.pathDeviated = journeyDetails.getPath().getDeviatedSegments();
            this.setMarkerDataRoute(journeyDetails.getPath());
        }

        if (journeyDetails.getStops() != null && !journeyDetails.getStops().isEmpty()) {
            this.stops.clear();

            for (int i = 0; i < journeyDetails.getStops().size(); i++) {
                SpottedStopDetails stopDetails = journeyDetails.getStops().get(i);

                String rawAimed = stopDetails.getDepartureAimedTime() != null ? stopDetails.getDepartureAimedTime() : stopDetails.getArrivalAimedTime();
                String rawExpected = stopDetails.getDepartureExpectedTime() != null ? stopDetails.getDepartureExpectedTime() : stopDetails.getArrivalExpectedTime();

                Time aimedTime = Time.parse(rawAimed);
                Time expectedTime = Time.parse(rawExpected);
                boolean isRealtime = expectedTime != null;

                Long delay = null;
                if (stopDetails.getDepartureTimeDifference() != null)
                    delay = stopDetails.getDepartureTimeDifference().longValue();
                else if (stopDetails.getArrivalTimeDifference() != null)
                    delay = stopDetails.getArrivalTimeDifference().longValue();
                else delay = Time.calculateDelayMinutes(aimedTime, expectedTime);

                String stopRef = stopDetails.getStopUIC();
                if (stopRef == null || stopRef.isEmpty()) stopRef = stopDetails.getStopName();

                MarkerStop stop = new MarkerStop(
                        stopRef,
                        stopDetails.getStopName(),
                        delay,
                        isRealtime ? expectedTime : aimedTime,
                        isRealtime, stopDetails.getStopOrder(),
                        stopDetails.getLongitude(),
                        stopDetails.getLatitude(),
                        stopDetails.getDistanceTraveled(),
                        stopDetails.getStopType(),
                        stopDetails.getCallStatus(),
                        stopDetails.getFlags(),
                        this
                );

                if (aimedTime != null || expectedTime != null) {
                    Time arrTime = Time.parse(stopDetails.getArrivalExpectedTime() != null ? stopDetails.getArrivalExpectedTime() : stopDetails.getArrivalAimedTime());
                    stop.setArrivalTime(arrTime != null ? arrTime : (isRealtime ? expectedTime : aimedTime));
                }

                if (stopDetails.getPlatform() != null && stopDetails.getPlatform().getName() != null) {
                    stop.setPlatform(
                            new MarkerStopPlatform(stopDetails.getPlatform().getName(), stopRef, (int) stopDetails.getPlatform().getPercentage())
                    );
                }

                this.stops.add(stop);
            }
        }

        if (journeyDetails.getVehicle() != null) {
            this.vehicleId = journeyDetails.getVehicle().getId();
            this.vehicleNumber = journeyDetails.getVehicle().getNumber();
            this.vehicleDesignation = journeyDetails.getVehicle().getDesignation();
            this.vehicleTcId = journeyDetails.getVehicle().getTcId();
            this.vehicleTypeStr = journeyDetails.getVehicle().getType();
            this.vehicleAirConditioning = journeyDetails.getVehicle().getAirConditioning();
            this.vehicleUsbPorts = journeyDetails.getVehicle().isUsbPorts();
        }

        this.detailsLoaded = true;
        this.lastUpdatedAt = Time.now();
    }

    // ==================== GETTERS ====================
    public VehicleType getMarkerType() {
        return vehicleType;
    }

    public String getId() {
        return id;
    }

    public int getLineId() {
        return lineId;
    }

    public String getLineNumber() {
        return lineNumber;
    }

    public String getNetworkRef() {
        return networkRef;
    }

    public int getNetworkId() {
        return networkId;
    }

    public String getNetworkName() {
        return networkName;
    }

    public String getFillColor() {
        return fillColor;
    }

    public String getTextColor() {
        return textColor;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public float getBearing() {
        return bearing;
    }

    public JourneyTrackingType getPositionType() {
        return positionType;
    }

    public JourneyOccupancy getOccupancy() {
        return occupancy;
    }

    public JourneyAccessibilityFlags getWheelchairAccessibility() {
        return wheelchairAccessibility;
    }

    public JourneyAccessibilityFlags getBikeAccessibility() {
        return bikeAccessibility;
    }

    public String getDestination() {
        return destination;
    }

    public String getPathRef() {
        return pathRef;
    }

    public List<MarkerStop> getStops() {
        return stops != null ? stops : new ArrayList<>();
    }

    @Nullable
    public MarkerStop getNextStop() {
        List<MarkerStop> currentStops = getStops();
        if (currentStops != null && !currentStops.isEmpty()) {
            return currentStops.get(0);
        }
        return null;
    }

    public int getRemainingStopsCount() {
        List<MarkerStop> currentStops = getStops();
        return currentStops != null ? currentStops.size() : 0;
    }

    public boolean isAtStop() {
        return atStop;
    }

    public float getDistanceTraveled() {
        return distanceTraveled;
    }

    public Object getMarkerDataRoute() {
        return markerDataRoute;
    }

    public boolean isFollowed() {
        return isFollowed;
    }

    public boolean isDetailsLoaded() {
        return detailsLoaded;
    }

    public Time getCreatedAt() {
        return createdAt;
    }

    public Time getLastUpdatedAt() {
        return lastUpdatedAt;
    }

    public List<SpottedMarkerUnit> getUnits() {
        return units != null ? units : new ArrayList<>();
    }

    public List<String> getCoupledUnits() {
        return coupledUnits != null ? coupledUnits : new ArrayList<>();
    }

    public String getVehicleId() {
        return vehicleId;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public String getVehicleDesignation() {
        return vehicleDesignation;
    }

    public String getVehicleTcId() {
        return vehicleTcId;
    }

    public String getVehicleTypeStr() {
        return vehicleTypeStr;
    }

    public String getVehicleAirConditioning() {
        return vehicleAirConditioning;
    }

    public boolean isVehicleUsbPorts() {
        return vehicleUsbPorts;
    }

    public URI getNetworkLogoHref() {
        return networkLogoHref;
    }

    // ==================== SETTERS ====================
    public void setMarkerType(VehicleType vehicleType) {
        this.vehicleType = vehicleType;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setLineId(int lineId) {
        this.lineId = lineId;
    }

    public void setLineNumber(String lineNumber) {
        this.lineNumber = lineNumber;
    }

    public void setNetworkRef(String networkRef) {
        this.networkRef = networkRef;
    }

    public void setNetworkId(int networkId) {
        this.networkId = networkId;
    }

    public void setFillColor(String fillColor) {
        this.fillColor = fillColor;
    }

    public void setTextColor(String textColor) {
        this.textColor = textColor;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
        this.lastUpdatedAt = Time.now();
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
        this.lastUpdatedAt = Time.now();
    }

    public void setBearing(float bearing) {
        this.bearing = bearing;
        this.lastUpdatedAt = Time.now();
    }

    public void setPositionType(JourneyTrackingType positionType) {
        this.positionType = positionType;
    }

    public void updatePosition(double newLatitude, double newLongitude, float newBearing) {
        this.latitude = newLatitude;
        this.longitude = newLongitude;
        this.bearing = newBearing;
        this.lastUpdatedAt = Time.now();
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public void setPathRef(String pathRef) {
        this.pathRef = pathRef;
    }

    public void setStops(List<MarkerStop> stops) {
        this.stops = stops;
        this.detailsLoaded = (stops != null && !stops.isEmpty());
    }

    public void setMarkerDataRoute(Object markerDataRoute) {
        this.markerDataRoute = markerDataRoute;
    }

    public void setFollowed(boolean followed) {
        isFollowed = followed;
    }

    public void setCreatedAt(Time createdAt) {
        this.createdAt = createdAt;
    }

    public void setLastUpdatedAt(Time lastUpdatedAt) {
        this.lastUpdatedAt = lastUpdatedAt;
    }

    public void setDetailsLoaded(boolean detailsLoaded) {
        this.detailsLoaded = detailsLoaded;
    }

    public void setUnits(List<SpottedMarkerUnit> units) {
        this.units = units != null ? units : new ArrayList<>();
    }

    public void setCoupledUnits(List<String> coupledUnits) {
        this.coupledUnits = coupledUnits != null ? coupledUnits : new ArrayList<>();
    }

    // ==================== MÉTHODES D'ÉTAT & UTILITAIRES ====================
    public boolean isTrain() {
        return vehicleType == VehicleType.TRAIN;
    }

    public boolean isVehicle() {
        return vehicleType == VehicleType.BUS_TRAM;
    }

    public boolean isUM() {
        return (units != null && units.size() > 1) || (coupledUnits != null && !coupledUnits.isEmpty());
    }

    @NonNull
    @Override
    public String toString() {
        return "MarkerStandardized{" +
                "id='" + id + '\'' +
                ", vehicleType=" + vehicleType +
                ", lineNumber='" + lineNumber + '\'' +
                ", latitude=" + latitude +
                ", longitude=" + longitude +
                ", bearing=" + bearing +
                ", fillColor='" + fillColor + '\'' +
                ", textColor='" + textColor + '\'' +
                ", destination='" + destination + '\'' +
                ", isFollowed=" + isFollowed +
                ", createdAt=" + createdAt +
                ", lastUpdatedAt=" + lastUpdatedAt +
                ", detailsLoaded=" + detailsLoaded +
                ", isUm=" + isUM() +
                '}';
    }
}
