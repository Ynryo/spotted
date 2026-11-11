package fr.ynryo.spotted.apiResponsesPOJO.markers;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

public class SpottedMarkerUnit {
    @SerializedName("id")
    private String id;

    @SerializedName("lineNumber")
    private String lineNumber;

    @SerializedName("color")
    private String color;

    @SerializedName("fillColor")
    private String fillColor;

    public String getId() {
        return id;
    }

    public String getLineNumber() {
        return lineNumber;
    }

    public String getColor() {
        return color;
    }

    public String getFillColor() {
        return fillColor;
    }

    @NonNull
    @Override
    public String toString() {
        return "SpottedMarkerUnit{" +
                "id='" + id + '\'' +
                ", lineNumber='" + lineNumber + '\'' +
                ", color='" + color + '\'' +
                ", fillColor='" + fillColor + '\'' +
                '}';
    }
}
