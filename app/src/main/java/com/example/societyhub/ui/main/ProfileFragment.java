package com.example.societyhub.ui.main;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.societyhub.R;
import com.example.societyhub.data.local.SessionManager;
import com.example.societyhub.data.model.User;
import com.example.societyhub.data.repo.AuthRepository;
import com.example.societyhub.data.repo.SocietyRepository;

public class ProfileFragment extends Fragment {

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle state) {
        SessionManager session = new SessionManager(requireContext());
        User u = new AuthRepository(requireContext()).getUser(session.getUserId());
        SocietyRepository repo = new SocietyRepository(requireContext());
        if (u != null) {
            ((TextView) v.findViewById(R.id.tv_avatar)).setText(u.name.substring(0, 1).toUpperCase());
            ((TextView) v.findViewById(R.id.tv_name)).setText(u.name);
            ((TextView) v.findViewById(R.id.tv_email)).setText(u.email);
            ((TextView) v.findViewById(R.id.tv_student_id)).setText("ID: " + u.studentId);
            ((TextView) v.findViewById(R.id.tv_department)).setText("Department: " + u.department);
            String role = u.isAdmin()
                    ? "Account: Society Admin of " + repo.getSocietyName(u.societyId)
                    : "Account: Student  |  " + repo.getSocieties(u.id, true, false).size() + " societies joined";
            ((TextView) v.findViewById(R.id.tv_role)).setText(role);
        }
        Switch sw = v.findViewById(R.id.sw_notifications);
        sw.setChecked(session.areNotificationsEnabled());
        sw.setOnCheckedChangeListener((b, checked) -> session.setNotificationsEnabled(checked));

        v.findViewById(R.id.btn_logout).setOnClickListener(x -> ((MainActivity) requireActivity()).confirmLogout());
    }
}
