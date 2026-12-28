package fr.ynryo.spotted.apiResponsesPOJO.vehicle;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

public class SpottedVehicleData {
    @SerializedName("id")
    private String id;
    @SerializedName("number")
    private String number;
    @SerializedName("designation")
    private String designation;
    @SerializedName("tcId")
    private String tcId;
    @SerializedName("type")
    private String type;
    @SerializedName("airConditioning")
    private String airConditioning;
    @SerializedName("usbPorts")
    private boolean usbPorts;

    public String getId() {
        return id;
    }

    public String getNumber() {
        return number;
    }

    public String getDesignation() {
        return designation;
    }

    public String getTcId() {
        return tcId;
    }

    public String getType() {
        return type;
    }

    public String getAirConditioning() {
        return airConditioning;
    }

    public boolean isUsbPorts() {
        return usbPorts;
    }

    @NonNull
    @Override
    public String toString() {
        return "SpottedVehicleData{" +
                "id='" + id + '\'' +
                ", number='" + number + '\'' +
                ", designation='" + designation + '\'' +
                ", tcId='" + tcId + '\'' +
                ", type='" + type + '\'' +
                ", airConditioning='" + airConditioning + '\'' +
                ", usbPorts=" + usbPorts +
                '}';
    }
}
