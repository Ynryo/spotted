package fr.ynryo.spotted.apiResponsesPOJO.markers;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

import fr.ynryo.spotted.genericMarkerDatas.JourneyTrackingType;

public class SpottedMarkerPosition {
    @SerializedName("latitude")
    private double latitude;
    @SerializedName("longitude")
    private double longitude;
    @SerializedName("bearing")
    private float bearing;
    @SerializedName("atStop")
    private boolean atStop;
    @SerializedName("distanceTraveled")
    private float distanceTraveled;
    @SerializedName("type")
    private JourneyTrackingType type;
    @SerializedName("recordedAt")
    private String recordedAt;

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public float getBearing() {
        return bearing;
    }

    public boolean isAtStop() {
        return atStop;
    }

    public float getDistanceTraveled() {
        return distanceTraveled;
    }

    public JourneyTrackingType getType() {
        return type;
    }

    public String getRecordedAt() {
        return recordedAt;
    }

    @NonNull
    @Override
    public String toString() {
        return "SpottedMarkerPosition{" +
                "latitude=" + latitude +
                ", longitude=" + longitude +
                ", bearing=" + bearing +
                ", atStop=" + atStop +
                ", distanceTraveled=" + distanceTraveled +
                ", type=" + type +
                ", recordedAt='" + recordedAt + '\'' +
                '}';
    }
}
