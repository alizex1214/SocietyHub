package com.example.societyhub.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import com.example.societyhub.R;
import com.example.societyhub.data.repo.AuthRepository;
import com.example.societyhub.util.Validator;

public class ResetPasswordActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        final String email = getIntent().getStringExtra(ForgotPasswordActivity.EXTRA_EMAIL);
        TextInputLayout tilCode = findViewById(R.id.til_code), tilPw = findViewById(R.id.til_password),
                tilConfirm = findViewById(R.id.til_confirm);
        TextInputEditText etCode = findViewById(R.id.et_code), etPw = findViewById(R.id.et_password),
                etConfirm = findViewById(R.id.et_confirm);

        ((Button) findViewById(R.id.btn_reset)).setOnClickListener(v -> {
            String code = etCode.getText() == null ? "" : etCode.getText().toString().trim();
            String pw = etPw.getText() == null ? "" : etPw.getText().toString();
            String confirm = etConfirm.getText() == null ? "" : etConfirm.getText().toString();
            tilCode.setError(null); tilPw.setError(null); tilConfirm.setError(null);

            boolean ok = true;
            if (code.length() != 6) { tilCode.setError("Enter the 6-digit code"); ok = false; }
            if (!Validator.isStrongPassword(pw)) { tilPw.setError("Min 6 chars, with a letter and a digit"); ok = false; }
            if (!pw.equals(confirm)) { tilConfirm.setError("Passwords do not match"); ok = false; }
            if (!ok || email == null) return;

            if (!new AuthRepository(this).resetPassword(email, code, pw)) {
                tilCode.setError("Invalid or expired code");
                return;
            }
            Toast.makeText(this, "Password updated. Please log in.", Toast.LENGTH_LONG).show();
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
    }
}
