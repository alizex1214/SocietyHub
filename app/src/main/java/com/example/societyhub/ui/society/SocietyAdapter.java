package com.example.societyhub.ui.society;

import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import com.example.societyhub.R;
import com.example.societyhub.data.model.Society;

/** Used by "Join Society" (button visible) and "My Societies" (long-press context menu). */
public class SocietyAdapter extends RecyclerView.Adapter<SocietyAdapter.VH> {
    public interface Listener {
        void onJoinClicked(Society society, int position);
        void onItemClicked(Society society);
    }

    private final List<Society> items;
    private final boolean joinMode;
    private final Listener listener;
    private int selected = RecyclerView.NO_POSITION;

    public SocietyAdapter(List<Society> items, boolean joinMode, Listener listener) {
        this.items = items;
        this.joinMode = joinMode;
        this.listener = listener;
    }

    @Nullable
    public Society getSelected() { return selected >= 0 && selected < items.size() ? items.get(selected) : null; }

    public void removeAt(int pos) {
        if (pos >= 0 && pos < items.size()) { items.remove(pos); notifyItemRemoved(pos); }
    }

    public void removeSelected() { removeAt(selected); selected = RecyclerView.NO_POSITION; }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_society, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Society s = items.get(position);
        h.current = s;
        h.emoji.setText(s.name.substring(0, 1).toUpperCase());
        h.name.setText(s.name);
        h.desc.setText(s.description);
        h.count.setText(s.memberCount + " members");

        h.join.setVisibility(joinMode ? View.VISIBLE : View.GONE);
        h.join.setOnClickListener(v -> listener.onJoinClicked(s, h.getBindingAdapterPosition()));
        h.itemView.setOnClickListener(v -> listener.onItemClicked(s));
        h.itemView.setOnLongClickListener(v -> { selected = h.getBindingAdapterPosition(); return false; });
        h.menuEnabled = !joinMode;
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder implements View.OnCreateContextMenuListener {
        final TextView emoji, name, desc, count;
        final Button join;
        Society current;
        boolean menuEnabled;

        VH(View v) {
            super(v);
            emoji = v.findViewById(R.id.tv_emoji);
            name = v.findViewById(R.id.tv_name);
            desc = v.findViewById(R.id.tv_desc);
            count = v.findViewById(R.id.tv_count);
            join = v.findViewById(R.id.btn_join);
            v.setOnCreateContextMenuListener(this);
        }

        @Override
        public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo info) {
            if (!menuEnabled) return;
            if (current != null) menu.setHeaderTitle(current.name);
            new MenuInflater(v.getContext()).inflate(R.menu.menu_society_context, menu);
        }
    }
}
