package com.example.societyhub.ui.society;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import com.example.societyhub.R;
import com.example.societyhub.data.local.SessionManager;
import com.example.societyhub.data.model.Society;
import com.example.societyhub.data.repo.SocietyRepository;

/** Societies the user has joined. Tap = details, long-press = context menu (View / Leave). */
public class MySocietiesFragment extends Fragment {
    private SocietyAdapter adapter;
    private SocietyRepository repo;
    private SessionManager session;
    private TextView empty;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        return inflater.inflate(R.layout.fragment_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle state) {
        repo = new SocietyRepository(requireContext());
        session = new SessionManager(requireContext());
        List<Society> items = repo.getSocieties(session.getUserId(), true, false);

        empty = v.findViewById(R.id.tv_empty);
        empty.setText("You haven't joined any society yet.\nOpen \"Join Society\" to find one!");
        empty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);

        adapter = new SocietyAdapter(items, false, new SocietyAdapter.Listener() {
            @Override public void onJoinClicked(Society s, int position) { }
            @Override public void onItemClicked(Society s) { showDetails(s); }
        });
        RecyclerView rv = v.findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);
    }

    private void showDetails(Society s) {
        new AlertDialog.Builder(requireContext()).setTitle(s.name)
                .setMessage(s.description + "\n\n" + s.memberCount + " members")
                .setPositiveButton("OK", null).show();
    }

    // Context menu (long-press a society)
    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        Society s = adapter == null ? null : adapter.getSelected();
        if (s == null) return super.onContextItemSelected(item);

        if (item.getItemId() == R.id.ctx_view_society) {
            showDetails(s);
        } else if (item.getItemId() == R.id.ctx_leave_society) {
            if (session.isAdmin() && s.id == session.getSocietyId()) {
                Toast.makeText(requireContext(), "Admins can't leave the society they manage", Toast.LENGTH_SHORT).show();
                return true;
            }
            new AlertDialog.Builder(requireContext())
                    .setTitle("Leave " + s.name + "?")
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Leave", (d, w) -> {
                        repo.leave(session.getUserId(), s.id);
                        adapter.removeSelected();
                        if (adapter.getItemCount() == 0) empty.setVisibility(View.VISIBLE);
                        Toast.makeText(requireContext(), "You left " + s.name, Toast.LENGTH_SHORT).show();
                    }).show();
        } else {
            return super.onContextItemSelected(item);
        }
        return true;
    }
}
