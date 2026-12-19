package com.example.societyhub.ui.auth;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import com.example.societyhub.R;
import com.example.societyhub.data.model.User;
import com.example.societyhub.data.repo.AuthRepository;
import com.example.societyhub.util.Validator;

public class RegisterActivity extends AppCompatActivity {
    private TextInputLayout tilName, tilEmail, tilStudentId, tilPassword, tilConfirm;
    private TextInputEditText etName, etEmail, etStudentId, etPassword, etConfirm;
    private Spinner spDepartment, spSociety;
    private RadioGroup rgAccount;
    private View llSociety;
    private CheckBox cbTerms;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        tilName = findViewById(R.id.til_name);
        tilEmail = findViewById(R.id.til_email);
        tilStudentId = findViewById(R.id.til_student_id);
        tilPassword = findViewById(R.id.til_password);
        tilConfirm = findViewById(R.id.til_confirm);
        etName = findViewById(R.id.et_name);
        etEmail = findViewById(R.id.et_email);
        etStudentId = findViewById(R.id.et_student_id);
        etPassword = findViewById(R.id.et_password);
        etConfirm = findViewById(R.id.et_confirm);
        spDepartment = findViewById(R.id.sp_department);
        spSociety = findViewById(R.id.sp_society);
        rgAccount = findViewById(R.id.rg_account);
        llSociety = findViewById(R.id.ll_society);
        cbTerms = findViewById(R.id.cb_terms);

        spDepartment.setAdapter(spinnerAdapter(R.array.departments));
        spSociety.setAdapter(spinnerAdapter(R.array.society_names));

        // Society picker is only needed for Society Admin accounts
        rgAccount.setOnCheckedChangeListener((g, id) ->
                llSociety.setVisibility(id == R.id.rb_admin ? View.VISIBLE : View.GONE));

        ((Button) findViewById(R.id.btn_register)).setOnClickListener(v -> attemptRegister());
        ((TextView) findViewById(R.id.tv_login)).setOnClickListener(v -> finish());
    }

    private ArrayAdapter<CharSequence> spinnerAdapter(int arrayRes) {
        ArrayAdapter<CharSequence> a = ArrayAdapter.createFromResource(this, arrayRes, android.R.layout.simple_spinner_item);
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return a;
    }

    private static String text(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }

    private void attemptRegister() {
        String name = text(etName), email = text(etEmail), sid = text(etStudentId);
        String pw = etPassword.getText() == null ? "" : etPassword.getText().toString();
        String confirm = etConfirm.getText() == null ? "" : etConfirm.getText().toString();

        tilName.setError(null); tilEmail.setError(null); tilStudentId.setError(null);
        tilPassword.setError(null); tilConfirm.setError(null);

        boolean ok = true;
        if (!Validator.isNotBlank(name)) { tilName.setError("Full name is required"); ok = false; }
        if (!Validator.isEmail(email)) { tilEmail.setError("Enter a valid email address"); ok = false; }
        if (!Validator.isStudentId(sid)) { tilStudentId.setError("4-15 letters, digits or dashes"); ok = false; }
        if (!Validator.isStrongPassword(pw)) { tilPassword.setError("Min 6 chars, with a letter and a digit"); ok = false; }
        if (!pw.equals(confirm)) { tilConfirm.setError("Passwords do not match"); ok = false; }
        if (!cbTerms.isChecked()) { Toast.makeText(this, "Please accept the terms", Toast.LENGTH_SHORT).show(); ok = false; }
        if (!ok) return;

        boolean admin = rgAccount.getCheckedRadioButtonId() == R.id.rb_admin;
        String role = admin ? User.ROLE_ADMIN : User.ROLE_STUDENT;
        int societyId = spSociety.getSelectedItemPosition() + 1;   // society ids are 1..7 in the same order as the array

        boolean created = new AuthRepository(this).register(name, email, sid,
                String.valueOf(spDepartment.getSelectedItem()), role, admin ? societyId : 0, pw);
        if (!created) {
            tilEmail.setError("An account with this email already exists");
            return;
        }
        Toast.makeText(this, "Account created. Please log in.", Toast.LENGTH_LONG).show();
        finish();
    }
}
