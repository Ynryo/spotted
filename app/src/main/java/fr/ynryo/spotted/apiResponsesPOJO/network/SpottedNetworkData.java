package fr.ynryo.spotted.apiResponsesPOJO.network;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

import java.net.URI;
import java.util.List;

import fr.ynryo.spotted.apiResponsesPOJO.path.SpottedPathPoint;

public class SpottedNetworkData {
    @SerializedName("id")
    private int id;
    @SerializedName("ref")
    private String ref;
    @SerializedName("name")
    private String name;
    @SerializedName("regionId")
    private int regionId;
    @SerializedName("authority")
    private String authority;
    @SerializedName("countryCode")
    private String countryCode;
    @SerializedName("logoHref")
    private URI logoHref;
    @SerializedName("color")
    private String color;
    @SerializedName("textColor")
    private String textColor;
    @SerializedName("hasVehiclesFeature")
    private boolean hasVehiclesFeature;
    @SerializedName("embedMapCenter")
    private List<Double> embedMapCenter;

    public int getId() {
        return id;
    }

    public String getRef() {
        return ref;
    }

    public String getName() {
        return name;
    }

    public int getRegionId() {
        return regionId;
    }

    public String getAuthority() {
        return authority;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public URI getLogoHref() {
        return logoHref;
    }

    public String getColor() {
        return color;
    }

    public String getTextColor() {
        return textColor;
    }

    public boolean getHasVehiclesFeature() {
        return hasVehiclesFeature;
    }

    public List<Double> getEmbedMapCenter() {
        return embedMapCenter;
    }

    @NonNull
    @Override
    public String toString() {
        return "SpottedNetworkData{" +
                "id=" + id +
                ", ref='" + ref + '\'' +
                ", name='" + name + '\'' +
                ", regionId=" + regionId +
                ", authority='" + authority + '\'' +
                ", countryCode='" + countryCode + '\'' +
                ", logoHref=" + logoHref +
                ", color='" + color + '\'' +
                ", textColor='" + textColor + '\'' +
                ", hasVehiclesFeature=" + hasVehiclesFeature +
                ", embedMapCenter=" + embedMapCenter +
                '}';
    }
}
