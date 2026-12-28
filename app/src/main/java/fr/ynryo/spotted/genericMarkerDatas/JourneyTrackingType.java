package fr.ynryo.spotted.genericMarkerDatas;

import android.graphics.Color;

import com.google.gson.annotations.SerializedName;

import fr.ynryo.spotted.R;

public enum JourneyTrackingType {
    @SerializedName("GPS")
    GPS("GPS", "#2EA235", R.drawable.icon_satellite),
    @SerializedName(value = "ESTIMATED", alternate = {"COMPUTED"})
    COMPUTED("Calculée", "#FC9D03", R.drawable.icon_track_changes),
    @SerializedName(value = "THEORETICAL", alternate = {"THEORICAL"})
    THEORETICAL("Théorique", "#D10E00", R.drawable.icon_nest_clock_farsight_analog),
    @SerializedName("UNKNOWN")
    UNKNOWN("Non défini", "#595959", R.drawable.icon_no_sensors);

    private final String label;
    private final String colorHex;
    private final int iconRessource;

    JourneyTrackingType(String label, String colorHex, int iconRessource) {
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
