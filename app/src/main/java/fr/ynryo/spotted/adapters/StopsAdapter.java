package fr.ynryo.spotted.adapters;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ImageSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.ViewFlipper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.color.MaterialColors;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import fr.ynryo.spotted.R;
import fr.ynryo.spotted.apiResponsesPOJO.markers.SpottedMarkerUnit;
import fr.ynryo.spotted.genericMarkerDatas.MarkerStandardized;
import fr.ynryo.spotted.genericMarkerDatas.MarkerStop;
import fr.ynryo.spotted.genericMarkerDatas.MarkerStopPlatform;
import fr.ynryo.spotted.genericMarkerDatas.StopStatus;
import fr.ynryo.spotted.utils.Colors;
import fr.ynryo.spotted.utils.Time;
import fr.ynryo.spotted.utils.UmSplitDetector;

/**
 * Stops adapter for recycler view
 */
public class StopsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int COLOR_GREEN = Color.rgb(15, 150, 40);
    private static final int DEFAULT_LINE_COLOR = 0xFF424242;
    private static final int TYPE_STOP = 0;
    private static final int TYPE_EMPTY = 1;
    private static final int TYPE_UM_SPLIT = 2;
    private static final int TYPE_UM_TERMINUS = 3;
    private static final int TYPE_STOP_UM_CONTINUE = 4;

    public interface OnUmSplitClickListener {
        void onUmSplitClick(@NonNull SpottedMarkerUnit targetUnit);
    }

    private static final class RowItem {
        final int type;
        @Nullable
        final MarkerStop stop;
        @Nullable
        final UmSplitDetector.UmSplit split;

        private RowItem(int type, @Nullable MarkerStop stop, @Nullable UmSplitDetector.UmSplit split) {
            this.type = type;
            this.stop = stop;
            this.split = split;
        }

        static RowItem forStop(@NonNull MarkerStop stop) {
            return new RowItem(TYPE_STOP, stop, null);
        }

        static RowItem forStopUmContinue(@NonNull MarkerStop stop, @NonNull UmSplitDetector.UmSplit split) {
            return new RowItem(TYPE_STOP_UM_CONTINUE, stop, split);
        }

        static RowItem forSplit(@NonNull UmSplitDetector.UmSplit split) {
            int type = split.terminatesHere ? TYPE_UM_TERMINUS : TYPE_UM_SPLIT;
            return new RowItem(type, null, split);
        }
    }

    private final List<MarkerStop> stops;
    private final List<RowItem> rows = new ArrayList<>();
    private final List<UmSplitDetector.UmSplit> umSplits = new ArrayList<>();
    @Nullable
    private OnUmSplitClickListener umSplitClickListener;

    /**
     * Constructor
     *
     * @param stops the list of stops
     */
    public StopsAdapter(List<MarkerStop> stops) {
        this(stops, null, null);
    }

    public StopsAdapter(
            List<MarkerStop> stops,
            @Nullable List<UmSplitDetector.UmSplit> splits,
            @Nullable OnUmSplitClickListener umSplitClickListener
    ) {
        this.stops = stops != null ? stops : new ArrayList<>();
        this.umSplitClickListener = umSplitClickListener;
        if (splits != null) {
            this.umSplits.addAll(splits);
        }
        rebuildRows();
    }

    public void setOnUmSplitClickListener(@Nullable OnUmSplitClickListener listener) {
        this.umSplitClickListener = listener;
    }

    public void setUmSplits(@Nullable List<UmSplitDetector.UmSplit> splits) {
        this.umSplits.clear();
        if (splits != null) {
            this.umSplits.addAll(splits);
        }
        rebuildRows();
        notifyDataSetChanged();
    }

    private void rebuildRows() {
        rows.clear();
        if (stops.isEmpty()) {
            return;
        }

        Map<Integer, List<UmSplitDetector.UmSplit>> splitsByStopIndex = new HashMap<>();
        for (UmSplitDetector.UmSplit split : umSplits) {
            if (split == null) continue;
            List<UmSplitDetector.UmSplit> list = splitsByStopIndex.get(split.stopIndex);
            if (list == null) {
                list = new ArrayList<>();
                splitsByStopIndex.put(split.stopIndex, list);
            }
            list.add(split);
        }

        for (int i = 0; i < stops.size(); i++) {
            List<UmSplitDetector.UmSplit> stopSplits = splitsByStopIndex.get(i);
            UmSplitDetector.UmSplit continuingSplit = null;
            if (stopSplits != null) {
                for (UmSplitDetector.UmSplit split : stopSplits) {
                    if (split.continuesAfterTerminus) {
                        continuingSplit = split;
                        break;
                    }
                }
            }

            if (continuingSplit != null) {
                rows.add(RowItem.forStopUmContinue(stops.get(i), continuingSplit));
            } else {
                rows.add(RowItem.forStop(stops.get(i)));
            }

            if (stopSplits != null) {
                for (UmSplitDetector.UmSplit split : stopSplits) {
                    if (split.continuesAfterTerminus) {
                        continue;
                    }
                    rows.add(RowItem.forSplit(split));
                }
            }
        }
    }

    private static int getTimelineLayout(MarkerStop stop) {
        if (stop == null) return R.layout.timeline_intermediate_stop;
        if (stop.isDepartureStop()) return R.layout.timeline_first_stop;
        if (stop.isDestinationStop()) return R.layout.timeline_last_stop;
        return R.layout.timeline_intermediate_stop;
    }

    private static class StopViewHolder extends RecyclerView.ViewHolder {
        final View sllPlatformContainer, llTimeContainer;
        final TextView tvPlatform, tvPlatformLabel, tvStopName, tvStopSubtitle, tvDepartureTime, tvScheduledDepartureTime, tvAtStopTime, tvArrivingTime, tvScheduledArrivingTime, tvDelay;
        final ImageView ivArrivingTimeIcon, ivDepartureTimeIcon;
        final ViewFlipper vfTime;
        final FrameLayout flTimeline;
        @Nullable
        final View stopBackgroundUmContinue, vLineTop, vStopDot, gradientUmContinue, llUmContinueRow;
        @Nullable
        final TextView tvOutgoingPartLabel;

        StopViewHolder(View itemView) {
            super(itemView);
            sllPlatformContainer = itemView.findViewById(R.id.llPlatformContainer);
            llTimeContainer = itemView.findViewById(R.id.llTimeContainer);
            tvPlatform = itemView.findViewById(R.id.tvPlatform);
            tvPlatformLabel = itemView.findViewById(R.id.tvPlatformLabel);
            tvStopName = itemView.findViewById(R.id.tvStopName);
            tvStopSubtitle = itemView.findViewById(R.id.tvStopSubtitle);
            tvDepartureTime = itemView.findViewById(R.id.tvDepartureTime);
            tvScheduledDepartureTime = itemView.findViewById(R.id.tvScheduledDepartureTime);
            tvAtStopTime = itemView.findViewById(R.id.tvAtStopTime);
            tvArrivingTime = itemView.findViewById(R.id.tvArrivingTime);
            tvScheduledArrivingTime = itemView.findViewById(R.id.tvScheduledArrivingTime);
            tvDelay = itemView.findViewById(R.id.tvDelay);
            ivArrivingTimeIcon = itemView.findViewById(R.id.ivArrivingTimeIcon);
            ivDepartureTimeIcon = itemView.findViewById(R.id.ivDepartureTimeIcon);
            vfTime = itemView.findViewById(R.id.llTrainAData);
            flTimeline = itemView.findViewById(R.id.flTimeline);
            stopBackgroundUmContinue = itemView.findViewById(R.id.stopBackgroundUmContinue);
            vLineTop = itemView.findViewById(R.id.vLineTop);
            vStopDot = itemView.findViewById(R.id.vStopDot);
            gradientUmContinue = itemView.findViewById(R.id.gradientUmContinue);
            llUmContinueRow = itemView.findViewById(R.id.llUmContinueRow);
            tvOutgoingPartLabel = itemView.findViewById(R.id.tv_outgoing_part_label);
        }
    }

    private static class UmSplitViewHolder extends RecyclerView.ViewHolder {
        final View lineMain;
        @Nullable
        final ImageView curveTop;
        @Nullable
        final View lineHorizontal;
        final TextView tvLabel;

        UmSplitViewHolder(View itemView) {
            super(itemView);
            lineMain = itemView.findViewById(R.id.line_main);
            curveTop = itemView.findViewById(R.id.curve_top);
            lineHorizontal = itemView.findViewById(R.id.line_horizontal);
            tvLabel = itemView.findViewById(R.id.tv_outgoing_part_label);
        }
    }

    /**
     * Get item view type
     *
     * @param position position to query
     * @return the item view type
     */
    @Override
    public int getItemViewType(int position) {
        if (rows.isEmpty()) {
            return TYPE_EMPTY;
        }
        return rows.get(position).type;
    }

    /**
     * Create a view holder
     *
     * @param parent   The ViewGroup into which the new View will be added after it is bound to
     *                 an adapter position.
     * @param viewType The view type of the new View.
     * @return A new ViewHolder that holds a View of the given view type.
     */
    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_EMPTY) {
            return createEmptyViewHolder(parent);
        }
        if (viewType == TYPE_UM_SPLIT) {
            return createUmSplitViewHolder(parent, R.layout.timeline_um_split);
        }
        if (viewType == TYPE_UM_TERMINUS) {
            return createUmSplitViewHolder(parent, R.layout.timeline_um_terminus);
        }
        if (viewType == TYPE_STOP_UM_CONTINUE) {
            return createStopUmContinueViewHolder(parent);
        }
        return createStopViewHolder(parent);
    }

    /**
     * Bind view holder
     *
     * @param holder   The ViewHolder which should be updated to represent the contents of the
     *                 item at the given position in the data set.
     * @param position The position of the item within the adapter's data set.
     */
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        int viewType = getItemViewType(position);
        if (viewType == TYPE_EMPTY) {
            bindEmptyViewHolder(holder);
            return;
        }

        RowItem item = rows.get(position);
        if (viewType == TYPE_UM_SPLIT || viewType == TYPE_UM_TERMINUS) {
            if (item.split != null) {
                bindUmSplitViewHolder((UmSplitViewHolder) holder, item.split);
            }
            return;
        }

        if (viewType == TYPE_STOP_UM_CONTINUE) {
            if (item.stop != null && item.split != null) {
                bindStopUmContinueViewHolder((StopViewHolder) holder, item.stop, item.split);
            }
            return;
        }

        if (item.stop != null) {
            bindStopViewHolder((StopViewHolder) holder, item.stop);
        }
    }

    /**
     * Get item count
     *
     * @return the item count
     */
    @Override
    public int getItemCount() {
        return rows.isEmpty() ? 1 : rows.size();
    }

    // ========== NO DATA ==========

    /**
     * Create empty view holder
     *
     * @param parent The ViewGroup into which the new View will be added after it is bound to
     *               an adapter position.
     * @return A new ViewHolder that holds a View of the given view type.
     */
    private RecyclerView.ViewHolder createEmptyViewHolder(ViewGroup parent) {
        TextView tvEmpty = new TextView(parent.getContext());
        tvEmpty.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        tvEmpty.setPadding(0, 32, 0, 32);
        tvEmpty.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        return new RecyclerView.ViewHolder(tvEmpty) {
        };
    }

    /**
     * Bind empty view holder
     *
     * @param holder The ViewHolder which should be updated to represent the contents of the
     *               item at the given position in the data set.
     */
    private void bindEmptyViewHolder(RecyclerView.ViewHolder holder) {
        TextView tvEmpty = (TextView) holder.itemView;
        tvEmpty.setText(R.string.no_data);
        tvEmpty.setTextColor(MaterialColors.getColor(holder.itemView, com.google.android.material.R.attr.colorOnSurface));
    }

    // ========== UM SPLIT ITEM ==========

    private RecyclerView.ViewHolder createUmSplitViewHolder(ViewGroup parent, int layoutRes) {
        View view = LayoutInflater.from(parent.getContext()).inflate(layoutRes, parent, false);
        return new UmSplitViewHolder(view);
    }

    private void bindUmSplitViewHolder(UmSplitViewHolder vh, UmSplitDetector.UmSplit split) {
        Context ctx = vh.itemView.getContext();
        int mainColor = getMainLineColor();

        if (vh.lineMain instanceof ImageView) {
            ImageViewCompat.setImageTintList((ImageView) vh.lineMain, ColorStateList.valueOf(mainColor));
        } else if (vh.lineMain != null && vh.lineMain.getBackground() instanceof GradientDrawable) {
            GradientDrawable gd = (GradientDrawable) vh.lineMain.getBackground().mutate();
            gd.setColor(mainColor);
        }

        if (vh.curveTop != null) {
            ImageViewCompat.setImageTintList(vh.curveTop, ColorStateList.valueOf(mainColor));
        }

        if (vh.lineHorizontal != null && vh.lineHorizontal.getBackground() instanceof GradientDrawable) {
            GradientDrawable gd = (GradientDrawable) vh.lineHorizontal.getBackground().mutate();
            gd.setColors(new int[]{mainColor, Color.TRANSPARENT});
        }

        String trainNumber = split.targetUnit.getLineNumber();
        boolean hasTrainNumber = trainNumber != null && !trainNumber.trim().isEmpty();

        String label;
        if (split.terminatesHere) {
            label = hasTrainNumber
                    ? ctx.getString(R.string.um_split_train_terminus, trainNumber.trim())
                    : ctx.getString(R.string.um_split_terminus, split.unitIndex);
        } else {
            String destination = (split.destination != null && !split.destination.isEmpty()) ? split.destination : "?";
            label = hasTrainNumber
                    ? ctx.getString(R.string.um_split_train_towards, trainNumber.trim(), destination)
                    : ctx.getString(R.string.um_split_towards, split.unitIndex, destination);
        }
        vh.tvLabel.setText(label);

        vh.itemView.setOnClickListener(v -> {
            if (umSplitClickListener != null) {
                umSplitClickListener.onUmSplitClick(split.targetUnit);
            }
        });
    }

    private int getMainLineColor() {
        if (!stops.isEmpty() && stops.get(0) != null && stops.get(0).getVehicle() != null) {
            return Colors.parseColorOrDefault(stops.get(0).getVehicle().getFillColor(), DEFAULT_LINE_COLOR);
        }
        return DEFAULT_LINE_COLOR;
    }

    // ========== STOP ITEM ==========
    private RecyclerView.ViewHolder createStopViewHolder(ViewGroup parent) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.vehicle_stop_details, parent, false);
        return new StopViewHolder(view);
    } //inflate item stop

    private RecyclerView.ViewHolder createStopUmContinueViewHolder(ViewGroup parent) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.timeline_um_last_stop_continue, parent, false);
        return new StopViewHolder(view);
    }

    private void bindStopViewHolder(StopViewHolder vh, MarkerStop stop) { //distribute data
        bindTimeline(vh, stop);
        bindStopDetails(vh, stop);
    }

    private void bindStopUmContinueViewHolder(StopViewHolder vh, MarkerStop stop, UmSplitDetector.UmSplit split) {
        if (vh.flTimeline != null) {
            vh.flTimeline.setVisibility(View.GONE);
        }
        bindStopDetails(vh, stop);

        MarkerStandardized vehicle = stop.getVehicle();
        int stoppingColor = Colors.parseColorOrDefault(vehicle != null ? vehicle.getFillColor() : null, DEFAULT_LINE_COLOR);
        int continuingColor = Colors.parseColorOrDefault(split.targetUnit.getFillColor(), stoppingColor);

        if (vh.vLineTop != null && vh.vLineTop.getBackground() instanceof GradientDrawable) {
            ((GradientDrawable) vh.vLineTop.getBackground().mutate()).setColor(stoppingColor);
        }
        if (vh.stopBackgroundUmContinue != null && vh.stopBackgroundUmContinue.getBackground() instanceof GradientDrawable) {
            ((GradientDrawable) vh.stopBackgroundUmContinue.getBackground().mutate()).setColor(continuingColor);
        }
        if (vh.gradientUmContinue != null && vh.gradientUmContinue.getBackground() instanceof GradientDrawable) {
            GradientDrawable gd = (GradientDrawable) vh.gradientUmContinue.getBackground().mutate();
            gd.setOrientation(GradientDrawable.Orientation.TOP_BOTTOM);
            gd.setColors(new int[]{continuingColor, Color.TRANSPARENT});
        }
        if (vh.vStopDot != null) {
            if (stop.getStopStatus() == StopStatus.SKIPPED) {
                vh.vStopDot.setBackgroundResource(R.drawable.timeline_dot_cross);
            } else {
                vh.vStopDot.setBackgroundResource(R.drawable.timeline_dot_solid);
            }
        }

        if (vh.tvOutgoingPartLabel != null) {
            Context ctx = vh.itemView.getContext();
            String trainNumber = split.targetUnit.getLineNumber();
            boolean hasTrainNumber = trainNumber != null && !trainNumber.trim().isEmpty();
            String destination = (split.destination != null && !split.destination.isEmpty()) ? split.destination : "?";
            String label = hasTrainNumber
                    ? ctx.getString(R.string.um_split_train_continues, trainNumber.trim(), destination)
                    : ctx.getString(R.string.um_split_continues, split.unitIndex, destination);
            vh.tvOutgoingPartLabel.setText(label);
        }

        if (vh.llUmContinueRow != null) {
            vh.llUmContinueRow.setOnClickListener(v -> {
                if (umSplitClickListener != null) {
                    umSplitClickListener.onUmSplitClick(split.targetUnit);
                }
            });
        }
    }

    private void bindStopDetails(StopViewHolder vh, MarkerStop stop) {
        bindStopName(vh, stop);
        bindStopSubtitle(vh, stop);

        if (stop.getStopStatus() == StopStatus.SKIPPED) {
            vh.sllPlatformContainer.setVisibility(View.GONE);
            if (vh.llTimeContainer != null) vh.llTimeContainer.setVisibility(View.GONE);
            if (vh.vfTime != null) {
                vh.vfTime.stopFlipping();
                vh.vfTime.setDisplayedChild(0);
            }
            return;
        }

        if (vh.llTimeContainer != null) vh.llTimeContainer.setVisibility(View.VISIBLE);
        bindPlatform(vh, stop);
        bindArrivalTime(vh, stop);
        bindAtStopTime(vh, stop);
        bindDepartureTime(vh, stop);
        bindDelay(vh, stop);
    }

    public void bindTimeline(StopViewHolder vh, MarkerStop stop) {
        MarkerStandardized vehicle = stop.getVehicle();

        vh.flTimeline.setVisibility(View.VISIBLE);
        vh.flTimeline.removeAllViews();

        // Inflate le layout dedans
        View timelineView = LayoutInflater.from(vh.flTimeline.getContext()).inflate(getTimelineLayout(stop), vh.flTimeline, true);

        // Tinte la barre avec la couleur du train
        int fillColor = Colors.parseColorOrDefault(vehicle != null ? vehicle.getFillColor() : null, DEFAULT_LINE_COLOR);

        View lineView = timelineView.findViewById(R.id.vLineBottom);
        if (lineView == null) lineView = timelineView.findViewById(R.id.vLineTop);
        if (lineView == null) lineView = timelineView.findViewById(R.id.vLineFull);

        View dotView = timelineView.findViewById(R.id.vStopDot);
        if (dotView != null) {
            if (stop.getStopStatus() == StopStatus.SKIPPED) dotView.setBackgroundResource(R.drawable.timeline_dot_cross);
            else dotView.setBackgroundResource(R.drawable.timeline_dot_solid);
        }

        if (lineView != null)
            ((GradientDrawable) lineView.getBackground().mutate()).setColor(fillColor);
    }

    private void bindPlatform(StopViewHolder vh, MarkerStop stop) {
        MarkerStopPlatform platform = stop.getPlatform();
        if (platform != null && platform.getPlatformName() != null) {
            vh.tvPlatform.setText(platform.getPlatformName());
            vh.sllPlatformContainer.setVisibility(View.VISIBLE);

            GradientDrawable gd = (GradientDrawable) vh.sllPlatformContainer.getBackground().mutate();
            boolean isPlatformGuessed = platform.getPercentage() != 100;
            if (isPlatformGuessed) {
                vh.tvPlatform.setTextColor(Color.GRAY);
                vh.tvPlatformLabel.setTextColor(Color.GRAY);
                gd.setStroke(2, Color.GRAY, 8, 8);
            }
        } else vh.sllPlatformContainer.setVisibility(View.GONE);
    }

    private void bindStopName(StopViewHolder vh, MarkerStop stop) {
        SpannableStringBuilder builder = new SpannableStringBuilder(stop.getStopName());

        int iconRes = getStopIconResource(stop);
        if (iconRes != 0) appendStopIcon(vh, builder, iconRes);

        vh.tvStopName.setText(builder);
        vh.tvStopName.setSelected(true);
    }

    private void bindStopSubtitle(StopViewHolder vh, MarkerStop stop) {
        if (vh.tvStopSubtitle == null) return;
        if (stop.getStopStatus() == StopStatus.UNSCHEDULED) {
            vh.tvStopSubtitle.setVisibility(View.VISIBLE);
            vh.tvStopSubtitle.setText(R.string.unscheduled_stop);
            vh.tvStopSubtitle.setTextColor(Color.parseColor("#FFB300"));
        } else if (stop.getStopStatus() == StopStatus.SKIPPED) {
            vh.tvStopSubtitle.setVisibility(View.VISIBLE);
            vh.tvStopSubtitle.setText(R.string.skipped_stop);
            vh.tvStopSubtitle.setTextColor(Color.RED);
        } else {
            vh.tvStopSubtitle.setVisibility(View.GONE);
        }
    }

    private int getStopIconResource(MarkerStop stop) {
        if (stop.cantPickup()) return R.drawable.icon_logout;
        if (stop.cantDropOff()) return R.drawable.icon_login;
        return 0;
    }

    private void appendStopIcon(StopViewHolder vh, SpannableStringBuilder builder, int iconRes) {
        builder.append("  ");
        Drawable d = ContextCompat.getDrawable(vh.tvStopName.getContext(), iconRes);
        if (d != null) {
            d.mutate();
            d.setColorFilter(new PorterDuffColorFilter(MaterialColors.getColor(vh.tvStopName, com.google.android.material.R.attr.colorOnSurface), PorterDuff.Mode.SRC_IN));
            int size = (int) (vh.tvStopName.getTextSize() * 1.2f);
            d.setBounds(0, 0, size, size);
            builder.setSpan(new ImageSpan(d, ImageSpan.ALIGN_BOTTOM), builder.length() - 1, builder.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
    }

    private void bindArrivalTime(StopViewHolder vh, MarkerStop stop) {
        MarkerStandardized vehicle = stop.getVehicle();
        if (stop.isDepartureStop()) {
            vh.tvArrivingTime.setVisibility(View.GONE);
            vh.tvScheduledArrivingTime.setVisibility(View.GONE);
            vh.ivArrivingTimeIcon.setVisibility(View.GONE);
            return;
        }

        Time arrivalTime = stop.getArrivalTime() != null ? stop.getArrivalTime() : (stop.isDestinationStop() ? stop.getDepartureTime() : null);
        if (arrivalTime != null && (vehicle.isTrain() || stop.isDestinationStop())) {
            vh.tvArrivingTime.setVisibility(View.VISIBLE);
            vh.tvArrivingTime.setText(Time.formatHHmm(arrivalTime));
            vh.tvArrivingTime.setTextColor(stop.isOnLive() ? COLOR_GREEN : getDefaultTextColor(vh));
            vh.ivArrivingTimeIcon.setVisibility(View.VISIBLE);
            bindOnLive(vh.ivArrivingTimeIcon, stop);

            if (stop.getDelay() != null && stop.getDelay() != 0) {
                Time scheduledTime = stop.isLate() ? Time.calculateTimeWithoutDelay(arrivalTime, stop.getDelay()) : Time.calculateTimeWithoutAdvance(arrivalTime, stop.getDelay());
                vh.tvScheduledArrivingTime.setVisibility(View.VISIBLE);
                vh.tvScheduledArrivingTime.setText(Time.formatHHmm(scheduledTime));
                vh.tvScheduledArrivingTime.setPaintFlags(vh.tvScheduledArrivingTime.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                vh.tvScheduledArrivingTime.setTextColor(stop.getDelayColor());
            } else {
                vh.tvScheduledArrivingTime.setVisibility(View.GONE);
            }
        } else {
            vh.tvArrivingTime.setVisibility(View.GONE);
            vh.tvScheduledArrivingTime.setVisibility(View.GONE);
            vh.ivArrivingTimeIcon.setVisibility(View.GONE);
        }
    }

    private void bindAtStopTime(StopViewHolder vh, MarkerStop stop) {
        MarkerStandardized vehicle = stop.getVehicle();
        if (!vehicle.isTrain() || stop.isDestinationStop() || stop.isDepartureStop()) {
            vh.tvAtStopTime.setVisibility(View.GONE);
            return;
        }
        Long atStopMinutes = stop.getAtStopTime();
        if (atStopMinutes != null && atStopMinutes >= 0) {
            vh.tvAtStopTime.setVisibility(View.VISIBLE);
            vh.tvAtStopTime.setText(atStopMinutes + "min d'arrêt");
            vh.tvAtStopTime.setTextColor(Color.GRAY);
        } else {
            vh.tvAtStopTime.setVisibility(View.GONE);
        }
    }

    private void bindDepartureTime(StopViewHolder vh, MarkerStop stop) {
        if (stop.isDestinationStop()) {
            vh.tvDepartureTime.setVisibility(View.GONE);
            vh.tvScheduledDepartureTime.setVisibility(View.GONE);
            vh.ivDepartureTimeIcon.setVisibility(View.GONE);
            return;
        }

        Time departureTime = stop.getDepartureTime();
        if (departureTime != null) {
            vh.tvDepartureTime.setVisibility(View.VISIBLE);
            vh.tvDepartureTime.setText(Time.formatHHmm(departureTime));
            vh.tvDepartureTime.setTextColor(stop.isOnLive() ? COLOR_GREEN : getDefaultTextColor(vh));
            bindOnLive(vh.ivDepartureTimeIcon, stop);

            if (stop.getDelay() != null && stop.getDelay() != 0) {
                Time scheduledTime = stop.isLate() ? Time.calculateTimeWithoutDelay(departureTime, stop.getDelay()) : Time.calculateTimeWithoutAdvance(departureTime, stop.getDelay());
                vh.tvScheduledDepartureTime.setVisibility(View.VISIBLE);
                vh.tvScheduledDepartureTime.setText(Time.formatHHmm(scheduledTime));
                vh.tvScheduledDepartureTime.setPaintFlags(vh.tvScheduledDepartureTime.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                vh.tvScheduledDepartureTime.setTextColor(stop.getDelayColor());
            } else {
                vh.tvScheduledDepartureTime.setVisibility(View.GONE);
            }
        } else {
            vh.tvDepartureTime.setText("??:??");
            vh.tvScheduledDepartureTime.setVisibility(View.GONE);
            vh.ivDepartureTimeIcon.setVisibility(View.GONE);
        }
    }

    private void bindOnLive(ImageView ivTimeIcon, MarkerStop stop) {
        if (stop.isOnLive()) {
            ivTimeIcon.setImageResource(R.drawable.icon_sensors);
            ivTimeIcon.setColorFilter(COLOR_GREEN);
        } else {
            ivTimeIcon.setImageResource(R.drawable.icon_no_sensors);
            ivTimeIcon.setColorFilter(Color.WHITE);
        }
    }

    private void bindDelay(StopViewHolder vh, MarkerStop stop) {
        if (vh.vfTime != null) {
            vh.vfTime.stopFlipping();
            vh.vfTime.setDisplayedChild(0);
        }
        if (stop.getDelay() == null || stop.getDelay() == 0) {
            vh.tvDelay.setVisibility(View.GONE);
            return;
        }

        vh.tvDelay.setVisibility(View.VISIBLE);
        vh.tvDelay.setText(stop.getDelayStatusText());
        vh.tvDelay.setPaintFlags(vh.tvDelay.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
        vh.tvDelay.setTextColor(stop.getDelayColor());
        if (vh.vfTime != null) vh.vfTime.startFlipping();
    }

    private int getDefaultTextColor(StopViewHolder vh) {
        return MaterialColors.getColor(vh.tvDepartureTime, com.google.android.material.R.attr.colorOnSurface);
    }
}
