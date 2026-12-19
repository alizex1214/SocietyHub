package com.example.societyhub.ui.society;

import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import com.example.societyhub.R;
import com.example.societyhub.data.model.Member;

public class MemberAdapter extends RecyclerView.Adapter<MemberAdapter.VH> {
    private final List<Member> items;
    private int selected = RecyclerView.NO_POSITION;

    public MemberAdapter(List<Member> items) { this.items = items; }

    @Nullable
    public Member getSelectedMember() {
        return selected >= 0 && selected < items.size() ? items.get(selected) : null;
    }

    public void removeSelected() {
        if (selected >= 0 && selected < items.size()) {
            items.remove(selected);
            notifyItemRemoved(selected);
            selected = RecyclerView.NO_POSITION;
        }
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_member, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Member m = items.get(position);
        h.current = m;
        h.avatar.setText(m.name.substring(0, 1).toUpperCase());
        h.name.setText(m.name);
        h.sub.setText(m.role + "  |  " + m.department);
        h.itemView.setOnLongClickListener(v -> { selected = h.getBindingAdapterPosition(); return false; });
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder implements View.OnCreateContextMenuListener {
        final TextView avatar, name, sub;
        Member current;

        VH(View v) {
            super(v);
            avatar = v.findViewById(R.id.tv_avatar);
            name = v.findViewById(R.id.tv_name);
            sub = v.findViewById(R.id.tv_sub);
            v.setOnCreateContextMenuListener(this);
        }

        @Override
        public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo info) {
            if (current != null) menu.setHeaderTitle(current.name);
            new MenuInflater(v.getContext()).inflate(R.menu.menu_member_context, menu);
        }
    }
}
