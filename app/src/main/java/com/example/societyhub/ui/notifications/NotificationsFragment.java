package com.example.societyhub.ui.notifications;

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
import com.example.societyhub.data.model.NotificationItem;
import com.example.societyhub.data.repo.SocietyRepository;

public class NotificationsFragment extends Fragment {

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        return inflater.inflate(R.layout.fragment_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle state) {
        SocietyRepository repo = new SocietyRepository(requireContext());
        long uid = new SessionManager(requireContext()).getUserId();
        List<NotificationItem> items = repo.getNotifications(uid);
        RecyclerView rv = v.findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(new NotificationAdapter(items, repo));
        TextView empty = v.findViewById(R.id.tv_empty);
        empty.setText("No notifications yet");
        empty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
