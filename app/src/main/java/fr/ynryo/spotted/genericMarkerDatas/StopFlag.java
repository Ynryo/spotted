package fr.ynryo.spotted.genericMarkerDatas;

import com.google.gson.annotations.SerializedName;

public enum StopFlag {
    @SerializedName(value = "NO_DROP_OFF", alternate = {"NO_DROPOFF"})
    NO_DROP_OFF,

    @SerializedName("NO_PICKUP")
    NO_PICKUP,

    @SerializedName("BOTH")
    BOTH;
}