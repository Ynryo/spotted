package fr.ynryo.spotted.managers;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.location.Location;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.tasks.CancellationTokenSource;

import java.util.function.Consumer;

import fr.ynryo.spotted.BuildConfig;
import fr.ynryo.spotted.MainActivity;
import fr.ynryo.spotted.genericMarkerDatas.MarkerStandardized;
import fr.ynryo.spotted.managers.fetchers.SpottedMockData;

/**
 * Manager dédié à la gestion de la carte Google Maps, de sa configuration et des mouvements de caméra.
 *
 * @author Ynryo
 */
public class MapManager implements OnMapReadyCallback {
    private static final String TAG = "MapManager";
    public static final float DEFAULT_ZOOM = 6f;
    public static final LatLng FRANCE = new LatLng(46.603354, 1.888334);

    private final MainActivity context;
    private final FusedLocationProviderClient fusedLocationClient;

    private GoogleMap googleMap;
    private boolean isMapReady = false;
    private OnMapReadyListener onMapReadyListener;
    private int currentBottomPadding = 0;

    public interface OnMapReadyListener {
        void onMapConfigured(@NonNull GoogleMap googleMap);
    }

    public MapManager(@NonNull MainActivity context, SupportMapFragment mapFragment) {
        this.context = context;
        this.fusedLocationClient = LocationServices.getFusedLocationProviderClient(context);

        if (mapFragment != null) mapFragment.getMapAsync(this);
    }

    public void setOnMapReadyListener(OnMapReadyListener listener) {
        this.onMapReadyListener = listener;
        if (isMapReady && googleMap != null && onMapReadyListener != null) {
            onMapReadyListener.onMapConfigured(googleMap);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        this.googleMap = googleMap;
        this.isMapReady = true;
        configureMap();
        if (onMapReadyListener != null) onMapReadyListener.onMapConfigured(googleMap);
    }

    @SuppressLint("PotentialBehaviorOverride")
    private void configureMap() {
        if (googleMap == null) return;

        googleMap.setMapType(this.getMapType());
        googleMap.setBuildingsEnabled(true);

        CameraPosition savedPosition = context.getSaveManager() != null ? context.getSaveManager().loadCameraPosition() : null;
        if (savedPosition != null) {
            googleMap.moveCamera(CameraUpdateFactory.newCameraPosition(savedPosition));
        } else {
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(FRANCE, DEFAULT_ZOOM));
        }

        // Configuration des UI settings
        googleMap.getUiSettings().setMyLocationButtonEnabled(false);
        googleMap.getUiSettings().setCompassEnabled(false);
        googleMap.getUiSettings().setMapToolbarEnabled(false);

        // Configuration des listeners vers MainActivity
        googleMap.setOnCameraIdleListener(context);
        googleMap.setOnMarkerClickListener(context);
        googleMap.setOnMapClickListener(context);
        googleMap.setOnCameraMoveListener(context);
        googleMap.setOnCameraMoveStartedListener(context);

        // Activation de la couche de localisation si permise
        if (hasLocationPermission()) enableMyLocationLayer();
        if (currentBottomPadding > 0) googleMap.setPadding(0, 0, 0, currentBottomPadding);
    }

    public void setBottomPadding(int bottomPaddingPx) {
        setBottomPadding(bottomPaddingPx, true);
    }

    public void setBottomPadding(int bottomPaddingPx, boolean animate) {
        int clamped = Math.max(0, bottomPaddingPx);
        if (googleMap == null) {
            this.currentBottomPadding = clamped;
            return;
        }
        if (Math.abs(clamped - this.currentBottomPadding) <= 2) return;
        LatLng currentTarget = googleMap.getCameraPosition().target;
        this.currentBottomPadding = clamped;
        googleMap.setPadding(0, 0, 0, clamped);
        if (animate) googleMap.animateCamera(CameraUpdateFactory.newLatLng(currentTarget), 250, null);
        else googleMap.moveCamera(CameraUpdateFactory.newLatLng(currentTarget));
    }

    public boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    public void enableMyLocationLayer() {
        if (googleMap == null) return;
        try {
            if (hasLocationPermission()) googleMap.setMyLocationEnabled(true);
        } catch (SecurityException e) {
            Log.e(TAG, "SecurityException enableMyLocationLayer: " + e.getMessage());
        }
    }

    public void getGPSPosition(@NonNull Consumer<Location> callback) {
        if (!hasLocationPermission()) {
            callback.accept(null);
            return;
        }

        try {
            // 1 : cache de la position
            fusedLocationClient.getLastLocation().addOnSuccessListener(context, location -> {
                if (location != null) {
                    callback.accept(location);
                } else {
                    // 2 : cache vide, on demande la position actuelle
                    CancellationTokenSource cts = new CancellationTokenSource();
                    fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.getToken()).addOnSuccessListener(context, callback::accept).addOnFailureListener(e -> {
                        Log.e(TAG, "Erreur getCurrentLocation: " + e.getMessage());
                        callback.accept(null);
                    });
                }
            }).addOnFailureListener(e -> {
                Log.e(TAG, "Erreur getLastLocation: " + e.getMessage());
                callback.accept(null);
            });
        } catch (SecurityException e) {
            Log.e(TAG, "SecurityException getGPSPosition: " + e.getMessage());
            callback.accept(null);
        }
    }

    public int getMapType() {
        if (context.getSaveManager() == null) return GoogleMap.MAP_TYPE_NORMAL;
        int type = context.getSaveManager().loadMapType();
        return type == GoogleMap.MAP_TYPE_NONE ? GoogleMap.MAP_TYPE_NORMAL : type;
    }

    public void initCameraPosition(@Nullable Runnable onAnimationFinished) {
        if (googleMap == null) {
            if (onAnimationFinished != null) onAnimationFinished.run();
            return;
        }

        if (BuildConfig.DEBUG && SpottedMockData.MOCK_UM_ENABLED) {
            animateCamera(SpottedMockData.MOCK_CENTER, 15f, 0f, 0f, 1000, new GoogleMap.CancelableCallback() {
                @Override
                public void onFinish() {
                    if (onAnimationFinished != null) onAnimationFinished.run();
                }

                @Override
                public void onCancel() {
                    if (onAnimationFinished != null) onAnimationFinished.run();
                }
            });
            return;
        }

        getGPSPosition(location -> {
            if (location != null) {
                Log.d(TAG, "Position GPS trouvée au lancement : " + location.getLatitude() + ", " + location.getLongitude());
                LatLng userLocation = new LatLng(location.getLatitude(), location.getLongitude());
                animateCamera(userLocation, 15f, 0f, 0f, 1000, new GoogleMap.CancelableCallback() {
                    @Override
                    public void onFinish() {
                        if (onAnimationFinished != null) onAnimationFinished.run();
                    }

                    @Override
                    public void onCancel() {
                        if (onAnimationFinished != null) onAnimationFinished.run();
                    }
                });
            } else {
                fallbackToSavedPosition(onAnimationFinished);
            }
        });
    }

    private void fallbackToSavedPosition(@Nullable Runnable onAnimationFinished) {
        if (googleMap == null || context.getSaveManager() == null) {
            if (onAnimationFinished != null) onAnimationFinished.run();
            return;
        }
        CameraPosition savedPosition = context.getSaveManager().loadCameraPosition();
        if (savedPosition != null) {
            Log.d(TAG, "Restauration de la CameraPosition sauvegardée");
            googleMap.animateCamera(CameraUpdateFactory.newCameraPosition(savedPosition), 1000, new GoogleMap.CancelableCallback() {
                @Override
                public void onFinish() {
                    if (onAnimationFinished != null) onAnimationFinished.run();
                }

                @Override
                public void onCancel() {
                    if (onAnimationFinished != null) onAnimationFinished.run();
                }
            });
        } else {
            if (onAnimationFinished != null) onAnimationFinished.run();
        }
    }

    public void saveCurrentPosition() {
        if (googleMap != null && context.getSaveManager() != null)
            context.getSaveManager().saveCameraPosition(googleMap.getCameraPosition());
    }

    public void centerOnUserLocation() {
        if (googleMap == null) return;

        getGPSPosition(location -> {
            if (location != null) {
                Log.d(TAG, "Position utilisateur trouvée: " + location.getLatitude() + ", " + location.getLongitude());
                LatLng userLocation = new LatLng(location.getLatitude(), location.getLongitude());
                animateCamera(userLocation, 15f, 0f, 0f, 1000);
            } else {
                Log.d(TAG, "Impossible de récupérer la position utilisateur pour le centrage");
            }
        });
    }

    public void centerOnMarker(@NonNull MarkerStandardized markerStandardized, boolean isTilted, boolean isRotated) {
        if (googleMap == null) return;
        float bearing = markerStandardized.getBearing();
        LatLng target = new LatLng(markerStandardized.getLatitude(), markerStandardized.getLongitude());
        animateCamera(target, 17f, isTilted ? 75f : 0f, isRotated ? bearing : 0f, 2000);
    }

    public void centerOnMarker(@NonNull String markerId, boolean isTilted, boolean isRotated) {
        if (context.getMarkerArtist() == null) return;
        Marker marker = context.getMarkerArtist().getActiveMarkers().get(markerId);
        if (marker == null) return;
        MarkerStandardized markerStandardized = (MarkerStandardized) marker.getTag();
        if (markerStandardized == null) return;

        centerOnMarker(markerStandardized, isTilted, isRotated);
    }

    public void animateCamera(@NonNull LatLng target, float zoom, float tilt, float bearing, int durationMs) {
        animateCamera(target, zoom, tilt, bearing, durationMs, null);
    }

    public void animateCamera(@NonNull LatLng target, float zoom, float tilt, float bearing, int durationMs, @Nullable GoogleMap.CancelableCallback callback) {
        if (googleMap == null) return;
        googleMap.animateCamera(CameraUpdateFactory.newCameraPosition(
                new CameraPosition.Builder()
                        .target(target)
                        .bearing(bearing)
                        .tilt(tilt)
                        .zoom(zoom)
                        .build()
        ), durationMs, callback);
    }

    public void changeMapStyle() {
        if (googleMap == null) return;

        if (googleMap.getMapType() == GoogleMap.MAP_TYPE_HYBRID) {
            googleMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
            context.getSaveManager().saveMapType(GoogleMap.MAP_TYPE_NORMAL);
        } else {
            googleMap.setMapType(GoogleMap.MAP_TYPE_HYBRID);
            context.getSaveManager().saveMapType(GoogleMap.MAP_TYPE_HYBRID);
        }
    }

    public void resetToNorth() {
        if (googleMap == null) return;
        CameraPosition oldPos = googleMap.getCameraPosition();
        CameraPosition newPos = CameraPosition.builder(oldPos).bearing(0).build();
        googleMap.animateCamera(CameraUpdateFactory.newCameraPosition(newPos));
    }

    public GoogleMap getGoogleMap() {
        return googleMap;
    }

    public boolean isMapReady() {
        return isMapReady;
    }
}
