package fr.ynryo.spotted.genericMarkerDatas;

import android.graphics.Color;

import com.google.gson.annotations.SerializedName;

import fr.ynryo.spotted.R;

public enum JourneyTrackingType {
    @SerializedName("GPS")
    GPS("GPS", "#2EA235", R.drawable.icon_satellite),
    @SerializedName("COMPUTED")
    COMPUTED("Calculé", "#FC9403", R.drawable.icon_track_changes),
    @SerializedName(value = "THEORETICAL", alternate = {"THEORICAL"})
    THEORETICAL("Théorique", "#D10E00", R.drawable.icon_nest_clock_farsight_analog),
    @SerializedName("UNKNOWN")
    UNKNOWN("Non défini", "#D10E00", R.drawable.icon_no_sensors);

    private final String label;
    private final String colorHex;
    private final int iconRessouce;

    JourneyTrackingType(String label, String colorHex, int iconRessouce) {
        this.label = label;
        this.colorHex = colorHex;
        this.iconRessouce = iconRessouce;
    }

    public String getLabel() {
        return label;
    }

    public int getColor() {
        return Color.parseColor(colorHex);
    }

    public int getIconRessouce() {
        return iconRessouce;
    }
}