package com.example.societyhub.ui.broadcast;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import com.example.societyhub.R;

/** Broadcast page with tabs: All Societies | My Societies (TabLayout + ViewPager2). */
public class BroadcastFragment extends Fragment {

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        return inflater.inflate(R.layout.fragment_broadcast, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle state) {
        ViewPager2 pager = v.findViewById(R.id.view_pager);
        TabLayout tabs = v.findViewById(R.id.tab_layout);
        pager.setAdapter(new FragmentStateAdapter(this) {
            @NonNull @Override public Fragment createFragment(int position) {
                return BroadcastListFragment.newInstance(position == 1);
            }
            @Override public int getItemCount() { return 2; }
        });
        new TabLayoutMediator(tabs, pager, (tab, pos) -> tab.setText(pos == 0 ? "All Societies" : "My Societies")).attach();
    }
}
