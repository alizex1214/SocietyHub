package com.example.societyhub.ui.broadcast;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import com.example.societyhub.R;
import com.example.societyhub.data.model.Broadcast;

public class BroadcastAdapter extends RecyclerView.Adapter<BroadcastAdapter.VH> {
    private final List<Broadcast> items;

    public BroadcastAdapter(List<Broadcast> items) { this.items = items; }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_broadcast, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Broadcast b = items.get(position);
        h.society.setText(b.societyName);
        h.type.setText(b.isEvent() ? "EVENT" : "NEWS");
        h.type.setTextColor(androidx.core.content.ContextCompat.getColor(h.itemView.getContext(), b.isEvent() ? R.color.event : R.color.news));
        h.title.setText(b.title);
        h.body.setText(b.body);
        h.time.setText("Posted " + b.createdAt);
        if (b.isEvent()) {
            h.meta.setVisibility(View.VISIBLE);
            h.meta.setText("Date: " + b.eventDate + "   |   Location: " + b.location);
        } else {
            h.meta.setVisibility(View.GONE);
        }

        // Popup menu on the ⋮ button
        h.more.setOnClickListener(v -> {
            PopupMenu pm = new PopupMenu(v.getContext(), v);
            pm.inflate(R.menu.menu_event_popup);
            pm.setOnMenuItemClickListener(mi -> {
                if (mi.getItemId() == R.id.pop_interested) {
                    Toast.makeText(v.getContext(), "Saved: " + b.title, Toast.LENGTH_SHORT).show();
                } else if (mi.getItemId() == R.id.pop_share) {
                    Intent send = new Intent(Intent.ACTION_SEND);
                    send.setType("text/plain");
                    send.putExtra(Intent.EXTRA_TEXT, b.societyName + ": " + b.title + (b.isEvent() ? " on " + b.eventDate + " at " + b.location : ""));
                    v.getContext().startActivity(Intent.createChooser(send, "Share"));
                }
                return true;
            });
            pm.show();
        });
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final TextView society, type, title, body, meta, time;
        final View more;
        VH(View v) {
            super(v);
            society = v.findViewById(R.id.tv_society);
            type = v.findViewById(R.id.tv_type);
            title = v.findViewById(R.id.tv_title);
            body = v.findViewById(R.id.tv_body);
            meta = v.findViewById(R.id.tv_meta);
            time = v.findViewById(R.id.tv_time);
            more = v.findViewById(R.id.btn_more);
        }
    }
}
