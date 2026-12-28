package fr.ynryo.spotted;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.graphics.ColorUtils;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetBehavior;

import java.lang.ref.WeakReference;
import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import fr.ynryo.spotted.adapters.StopsAdapter;
import fr.ynryo.spotted.apiResponsesPOJO.markers.SpottedMarkerUnit;
import fr.ynryo.spotted.artists.MarkerArtist;
import fr.ynryo.spotted.genericMarkerDatas.JourneyAccessibilityFlags;
import fr.ynryo.spotted.genericMarkerDatas.JourneyOccupancy;
import fr.ynryo.spotted.genericMarkerDatas.JourneyTrackingType;
import fr.ynryo.spotted.genericMarkerDatas.MarkerStandardized;
import fr.ynryo.spotted.genericMarkerDatas.MarkerStop;
import fr.ynryo.spotted.glideModule.SvgLoader;
import fr.ynryo.spotted.managers.FetchingManager;
import fr.ynryo.spotted.utils.Colors;
import fr.ynryo.spotted.utils.UmSplitDetector;

public class MarkerStopsDetailActivity {
    private static final String TAG = "MarkerStopsDetailActivity";
    private final MainActivity context;
    private View bottomSheetView;
    private BottomSheetBehavior<View> behavior;
    private final Map<String, MarkerStandardized> umUnitsCache = new HashMap<>();
    private MarkerStandardized currentMarker;
    private StopsAdapter currentStopsAdapter;
    private int openSessionId = 0;

    public MarkerStopsDetailActivity(MainActivity context) {
        WeakReference<MainActivity> contextRef = new WeakReference<>(context);
        this.context = contextRef.get();
        initBottomSheet();
    }

    private void initBottomSheet() {
        if (this.context == null) return;
        bottomSheetView = context.findViewById(R.id.vehicle_bottom_sheet);
        if (bottomSheetView != null) {
            behavior = BottomSheetBehavior.from(bottomSheetView);
            behavior.setHideable(true);
            behavior.setFitToContents(false);
            behavior.setExpandedOffset(context.dpToPx(84));
            behavior.setState(BottomSheetBehavior.STATE_HIDDEN);
            behavior.setPeekHeight(calculatePeekHeight());

            behavior.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
                @Override
                public void onStateChanged(@NonNull View bottomSheet, int newState) {
                    if (newState == BottomSheetBehavior.STATE_HIDDEN) {
                        if (context.getMapManager() != null) {
                            context.getMapManager().setBottomPadding(0, true);
                        }
                        if (context.getMarkerArtist() != null && context.getMarkerArtist().getRouteArtist() != null) {
                            context.getMarkerArtist().getRouteArtist().remove();
                        }
                    } else if (newState == BottomSheetBehavior.STATE_COLLAPSED
                            || newState == BottomSheetBehavior.STATE_HALF_EXPANDED
                            || newState == BottomSheetBehavior.STATE_EXPANDED) {
                        updateMapBottomPadding(bottomSheet);
                    }
                }

                @Override
                public void onSlide(@NonNull View bottomSheet, float slideOffset) {
                }
            });

            View closeBtn = bottomSheetView.findViewById(R.id.closeButton);
            if (closeBtn != null) {
                closeBtn.setOnClickListener(v -> close());
            }

            ViewCompat.setOnApplyWindowInsetsListener(bottomSheetView, (v, windowInsets) -> {
                Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
                View nsvContent = bottomSheetView.findViewById(R.id.nsvContent);
                if (nsvContent != null) {
                    int expandedOffset = behavior != null ? behavior.getExpandedOffset() : context.dpToPx(84);
                    int bottomPadding = expandedOffset + insets.bottom;
                    nsvContent.setPadding(nsvContent.getPaddingLeft(), nsvContent.getPaddingTop(), nsvContent.getPaddingRight(), bottomPadding);
                    if (nsvContent instanceof NestedScrollView) {
                        ((NestedScrollView) nsvContent).setClipToPadding(false);
                    }
                }
                return windowInsets;
            });
            ViewCompat.requestApplyInsets(bottomSheetView);
        }
    }

    private void resetBottomSheet(boolean keepUmSelector) {
        LinearLayout llTvLigneRow = bottomSheetView.findViewById(R.id.tvLigneRow);
        llTvLigneRow.setVisibility(View.GONE);

        ImageView ivLogo = bottomSheetView.findViewById(R.id.ivNetworkLogo);
        ivLogo.setImageDrawable(null);
        ivLogo.setVisibility(View.GONE);

        TextView tvDestination = bottomSheetView.findViewById(R.id.tvDestination);
        tvDestination.setSelected(false);
        tvDestination.setText(null);

        if (!keepUmSelector) {
            LinearLayout umSelector = bottomSheetView.findViewById(R.id.umSelector);
            umSelector.setVisibility(View.GONE);
            umSelector.removeAllViews();
        }

        bottomSheetView.findViewById(R.id.llStopsContent).setVisibility(View.INVISIBLE);
        bottomSheetView.findViewById(R.id.networkErrorView).setVisibility(View.GONE);
        ((RecyclerView) bottomSheetView.findViewById(R.id.rvStops)).setAdapter(null);
        currentStopsAdapter = null;
        bottomSheetView.findViewById(R.id.journeyInfoSection).setVisibility(View.GONE);

        NestedScrollView nsvContent = bottomSheetView.findViewById(R.id.nsvContent);
        if (nsvContent != null) nsvContent.scrollTo(0, 0);
    }

    public void open(MarkerStandardized markerStandardized) {
        if (this.context == null) return;
        if (bottomSheetView == null || behavior == null) initBottomSheet();
        if (bottomSheetView == null || behavior == null) return;

        openSessionId++;
        umUnitsCache.clear();
        currentMarker = markerStandardized;

        resetBottomSheet(false);
        setupLineHeader(bottomSheetView, markerStandardized);
        setupUMSelector(bottomSheetView, markerStandardized);
        setupLoader(bottomSheetView, markerStandardized);

        behavior.setPeekHeight(calculatePeekHeight());
        behavior.setState(BottomSheetBehavior.STATE_HALF_EXPANDED);
        applyHalfExpandedMapPadding();

        context.findViewById(R.id.btn_open_menu).setVisibility(View.GONE);
        context.findViewById(R.id.compass).setVisibility(View.GONE);
        context.findViewById(R.id.fab_center_location).setVisibility(View.GONE);
        context.findViewById(R.id.changeMapStyle).setVisibility(View.GONE);

        fetchVehicleData(markerStandardized, bottomSheetView);
    }

    public void close() {
        openSessionId++;
        umUnitsCache.clear();
        currentMarker = null;
        currentStopsAdapter = null;

        if (behavior != null) {
            behavior.setState(BottomSheetBehavior.STATE_HIDDEN);
            context.findViewById(R.id.btn_open_menu).setVisibility(View.VISIBLE);
            context.findViewById(R.id.compass).setVisibility(View.VISIBLE);
            context.findViewById(R.id.fab_center_location).setVisibility(View.VISIBLE);
            context.findViewById(R.id.changeMapStyle).setVisibility(View.VISIBLE);
        }

        if (context.getMapManager() != null) context.getMapManager().setBottomPadding(0, true);

        MarkerArtist markerArtist = context.getMarkerArtist();
        if (markerArtist != null && markerArtist.getRouteArtist() != null) {
            markerArtist.getRouteArtist().remove();
        }
    }

    private int calculatePeekHeight() {
        if (context == null) return 400;
        return context.dpToPx(130);
    }

    private void applyHalfExpandedMapPadding() {
        if (context == null || context.getMapManager() == null || bottomSheetView == null || behavior == null) return;
        if (!(bottomSheetView.getParent() instanceof View)) return;

        int parentHeight = ((View) bottomSheetView.getParent()).getHeight();
        if (parentHeight <= 0) {
            bottomSheetView.post(this::applyHalfExpandedMapPadding);
            return;
        }

        int targetHeight = Math.round(parentHeight * behavior.getHalfExpandedRatio());
        int minVisibleMapPx = Math.max(behavior.getExpandedOffset(), context.dpToPx(84));
        int maxPadding = Math.max(0, parentHeight - minVisibleMapPx);
        context.getMapManager().setBottomPadding(Math.min(targetHeight, maxPadding), true);
    }

    private void updateMapBottomPadding(@NonNull View bottomSheet) {
        if (context == null || context.getMapManager() == null) return;
        if (!(bottomSheet.getParent() instanceof View)) return;

        int parentHeight = ((View) bottomSheet.getParent()).getHeight();
        if (parentHeight <= 0) return;

        int coveredHeight = Math.max(0, parentHeight - bottomSheet.getTop());
        int minVisibleMapPx = Math.max(behavior != null ? behavior.getExpandedOffset() : context.dpToPx(84), context.dpToPx(84));
        int maxPadding = Math.max(0, parentHeight - minVisibleMapPx);
        int bottomPadding = Math.min(coveredHeight, maxPadding);

        context.getMapManager().setBottomPadding(bottomPadding, true);
    }

    private SpottedMarkerUnit findActiveUmUnit(MarkerStandardized markerStandardized) {
        if (markerStandardized == null || !markerStandardized.isUM()) return null;
        List<SpottedMarkerUnit> units = markerStandardized.getUnits();
        if (units == null || units.isEmpty()) return null;

        for (SpottedMarkerUnit unit : units) {
            if (unit != null && markerStandardized.getId() != null && markerStandardized.getId().equals(unit.getId())) {
                return unit;
            }
        }
        return units.get(0);
    }

    private void setupLineHeader(View view, MarkerStandardized markerStandardized) {
        TextView tvLigne = view.findViewById(R.id.tvLigneNumero);
        SpottedMarkerUnit activeUnit = findActiveUmUnit(markerStandardized);

        String lineNumber = (activeUnit != null && activeUnit.getLineNumber() != null && !activeUnit.getLineNumber().isEmpty())
                ? activeUnit.getLineNumber()
                : markerStandardized.getLineNumber();
        tvLigne.setText(lineNumber);

        String fillColorStr = (activeUnit != null && activeUnit.getFillColor() != null && !activeUnit.getFillColor().isEmpty())
                ? activeUnit.getFillColor()
                : markerStandardized.getFillColor();
        String textColorStr = (activeUnit != null && activeUnit.getColor() != null && !activeUnit.getColor().isEmpty())
                ? activeUnit.getColor()
                : markerStandardized.getTextColor();

        int fillColor = Colors.parseColorOrDefault(fillColorStr, 0xFF424242);
        int textColor = Colors.parseColorOrDefault(textColorStr, Color.WHITE);

        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(context.dpToPx(8));
        bg.setColor(fillColor);
        tvLigne.setBackground(bg);
        tvLigne.setTextColor(textColor);

        setupJourneyInfoSection(view, markerStandardized);
    }

    private void setupJourneyInfoSection(View view, @NonNull MarkerStandardized markerStandardized) {
        View section = view.findViewById(R.id.journeyInfoSection);
        if (section == null) return;

        boolean hasAny = false;

        JourneyTrackingType trackingType = markerStandardized.getPositionType();
        boolean hasTracking = trackingType != null && trackingType != JourneyTrackingType.UNKNOWN;
        hasAny |= bindIconPill(
                section,
                R.id.pillTrackingType,
                hasTracking,
                hasTracking ? trackingType.getColor() : 0,
                hasTracking ? trackingType.getIconRessource() : 0,
                "Position",
                hasTracking ? trackingType.getLabel() : null
        );

        JourneyOccupancy occupancy = markerStandardized.getOccupancy();
        boolean hasOccupancy = occupancy != null && occupancy != JourneyOccupancy.UNKNOWN;
        hasAny |= bindIconPill(
                section,
                R.id.pillOccupancy,
                hasOccupancy,
                hasOccupancy ? occupancy.getColor() : 0,
                hasOccupancy ? occupancy.getIconRessource() : 0,
                "Affluence",
                hasOccupancy ? occupancy.getLabel() : null
        );

        JourneyAccessibilityFlags wheelchair = markerStandardized.getWheelchairAccessibility();
        boolean hasWheelchair = wheelchair != null && wheelchair != JourneyAccessibilityFlags.UNKNOWN;
        hasAny |= bindIconPill(
                section,
                R.id.pillWheelchair,
                hasWheelchair,
                hasWheelchair ? wheelchair.getColor() : 0,
                hasWheelchair ? wheelchair.getIconRessource(JourneyAccessibilityFlags.Target.WHEELCHAIR) : 0,
                "PMR",
                hasWheelchair ? wheelchair.getLabel() : null
        );

        JourneyAccessibilityFlags bike = markerStandardized.getBikeAccessibility();
        boolean hasBike = bike != null && bike != JourneyAccessibilityFlags.UNKNOWN;
        hasAny |= bindIconPill(
                section,
                R.id.pillBike,
                hasBike,
                hasBike ? bike.getColor() : 0,
                hasBike ? bike.getIconRessource(JourneyAccessibilityFlags.Target.BIKE) : 0,
                "Vélos",
                hasBike ? bike.getLabel() : null
        );

        section.setVisibility(hasAny ? View.VISIBLE : View.GONE);
    }

    private boolean bindIconPill(View section, int pillId, boolean visible, int color, int iconRes, String title, String valueLabel) {
        View pill = section.findViewById(pillId);
        if (pill == null) return false;

        if (!visible) {
            pill.setVisibility(View.GONE);
            return false;
        }

        TextView tvTitle = pill.findViewById(R.id.pillTitle);
        View pillBox = pill.findViewById(R.id.pillBox);
        ImageView ivIcon = pill.findViewById(R.id.pillIcon);
        TextView tvLabel = pill.findViewById(R.id.pillLabel);
        if (tvTitle == null || pillBox == null || ivIcon == null || tvLabel == null) {
            pill.setVisibility(View.GONE);
            return false;
        }

        pill.setVisibility(View.VISIBLE);

        GradientDrawable tonalBg = new GradientDrawable();
        tonalBg.setCornerRadius(context.dpToPx(10));
        tonalBg.setColor(ColorUtils.setAlphaComponent(color, 34));
        tonalBg.setStroke(context.dpToPx(1), ColorUtils.setAlphaComponent(color, 72));
        pillBox.setBackground(tonalBg);

        if (iconRes != 0) {
            ivIcon.setImageResource(iconRes);
            ivIcon.setImageTintList(ColorStateList.valueOf(color));
        }

        tvTitle.setText(title);
        tvLabel.setText(valueLabel);
        pill.setContentDescription(title + " : " + valueLabel);
        return true;
    }

    private void setupLoader(View view, MarkerStandardized markerStandardized) {
        ProgressBar loader = view.findViewById(R.id.loader);
        SpottedMarkerUnit activeUnit = findActiveUmUnit(markerStandardized);
        String fillColorStr = (activeUnit != null && activeUnit.getFillColor() != null && !activeUnit.getFillColor().isEmpty())
                ? activeUnit.getFillColor()
                : markerStandardized.getFillColor();
        int fillColor = Colors.parseColorOrDefault(fillColorStr, 0xFF424242);

        loader.setVisibility(View.VISIBLE);
        loader.setIndeterminateTintList(ColorStateList.valueOf(fillColor));

        View errorView = view.findViewById(R.id.networkErrorView);
        if (errorView != null) errorView.setVisibility(View.GONE);
        view.findViewById(R.id.llStopsContent).setVisibility(View.INVISIBLE);
    }

    // ==================== DATA FETCHING ====================

    /**
     * Fetch data from API
     *
     * @param markerStandardized the marker data
     * @param view               the view
     */
    private void fetchVehicleData(MarkerStandardized markerStandardized, View view) {
        final int sessionId = openSessionId;
        final String requestedId = markerStandardized.getId();
        context.getFetcher().fetchVehicleStopsInfo(markerStandardized, new FetchingManager.OnVehicleDetailsListener() {
            @Override
            public void onResponseVehicleDetailsListener(MarkerStandardized loadedMarker) {
                if (sessionId != openSessionId) return;
                if (currentMarker != null && !Objects.equals(requestedId, currentMarker.getId())) return;

                if (loadedMarker.getId() != null) {
                    umUnitsCache.put(loadedMarker.getId(), snapshotForSplit(loadedMarker));
                }

                hideLoader(view);

                if (context.getMarkerArtist() != null) context.getMarkerArtist().getRouteArtist().drawVehicleRoute(loadedMarker);

                showVehicleDetails(view, loadedMarker);
                loadNetworkLogo(view, loadedMarker.getNetworkLogoHref());
                fetchCoupledUnitsForSplits(loadedMarker, sessionId);
            }

            @Override
            public void onErrorVehicleDetailsListener(String error) {
                if (sessionId != openSessionId) return;
                if (currentMarker != null && !Objects.equals(requestedId, currentMarker.getId())) return;

                hideLoader(view);
                showError(view, markerStandardized);
            }
        });
    }

    private void fetchCoupledUnitsForSplits(MarkerStandardized current, int sessionId) {
        if (current == null || !current.isUM()) return;
        List<SpottedMarkerUnit> units = current.getUnits();
        if (units == null || units.size() <= 1) return;

        for (SpottedMarkerUnit unit : units) {
            if (unit == null || unit.getId() == null || unit.getId().equals(current.getId())) {
                continue;
            }
            if (umUnitsCache.containsKey(unit.getId())) {
                continue;
            }

            MarkerStandardized stub = new MarkerStandardized();
            stub.setId(unit.getId());
            stub.setUnits(units);
            if (unit.getLineNumber() != null) stub.setLineNumber(unit.getLineNumber());
            if (unit.getFillColor() != null) stub.setFillColor(unit.getFillColor());
            if (unit.getColor() != null) stub.setTextColor(unit.getColor());

            context.getFetcher().fetchVehicleStopsInfo(stub, new FetchingManager.OnVehicleDetailsListener() {
                @Override
                public void onResponseVehicleDetailsListener(MarkerStandardized loadedUnit) {
                    if (sessionId != openSessionId) return;
                    if (loadedUnit != null && loadedUnit.getId() != null) {
                        umUnitsCache.put(loadedUnit.getId(), snapshotForSplit(loadedUnit));
                    }
                    if (currentMarker != null && currentStopsAdapter != null) {
                        currentStopsAdapter.setUmSplits(UmSplitDetector.detectSplits(currentMarker, umUnitsCache));
                    }
                }

                @Override
                public void onErrorVehicleDetailsListener(String error) {
                    // Une rame couplée indisponible n'empêche pas l'affichage de la rame courante.
                }
            });
        }
    }

    private MarkerStandardized snapshotForSplit(MarkerStandardized source) {
        MarkerStandardized copy = new MarkerStandardized();
        copy.setId(source.getId());
        copy.setDestination(source.getDestination());
        copy.setUnits(source.getUnits());
        copy.setStops(source.getStops() != null ? new ArrayList<>(source.getStops()) : new ArrayList<>());
        return copy;
    }

    /**
     * Load network logo from API
     *
     * @param view   the view
     * @param imgURI the URI of the logo
     */
    private void loadNetworkLogo(View view, URI imgURI) {
        ImageView ivLogo = view.findViewById(R.id.ivNetworkLogo);
        if (imgURI == null) {
            ivLogo.setVisibility(View.GONE);
            return;
        }

        ivLogo.setVisibility(View.VISIBLE);
        SvgLoader.loadSvg(context, imgURI.toString(), ivLogo, 40, 75);
    }

    /**
     * Hide loader from view
     *
     * @param view the view
     */
    private void hideLoader(View view) {
        view.findViewById(R.id.loader).setVisibility(View.GONE);
        view.findViewById(R.id.tvLigneRow).setVisibility(View.VISIBLE);
    }

    /**
     * Show error from view with retry action
     *
     * @param view               the view
     * @param markerStandardized the marker to retry fetching
     */
    private void showError(View view, MarkerStandardized markerStandardized) {
        view.findViewById(R.id.llStopsContent).setVisibility(View.GONE);

        View errorView = view.findViewById(R.id.networkErrorView);
        if (errorView != null) {
            errorView.setVisibility(View.VISIBLE);
            View btnRetry = errorView.findViewById(R.id.btnRetry);
            if (btnRetry != null) {
                btnRetry.setOnClickListener(v -> {
                    setupLoader(view, markerStandardized);
                    fetchVehicleData(markerStandardized, view);
                });
            }
        }
    }

    // ==================== DISPLAY ====================

    /**
     * Show vehicle details from marker data
     *
     * @param view               the view
     * @param markerStandardized the marker data
     */
    private void showVehicleDetails(View view, MarkerStandardized markerStandardized) {
        context.getFollowManager().setFollowButton(view.findViewById(R.id.followButton), markerStandardized.getId());
        context.getFavoriteManager().setFavoriteButton(view.findViewById(R.id.favoriteButton), markerStandardized);

        setupLineHeader(view, markerStandardized);
        setupDestinationText(view, markerStandardized);
        setupStopsList(view, markerStandardized);
    }

    /**
     * Setup destination text from marker data
     *
     * @param view               the view
     * @param markerStandardized the marker data
     */
    private void setupDestinationText(View view, MarkerStandardized markerStandardized) {
        TextView tvDestination = view.findViewById(R.id.tvDestination);
        tvDestination.setText(markerStandardized.getDestination());
        tvDestination.setSingleLine(true);
        tvDestination.setEllipsize(TextUtils.TruncateAt.MARQUEE);
        tvDestination.setMarqueeRepeatLimit(-1);
        tvDestination.setHorizontallyScrolling(true);
        tvDestination.setSelected(true);
    }

    private void setupUMSelector(View view, MarkerStandardized markerStandardized) {
        LinearLayout umSelector = view.findViewById(R.id.umSelector);
        List<SpottedMarkerUnit> units = markerStandardized.getUnits();

        if (!markerStandardized.isUM() || units == null || units.size() <= 1) {
            umSelector.setVisibility(View.GONE);
            umSelector.removeAllViews();
            return;
        }

        umSelector.setVisibility(View.VISIBLE);
        umSelector.removeAllViews();

        int currentIndex = 0;
        for (int i = 0; i < units.size(); i++) {
            if (markerStandardized.getId() != null && markerStandardized.getId().equals(units.get(i).getId())) {
                currentIndex = i;
                break;
            }
        }

        LayoutInflater inflater = LayoutInflater.from(context);
        for (int i = 0; i < units.size(); i++) {
            SpottedMarkerUnit unit = units.get(i);
            String label = (unit.getLineNumber() != null && !unit.getLineNumber().isEmpty())
                    ? context.getString(R.string.um_unit_pill_with_line, i + 1, unit.getLineNumber())
                    : context.getString(R.string.um_unit_pill, i + 1);

            TextView tvUmUnit = (TextView) inflater.inflate(R.layout.um_unit_item, umSelector, false);
            tvUmUnit.setText(label);

            if (i == currentIndex) {
                int fillColor = Colors.parseColorOrDefault(unit.getFillColor(), 0xFF424242);
                int textColor = Colors.parseColorOrDefault(unit.getColor(), Color.WHITE);
                ViewCompat.setBackgroundTintList(tvUmUnit, ColorStateList.valueOf(fillColor));
                tvUmUnit.setTextColor(textColor);
                tvUmUnit.setTypeface(tvUmUnit.getTypeface(), Typeface.BOLD);
                tvUmUnit.setClickable(false);
            } else tvUmUnit.setOnClickListener(v -> switchToUnit(view, markerStandardized, unit));

            umSelector.addView(tvUmUnit);

            if (i < units.size() - 1)
                umSelector.addView(inflater.inflate(R.layout.um_coupler_item, umSelector, false));
        }
    }

    private void switchToUnit(View view, MarkerStandardized markerStandardized, SpottedMarkerUnit targetUnit) {
        if (targetUnit == null || targetUnit.getId() == null) return;

        markerStandardized.setId(targetUnit.getId());
        if (targetUnit.getLineNumber() != null) markerStandardized.setLineNumber(targetUnit.getLineNumber());
        if (targetUnit.getFillColor() != null) markerStandardized.setFillColor(targetUnit.getFillColor());
        if (targetUnit.getColor() != null) markerStandardized.setTextColor(targetUnit.getColor());

        resetBottomSheet(true);
        setupLineHeader(view, markerStandardized);
        setupUMSelector(view, markerStandardized);
        setupLoader(view, markerStandardized);
        fetchVehicleData(markerStandardized, view);
    }

    private void setupStopsList(View view, MarkerStandardized markerStandardized) {
        RecyclerView rvStops = view.findViewById(R.id.rvStops);
        rvStops.setLayoutManager(new LinearLayoutManager(context));

        List<MarkerStop> stops = markerStandardized.getStops() != null ? markerStandardized.getStops() : new ArrayList<>();
        List<UmSplitDetector.UmSplit> splits = UmSplitDetector.detectSplits(markerStandardized, umUnitsCache);
        StopsAdapter adapter = new StopsAdapter(
                stops,
                splits,
                targetUnit -> switchToUnit(view, markerStandardized, targetUnit)
        );
        currentStopsAdapter = adapter;
        rvStops.setAdapter(adapter);

        view.findViewById(R.id.llStopsContent).setVisibility(View.VISIBLE);
    }
}
