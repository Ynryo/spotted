package fr.ynryo.spotted.genericMarkerDatas;

import android.graphics.Color;

import com.google.gson.annotations.SerializedName;

import fr.ynryo.spotted.R;

public enum JourneyAccessibilityFlags {
    @SerializedName("ACCESSIBLE")
    ACCESSIBLE("Accessible", "#2EA235", R.drawable.ic_wheelchair_accessible, R.drawable.ic_bike_accessible),
    @SerializedName("NON_ACCESSIBLE")
    NON_ACCESSIBLE("Non accessible", "#D10E00", R.drawable.ic_wheelchair_not_accessible, R.drawable.ic_bike_not_accessible),
    @SerializedName("UNKNOWN")
    UNKNOWN("Non défini", "#595959", R.drawable.ic_unknown, R.drawable.ic_unknown);

    public enum Target {
        WHEELCHAIR, BIKE
    }

    private final String label;
    private final String colorHex;
    private final int wheelChairIconRessource;
    private final int bikeIconRessource;

    JourneyAccessibilityFlags(String label, String colorHex, int wheelChairIconRessource, int bikeIconRessource) {
        this.label = label;
        this.colorHex = colorHex;
        this.wheelChairIconRessource = wheelChairIconRessource;
        this.bikeIconRessource = bikeIconRessource;
    }

    public String getLabel() {
        return label;
    }

    public String getShortLabel(Target target) {
        return target == Target.WHEELCHAIR ? "PMR" : "Vélos";
    }

    public String getShortStatusLabel() {
        if (this == ACCESSIBLE) return "Oui";
        if (this == NON_ACCESSIBLE) return "Non";
        return label;
    }

    public int getColor() {
        return Color.parseColor(colorHex);
    }

    public int getIconRessource(Target target) {
        return target == Target.WHEELCHAIR ? wheelChairIconRessource : bikeIconRessource;
    }
}