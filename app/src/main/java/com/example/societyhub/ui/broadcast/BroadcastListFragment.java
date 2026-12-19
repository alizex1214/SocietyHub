package com.example.societyhub.ui.broadcast;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import com.example.societyhub.R;
import com.example.societyhub.data.local.SessionManager;
import com.example.societyhub.data.model.Broadcast;
import com.example.societyhub.data.repo.SocietyRepository;

public class BroadcastListFragment extends Fragment {
    private static final String ARG_ONLY_JOINED = "only_joined";

    public static BroadcastListFragment newInstance(boolean onlyJoined) {
        BroadcastListFragment f = new BroadcastListFragment();
        Bundle b = new Bundle();
        b.putBoolean(ARG_ONLY_JOINED, onlyJoined);
        f.setArguments(b);
        return f;
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        return inflater.inflate(R.layout.fragment_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle state) {
        boolean onlyJoined = requireArguments().getBoolean(ARG_ONLY_JOINED, false);
        long uid = new SessionManager(requireContext()).getUserId();
        List<Broadcast> items = new SocietyRepository(requireContext()).getBroadcasts(uid, onlyJoined);
        RecyclerView rv = v.findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(new BroadcastAdapter(items));
        TextView empty = v.findViewById(R.id.tv_empty);
        empty.setText(onlyJoined ? "No posts yet.\nJoin a society to see its updates here." : "No broadcasts yet");
        empty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
