package oday.alqarra.gazapos_odayalqarra.ui;

import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

import oday.alqarra.gazapos_odayalqarra.R;

public final class PosTextAdapter extends RecyclerView.Adapter<PosTextAdapter.RowHolder> {
    public interface OnRowClickListener {
        void onRowClick(Row row);

        boolean onRowLongClick(Row row);
    }

    public static final class Row {
        public final long id;
        public final String title;
        public final String subtitle;
        public final String badge;

        public Row(long id, String title, String subtitle, String badge) {
            this.id = id;
            this.title = title;
            this.subtitle = subtitle;
            this.badge = badge;
        }
    }

    private final Context context;
    private final OnRowClickListener listener;
    private final List<Row> rows = new ArrayList<>();

    public PosTextAdapter(Context context, OnRowClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void submitRows(List<Row> newRows) {
        rows.clear();
        rows.addAll(newRows);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RowHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        MaterialCardView card = new MaterialCardView(context);
        RecyclerView.LayoutParams cardParams = new RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        int margin = Ui.dimension(context, R.dimen.space_small);
        cardParams.setMargins(0, margin / 2, 0, margin / 2);
        card.setLayoutParams(cardParams);
        card.setCardBackgroundColor(context.getColor(R.color.color_surface));
        card.setRadius(Ui.dimension(context, R.dimen.space_small));
        card.setStrokeColor(context.getColor(R.color.color_background));
        card.setStrokeWidth(1);

        LinearLayout contents = new LinearLayout(context);
        contents.setOrientation(LinearLayout.HORIZONTAL);
        contents.setGravity(Gravity.CENTER_VERTICAL);
        contents.setPadding(Ui.dimension(context, R.dimen.card_padding),
                Ui.dimension(context, R.dimen.card_padding),
                Ui.dimension(context, R.dimen.card_padding),
                Ui.dimension(context, R.dimen.card_padding));

        LinearLayout labels = new LinearLayout(context);
        labels.setOrientation(LinearLayout.VERTICAL);
        TextView title = Ui.text(context, "", R.dimen.text_body);
        title.setTypeface(null, Typeface.BOLD);
        TextView subtitle = Ui.text(context, "", R.dimen.text_small);
        subtitle.setTextColor(context.getColor(R.color.color_muted));
        labels.addView(title);
        labels.addView(subtitle);
        contents.addView(labels, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        TextView badge = Ui.text(context, "", R.dimen.text_small);
        badge.setTextColor(context.getColor(R.color.color_low_stock));
        contents.addView(badge);
        card.addView(contents);
        return new RowHolder(card, title, subtitle, badge);
    }

    @Override
    public void onBindViewHolder(@NonNull RowHolder holder, int position) {
        Row row = rows.get(position);
        holder.title.setText(row.title);
        holder.subtitle.setText(row.subtitle);
        holder.badge.setText(row.badge);
        Ui.setVisible(holder.badge, row.badge != null && !row.badge.isEmpty());
        holder.itemView.setOnClickListener(view -> listener.onRowClick(row));
        holder.itemView.setOnLongClickListener(view -> listener.onRowLongClick(row));
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    static final class RowHolder extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView subtitle;
        final TextView badge;

        RowHolder(View itemView, TextView title, TextView subtitle, TextView badge) {
            super(itemView);
            this.title = title;
            this.subtitle = subtitle;
            this.badge = badge;
        }
    }
}
