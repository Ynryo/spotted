package fr.ynryo.spotted.apiResponsesPOJO.lines;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

public class SpottedLineDetails {
    @SerializedName("id")
    private int id;
    @SerializedName("lineRef")
    private String lineRef;
    @SerializedName("lineNumber")
    private String lineNumber;
    @SerializedName("networkId")
    private int networkId;
    @SerializedName("color")
    private String color;
    @SerializedName("textColor")
    private String textColor;

    public int getId() {
        return id;
    }

    public String getLineRef() {
        return lineRef;
    }

    public String getLineNumber() {
        return lineNumber;
    }

    public int getNetworkId() {
        return networkId;
    }

    public String getColor() {
        return color;
    }

    public String getTextColor() {
        return textColor;
    }

    @NonNull
    @Override
    public String toString() {
        return "SpottedLineDetails{" +
                "id=" + id +
                ", lineRef='" + lineRef + '\'' +
                ", lineNumber='" + lineNumber + '\'' +
                ", networkId=" + networkId +
                ", color='" + color + '\'' +
                ", textColor='" + textColor + '\'' +
                '}';
    }
}