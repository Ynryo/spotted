package fr.ynryo.spotted.apiResponsesPOJO.markers;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

import fr.ynryo.spotted.apiResponsesPOJO.vehicle.SpottedVehicleData;

public class SpottedMarkerData {
    @SerializedName("id")
    private String id;

    @SerializedName(value = "lineNumber", alternate = {"lineId"})
    private String lineNumber;

    @SerializedName("vehicleNumber")
    private String vehicleNumber;

    @SerializedName("fillColor")
    private String fillColor;

    @SerializedName("color")
    private String color;

    @SerializedName("position")
    private SpottedMarkerPosition position;

    @SerializedName("vehicle")
    private SpottedVehicleData vehicle;

    public String getId() {
        return id;
    }

    public String getLineNumber() {
        return lineNumber;
    }

    public String getLineId() {
        return lineNumber;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public SpottedMarkerPosition getPosition() {
        return position;
    }

    public String getFillColor() {
        return fillColor;
    }

    public String getColor() {
        return color;
    }

    public SpottedVehicleData getVehicle() {
        return vehicle;
    }

    public String getNetworkRef() {
        if (id == null) return "";
        if (id.contains("::")) {
            return id.split("::")[0];
        }
        if (id.contains(":")) {
            return id.split(":")[0];
        }
        return id;
    }

    @NonNull
    @Override
    public String toString() {
        return "SpottedMarkerData{" +
                "id='" + id + '\'' +
                ", lineNumber='" + lineNumber + '\'' +
                ", vehicleNumber='" + vehicleNumber + '\'' +
                ", position=" + position +
                ", fillColor='" + fillColor + '\'' +
                ", color='" + color + '\'' +
                ", vehicle=" + vehicle +
                '}';
    }
}
