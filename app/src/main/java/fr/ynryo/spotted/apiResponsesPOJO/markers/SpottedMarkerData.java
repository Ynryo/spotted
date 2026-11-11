package fr.ynryo.spotted.apiResponsesPOJO.markers;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

import java.util.List;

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

    @SerializedName("units")
    private List<SpottedMarkerUnit> units;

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
        if (fillColor != null && !fillColor.isEmpty()) {
            return fillColor;
        }
        if (units != null && !units.isEmpty() && units.get(0).getFillColor() != null) {
            return units.get(0).getFillColor();
        }
        return "#424242";
    }

    public String getColor() {
        if (color != null && !color.isEmpty()) {
            return color;
        }
        if (units != null && !units.isEmpty() && units.get(0).getColor() != null) {
            return units.get(0).getColor();
        }
        return "#FFFFFF";
    }

    public List<SpottedMarkerUnit> getUnits() {
        return units;
    }

    public boolean isUm() {
        return units != null && units.size() > 1;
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
                ", units=" + units +
                '}';
    }
}
