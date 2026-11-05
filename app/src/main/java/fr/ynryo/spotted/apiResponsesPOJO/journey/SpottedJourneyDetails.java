package fr.ynryo.spotted.apiResponsesPOJO.journey;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

import java.util.List;

import fr.ynryo.spotted.apiResponsesPOJO.lines.SpottedLineDetails;
import fr.ynryo.spotted.apiResponsesPOJO.markers.SpottedMarkerPosition;
import fr.ynryo.spotted.apiResponsesPOJO.network.SpottedNetworkData;
import fr.ynryo.spotted.apiResponsesPOJO.path.SpottedPathResponse;
import fr.ynryo.spotted.apiResponsesPOJO.vehicle.SpottedVehicleData;
import fr.ynryo.spotted.genericMarkerDatas.JourneyAccessibilityFlags;
import fr.ynryo.spotted.genericMarkerDatas.JourneyOccupancy;

public class SpottedJourneyDetails {
    @SerializedName("id")
    private String id;

    @SerializedName("line")
    private SpottedLineDetails line;

    @SerializedName("destination")
    private String destination;

    @SerializedName("coupledUnits")
    private List<String> coupledUnits;

    @SerializedName("serviceDate")
    private String serviceDate;

    @SerializedName("occupancy")
    private JourneyOccupancy occupancy;

    @SerializedName("wheelchairAccessibility")
    private JourneyAccessibilityFlags wheelchairAccessibility;

    @SerializedName("bikeAccessibility")
    private JourneyAccessibilityFlags bikeAccessibility;

    @SerializedName("stops")
    private List<SpottedStopDetails> stops;

    @SerializedName("position")
    private SpottedMarkerPosition position;

    @SerializedName("network")
    private SpottedNetworkData network;

    @SerializedName("vehicle")
    private SpottedVehicleData vehicle;

    @SerializedName("path")
    private SpottedPathResponse path;

    @SerializedName("updatedAt")
    private String updatedAt;

    public String getId() {
        return id;
    }

    public SpottedLineDetails getLine() {
        return line;
    }

    public String getDestination() {
        return destination;
    }

    public List<String> getCoupledUnits() {
        return coupledUnits;
    }

    public String getServiceDate() {
        return serviceDate;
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

    public List<SpottedStopDetails> getStops() {
        return stops;
    }

    public SpottedMarkerPosition getPosition() {
        return position;
    }

    public SpottedNetworkData getNetwork() {
        return network;
    }

    public SpottedVehicleData getVehicle() {
        return vehicle;
    }

    public SpottedPathResponse getPath() {
        return path;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    @NonNull
    @Override
    public String toString() {
        return "SpottedJourneyDetails{" +
                "id='" + id + '\'' +
                ", line=" + line +
                ", destination='" + destination + '\'' +
                ", coupledUnits=" + coupledUnits +
                ", serviceDate='" + serviceDate + '\'' +
                ", occupancy=" + occupancy +
                ", wheelchairAccessibility=" + wheelchairAccessibility +
                ", bikeAccessibility=" + bikeAccessibility +
                ", stops=" + stops +
                ", position=" + position +
                ", network=" + network +
                ", vehicle=" + vehicle +
                ", path=" + path +
                ", updatedAt='" + updatedAt + '\'' +
                '}';
    }
}
