package fr.ynryo.spotted.genericMarkerDatas;

import android.graphics.Color;

import com.google.gson.annotations.SerializedName;

import fr.ynryo.spotted.R;

public enum JourneyOccupancy {
    @SerializedName("LOW")
    LOW("Accessible", "#2EA235", R.drawable.ic_low_occupancy),
    @SerializedName("MEDIUM")
    MEDIUM("Non accessible", "#D10E00", R.drawable.ic_medium_occupancy),
    @SerializedName("HIGH")
    HIGH("Non accessible", "#D10E00", R.drawable.ic_high_occupancy),
    @SerializedName("UNKNOWN")
    UNKNOWN("Non défini", "#595959", R.drawable.ic_unknown);

    private final String label;
    private final String colorHex;
    private final int iconRessource;

    JourneyOccupancy(String label, String colorHex, int iconRessource) {
        this.label = label;
        this.colorHex = colorHex;
        this.iconRessource = iconRessource;
    }

    public String getLabel() {
        return label;
    }

    public int getColor() {
        return Color.parseColor(colorHex);
    }

    public int getIconRessource() {
        return iconRessource;
    }
}