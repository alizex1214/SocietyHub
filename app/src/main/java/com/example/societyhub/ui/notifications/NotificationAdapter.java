package com.example.societyhub.ui.notifications;

import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import com.example.societyhub.R;
import com.example.societyhub.data.model.NotificationItem;
import com.example.societyhub.data.repo.SocietyRepository;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.VH> {
    private final List<NotificationItem> items;
    private final SocietyRepository repo;

    public NotificationAdapter(List<NotificationItem> items, SocietyRepository repo) {
        this.items = items;
        this.repo = repo;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notification, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        NotificationItem n = items.get(position);
        h.title.setText(n.title);
        h.title.setTypeface(null, n.read ? Typeface.NORMAL : Typeface.BOLD);
        h.msg.setText(n.message + "  |  " + n.date);
        h.dot.setVisibility(n.read ? View.INVISIBLE : View.VISIBLE);
        h.itemView.setOnClickListener(v -> {
            int pos = h.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION || n.read) return;
            repo.markRead(n.id);
            n.read = true;
            notifyItemChanged(pos);
        });
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final TextView title, msg, dot;
        VH(View v) {
            super(v);
            title = v.findViewById(R.id.tv_title);
            msg = v.findViewById(R.id.tv_msg);
            dot = v.findViewById(R.id.tv_dot);
        }
    }
}
