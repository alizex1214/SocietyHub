package com.example.societyhub.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import com.example.societyhub.R;
import com.example.societyhub.data.repo.AuthRepository;
import com.example.societyhub.util.Validator;

public class ForgotPasswordActivity extends AppCompatActivity {
    public static final String EXTRA_EMAIL = "extra_email";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        TextInputLayout til = findViewById(R.id.til_email);
        TextInputEditText et = findViewById(R.id.et_email);

        ((Button) findViewById(R.id.btn_send_code)).setOnClickListener(v -> {
            String email = et.getText() == null ? "" : et.getText().toString().trim();
            til.setError(null);
            if (!Validator.isEmail(email)) { til.setError("Enter a valid email address"); return; }

            String code = new AuthRepository(this).createResetCode(email);
            if (code == null) { til.setError("No account found with this email"); return; }

            // No backend: show the code on screen. A real app would email/SMS it.
            new AlertDialog.Builder(this)
                    .setTitle("Demo mode")
                    .setMessage("Your reset code is " + code + "\n\n(A real app would send this by email.)")
                    .setCancelable(false)
                    .setPositiveButton("Continue", (d, w) -> {
                        Intent i = new Intent(this, ResetPasswordActivity.class);
                        i.putExtra(EXTRA_EMAIL, email);
                        startActivity(i);
                        finish();
                    }).show();
        });
        ((TextView) findViewById(R.id.tv_back)).setOnClickListener(v -> finish());
    }
}
