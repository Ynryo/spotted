package fr.ynryo.spotted.genericMarkerDatas;

import com.google.gson.annotations.SerializedName;

public enum StopPositionType {
    @SerializedName("GPS")
    GPS,

    @SerializedName("COMPUTED")
    COMPUTED,

    @SerializedName(value = "THEORICAL", alternate = {"THEORETICAL"})
    THEORICAL
}
