package com.example.societyhub.ui.society;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import com.example.societyhub.R;
import com.example.societyhub.data.local.SessionManager;
import com.example.societyhub.data.model.Member;
import com.example.societyhub.data.repo.SocietyRepository;

/** Society Admin page: everyone who joined my society. Long-press for the context menu. */
public class SocietyMembersFragment extends Fragment {
    private MemberAdapter adapter;
    private SocietyRepository repo;
    private int societyId;
    private TextView empty;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        return inflater.inflate(R.layout.fragment_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle state) {
        repo = new SocietyRepository(requireContext());
        societyId = new SessionManager(requireContext()).getSocietyId();
        List<Member> items = repo.getMembers(societyId);
        adapter = new MemberAdapter(items);

        RecyclerView rv = v.findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);
        empty = v.findViewById(R.id.tv_empty);
        empty.setText("No members yet");
        empty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        Member m = adapter == null ? null : adapter.getSelectedMember();
        if (m == null) return super.onContextItemSelected(item);

        int id = item.getItemId();
        if (id == R.id.ctx_email) {
            startActivity(new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + m.email)));
        } else if (id == R.id.ctx_copy) {
            ClipboardManager cm = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("email", m.email));
            Toast.makeText(requireContext(), "Email copied", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.ctx_remove) {
            if ("Admin".equals(m.role)) {
                Toast.makeText(requireContext(), "You can't remove an admin", Toast.LENGTH_SHORT).show();
            } else {
                repo.removeMember(m.id, societyId);
                adapter.removeSelected();
                if (adapter.getItemCount() == 0) empty.setVisibility(View.VISIBLE);
                Toast.makeText(requireContext(), m.name + " removed from society", Toast.LENGTH_SHORT).show();
            }
        } else {
            return super.onContextItemSelected(item);
        }
        return true;
    }
}
