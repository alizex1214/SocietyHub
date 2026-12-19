package com.example.societyhub.ui.main;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.List;

import com.example.societyhub.R;
import com.example.societyhub.data.local.SessionManager;
import com.example.societyhub.data.model.Society;
import com.example.societyhub.data.repo.SocietyRepository;

/** Grid of tiles. Students and Society Admins see different tiles. */
public class DashboardFragment extends Fragment {

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle state) {
        SessionManager session = new SessionManager(requireContext());
        SocietyRepository repo = new SocietyRepository(requireContext());
        int unread = repo.countUnread(session.getUserId());

        ((TextView) v.findViewById(R.id.tv_welcome)).setText("Welcome, " + session.getName());
        TextView sub = v.findViewById(R.id.tv_unread);
        if (session.isAdmin()) {
            String name = repo.getSocietyName(session.getSocietyId());
            int members = repo.getMembers(session.getSocietyId()).size();
            sub.setText("Admin of " + name + "  |  " + members + " members  |  " + unread + " unread");
        } else {
            List<Society> mine = repo.getSocieties(session.getUserId(), true, false);
            sub.setText("Joined " + mine.size() + " societies  |  " + unread + " unread notifications");
        }

        // {label, icon drawable name, colour}
        String[][] tiles;
        int[] targets;
        if (session.isAdmin()) {
            tiles = new String[][]{
                    {"Broadcast", "ic_feed", "#1F3A5F"}, {"Post Update", "ic_edit", "#EF8A00"},
                    {"Society Members", "ic_group", "#00897B"}, {"Notifications", "ic_notifications", "#3949AB"},
                    {"Profile", "ic_person", "#546E7A"}};
            targets = new int[]{R.id.nav_broadcast, R.id.nav_post, R.id.nav_society_members, R.id.nav_notifications, R.id.nav_profile};
        } else {
            tiles = new String[][]{
                    {"Broadcast", "ic_feed", "#1F3A5F"}, {"My Societies", "ic_star", "#EF8A00"},
                    {"Join Society", "ic_add", "#00897B"}, {"Notifications", "ic_notifications", "#3949AB"},
                    {"Profile", "ic_person", "#546E7A"}};
            targets = new int[]{R.id.nav_broadcast, R.id.nav_my_societies, R.id.nav_join, R.id.nav_notifications, R.id.nav_profile};
        }

        GridLayout grid = v.findViewById(R.id.grid);
        int margin = (int) (6 * getResources().getDisplayMetrics().density);
        for (int k = 0; k < tiles.length; k++) {
            View tile = LayoutInflater.from(requireContext()).inflate(R.layout.item_tile, grid, false);
            ImageView icon = tile.findViewById(R.id.iv_icon);
            icon.setImageResource(getResources().getIdentifier(tiles[k][1], "drawable", requireContext().getPackageName()));
            icon.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(tiles[k][2])));
            ((TextView) tile.findViewById(R.id.tv_label)).setText(tiles[k][0]);

            boolean lastOdd = (k == tiles.length - 1) && tiles.length % 2 == 1;   // last tile spans the full row
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED),
                    GridLayout.spec(GridLayout.UNDEFINED, lastOdd ? 2 : 1, 1f));
            lp.width = 0;
            lp.setMargins(margin, margin, margin, margin);
            tile.setLayoutParams(lp);

            final int target = targets[k];
            tile.setOnClickListener(x -> ((MainActivity) requireActivity()).navigateTo(target));
            grid.addView(tile);
        }
    }
}
