package com.example.societyhub.ui.broadcast;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import com.example.societyhub.R;
import com.example.societyhub.data.local.SessionManager;
import com.example.societyhub.data.repo.SocietyRepository;
import com.example.societyhub.ui.main.MainActivity;
import com.example.societyhub.util.Validator;

/** Society Admin only: publish a News update or an Event to the Broadcast page. */
public class PostBroadcastFragment extends Fragment {

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        return inflater.inflate(R.layout.fragment_post, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle state) {
        SessionManager session = new SessionManager(requireContext());
        SocietyRepository repo = new SocietyRepository(requireContext());

        ((android.widget.TextView) v.findViewById(R.id.tv_posting_as)).setText(
                "Posting as " + repo.getSocietyName(session.getSocietyId()));

        RadioGroup rgType = v.findViewById(R.id.rg_type);
        View llEvent = v.findViewById(R.id.ll_event);
        TextInputLayout tilTitle = v.findViewById(R.id.til_title), tilBody = v.findViewById(R.id.til_body),
                tilDate = v.findViewById(R.id.til_date), tilLocation = v.findViewById(R.id.til_location);
        TextInputEditText etTitle = v.findViewById(R.id.et_title), etBody = v.findViewById(R.id.et_body),
                etDate = v.findViewById(R.id.et_date), etLocation = v.findViewById(R.id.et_location);

        rgType.setOnCheckedChangeListener((g, id) -> llEvent.setVisibility(id == R.id.rb_event ? View.VISIBLE : View.GONE));

        etDate.setOnClickListener(x -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(requireContext(), (picker, y, m, d) ->
                    etDate.setText(String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)),
                    c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        v.findViewById(R.id.btn_post).setOnClickListener(x -> {
            boolean isEvent = rgType.getCheckedRadioButtonId() == R.id.rb_event;
            String title = str(etTitle), body = str(etBody), date = str(etDate), loc = str(etLocation);
            tilTitle.setError(null); tilBody.setError(null); tilDate.setError(null); tilLocation.setError(null);

            boolean ok = true;
            if (!Validator.isNotBlank(title)) { tilTitle.setError("Title is required"); ok = false; }
            if (body.length() < 10) { tilBody.setError("Write at least 10 characters"); ok = false; }
            if (isEvent) {
                String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
                if (date.isEmpty()) { tilDate.setError("Pick an event date"); ok = false; }
                else if (date.compareTo(today) < 0) { tilDate.setError("Date can't be in the past"); ok = false; }
                if (!Validator.isNotBlank(loc)) { tilLocation.setError("Location is required"); ok = false; }
            }
            if (!ok) return;

            repo.postBroadcast(session.getSocietyId(), session.getUserId(), isEvent ? "EVENT" : "NEWS",
                    title, body, isEvent ? date : "", isEvent ? loc : "");
            Toast.makeText(requireContext(), "Posted to Broadcast", Toast.LENGTH_SHORT).show();
            ((MainActivity) requireActivity()).navigateTo(R.id.nav_broadcast);
        });
    }

    private static String str(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }
}
