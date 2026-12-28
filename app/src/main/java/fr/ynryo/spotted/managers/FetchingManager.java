package fr.ynryo.spotted.managers;

import com.google.android.gms.maps.model.LatLngBounds;

import java.util.List;

import fr.ynryo.spotted.MainActivity;
import fr.ynryo.spotted.apiResponsesPOJO.network.SpottedNetworkData;
import fr.ynryo.spotted.apiResponsesPOJO.region.SpottedRegionData;
import fr.ynryo.spotted.apiResponsesPOJO.version.YnryoVersionResponse;
import fr.ynryo.spotted.genericMarkerDatas.MarkerStandardized;
import fr.ynryo.spotted.managers.fetchers.SpottedFetcher;
import fr.ynryo.spotted.managers.fetchers.YnryoFetcher;

/**
 * Classe gérant les requêtes et réponses de l'API et les conversions avec MarkerStandardized
 * <p>
 * Author: Ynryo
 */
public class FetchingManager {
    private static final String TAG = "FetchingManager";
    private final MainActivity context;
    private final SpottedFetcher spottedFetcher;
    private final YnryoFetcher ynryoFetcher;

    public FetchingManager(MainActivity context) {
        this.context = context;
        this.spottedFetcher = new SpottedFetcher();
        this.ynryoFetcher = new YnryoFetcher();
    }

    // ==================== LISTENERS ====================
    public interface OnMarkersListener {
        void onResponseMarkersListener(List<MarkerStandardized> markerStandardizedList);

        void onErrorMarkersListener(String error);
    }

    public interface OnVehicleDetailsListener {
        void onResponseVehicleDetailsListener(MarkerStandardized markerStandardized);

        void onErrorVehicleDetailsListener(String error);
    }

    public interface OnNetworkListener {
        void onResponseNetworkListener(List<SpottedNetworkData> data);

        void onErrorNetworkListener(String error);
    }

    public interface OnRegionsListener {
        void onResponseRegionsListener(List<SpottedRegionData> regions);

        void onErrorRegionsListener(String error);
    }

    public interface OnVersionListener {
        void onResponseVersionListener(YnryoVersionResponse version);

        void onErrorVersionListener(String error);
    }

    public interface OnVehicleAliveListener {
        void onResponseVehicleAliveListener(boolean isAlive);

        void onErrorVehicleAliveListener(String error);
    }

    // ==================== FETCH MARKERS (PRINCIPAL) ====================
    public void fetchMarkers(OnMarkersListener listener) {
        fetchMarkers(null, listener);
    }

    public void fetchMarkers(String lineId, OnMarkersListener listener) {
        if (context.getMap() == null) {
            if (listener != null) listener.onErrorMarkersListener("Map is not ready");
            return;
        }
        try {
            LatLngBounds bounds = context.getMap().getProjection().getVisibleRegion().latLngBounds;
            spottedFetcher.fetchMarkers(bounds, listener);
        } catch (Exception e) {
            if (listener != null) listener.onErrorMarkersListener(e.getMessage());
        }
    }

    // ==================== FETCH VEHICLE DETAILS ====================
    public void fetchVehicleStopsInfo(MarkerStandardized markerStandardized, OnVehicleDetailsListener listener) {
        spottedFetcher.fetchVehicleStopsInfo(markerStandardized, listener);
    }

    // ==================== FETCH NETWORKS ====================
    public void fetchNetworks(OnNetworkListener listener) {
        spottedFetcher.fetchNetworks(listener);
    }

    // ==================== FETCH REGIONS ====================
    public void fetchRegions(OnRegionsListener listener) {
        spottedFetcher.fetchRegions(listener);
    }

    // ==================== FETCH VERSION ====================
    public void fetchLatestVersion(OnVersionListener listener) {
        ynryoFetcher.fetchLatestVersion(listener);
    }

    // ==================== FETCH IS ALIVE VERSION ====================
    public void fetchVehicleAlive(String vehicleId, OnVehicleAliveListener listener) {
        spottedFetcher.fetchVehicleAlive(vehicleId, listener);
    }
}