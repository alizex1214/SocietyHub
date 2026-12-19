package com.example.societyhub.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import com.example.societyhub.R;
import com.example.societyhub.data.local.SessionManager;
import com.example.societyhub.data.repo.AuthRepository;
import com.example.societyhub.ui.main.MainActivity;

public class LoginActivity extends AppCompatActivity implements LoginContract.View {
    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;
    private LoginContract.Presenter presenter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        tilEmail = findViewById(R.id.til_email);
        tilPassword = findViewById(R.id.til_password);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        presenter = new LoginPresenter(this, new AuthRepository(this), new SessionManager(this));

        ((Button) findViewById(R.id.btn_login)).setOnClickListener(v ->
                presenter.onLoginClicked(text(etEmail), text(etPassword)));
        ((TextView) findViewById(R.id.tv_forgot)).setOnClickListener(v ->
                startActivity(new Intent(this, ForgotPasswordActivity.class)));
        ((TextView) findViewById(R.id.tv_register)).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private static String text(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString();
    }

    @Override public void clearErrors() { tilEmail.setError(null); tilPassword.setError(null); }
    @Override public void showEmailError(String msg) { tilEmail.setError(msg); }
    @Override public void showPasswordError(String msg) { tilPassword.setError(msg); }
    @Override public void showMessage(String msg) { Toast.makeText(this, msg, Toast.LENGTH_SHORT).show(); }

    @Override
    public void onLoginSuccess() {
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
    }
}
