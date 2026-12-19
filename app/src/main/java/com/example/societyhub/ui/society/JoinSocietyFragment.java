package com.example.societyhub.ui.society;

import android.os.Bundle;
import android.view.LayoutInflater;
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

/** Student page: societies the user has NOT joined yet, each with a Join button. */
public class JoinSocietyFragment extends Fragment {

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        return inflater.inflate(R.layout.fragment_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle state) {
        SocietyRepository repo = new SocietyRepository(requireContext());
        long uid = new SessionManager(requireContext()).getUserId();
        List<Society> items = repo.getSocieties(uid, false, true);

        TextView empty = v.findViewById(R.id.tv_empty);
        empty.setText("You have joined every society.");
        empty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);

        RecyclerView rv = v.findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        final SocietyAdapter[] holder = new SocietyAdapter[1];
        holder[0] = new SocietyAdapter(items, true, new SocietyAdapter.Listener() {
            @Override public void onJoinClicked(Society s, int position) {
                if (repo.join(uid, s)) {
                    holder[0].removeAt(position);
                    Toast.makeText(requireContext(), "Joined " + s.name, Toast.LENGTH_SHORT).show();
                    if (holder[0].getItemCount() == 0) empty.setVisibility(View.VISIBLE);
                }
            }
            @Override public void onItemClicked(Society s) {
                new AlertDialog.Builder(requireContext()).setTitle(s.name)
                        .setMessage(s.description + "\n\n" + s.memberCount + " members")
                        .setPositiveButton("OK", null).show();
            }
        });
        rv.setAdapter(holder[0]);
    }
}
