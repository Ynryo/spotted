package fr.ynryo.spotted.adapters;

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
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.color.MaterialColors;

import java.util.List;

import fr.ynryo.spotted.R;
import fr.ynryo.spotted.genericMarkerDatas.MarkerStandardized;
import fr.ynryo.spotted.genericMarkerDatas.MarkerStop;
import fr.ynryo.spotted.genericMarkerDatas.MarkerStopPlatform;
import fr.ynryo.spotted.genericMarkerDatas.StopStatus;
import fr.ynryo.spotted.utils.Time;

/**
 * Stops adapter for recycler view
 */
public class StopsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int COLOR_GREEN = Color.rgb(15, 150, 40);
    private static final int TYPE_STOP = 0;
    private static final int TYPE_EMPTY = 1;

    private final List<MarkerStop> stops;

    /**
     * Constructor
     *
     * @param stops the list of stops
     */
    public StopsAdapter(List<MarkerStop> stops) {
        this.stops = stops;
    }

    private static int getTimelineLayout(MarkerStop stop) {
        if (stop == null) return R.layout.timeline_intermediate_stop;
        if (stop.isDepartureStop()) return R.layout.timeline_first_stop;
        if (stop.isDestinationStop()) return R.layout.timeline_last_stop;
        return R.layout.timeline_intermediate_stop;
    }

    private static class StopViewHolder extends RecyclerView.ViewHolder {
        final View sllPlatformContainer;
        final TextView tvPlatform, tvPlatformLabel, tvStopName, tvStopSubtitle, tvDepartureTime, tvScheduledDepartureTime, tvAtStopTime, tvArrivingTime, tvScheduledArrivingTime, tvDelay;
        final ImageView ivArrivingTimeIcon, ivDepartureTimeIcon;
        final ViewFlipper vfTime;
        final FrameLayout flTimeline;

        StopViewHolder(View itemView) {
            super(itemView);
            sllPlatformContainer = itemView.findViewById(R.id.llPlatformContainer);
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
        return stops.isEmpty() ? TYPE_EMPTY : TYPE_STOP;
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
        if (getItemViewType(position) == TYPE_EMPTY) {
            bindEmptyViewHolder(holder);
            return;
        }

        MarkerStop stop = stops.get(position);
        bindStopViewHolder((StopViewHolder) holder, stop);
    }

    /**
     * Get item count
     *
     * @return the item count
     */
    @Override
    public int getItemCount() {
        return stops.isEmpty() ? 1 : stops.size();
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

    // ========== STOP ITEM ==========
    private RecyclerView.ViewHolder createStopViewHolder(ViewGroup parent) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.vehicle_stop_details, parent, false);
        return new StopViewHolder(view);
    } //inflate item stop

    private void bindStopViewHolder(StopViewHolder vh, MarkerStop stop) { //distribute data
        bindTimeline(vh, stop);
        bindPlatform(vh, stop);
        bindStopName(vh, stop);
        bindStopSubtitle(vh, stop);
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
        int fillColor = Color.parseColor(vehicle.getFillColor() != null ? vehicle.getFillColor() : "#424242");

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
