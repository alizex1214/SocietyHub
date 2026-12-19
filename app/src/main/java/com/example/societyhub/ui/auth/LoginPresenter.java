package com.example.societyhub.ui.auth;

import com.example.societyhub.data.local.SessionManager;
import com.example.societyhub.data.model.User;
import com.example.societyhub.data.repo.AuthRepository;
import com.example.societyhub.util.Validator;

public class LoginPresenter implements LoginContract.Presenter {
    private final LoginContract.View view;
    private final AuthRepository auth;
    private final SessionManager session;

    public LoginPresenter(LoginContract.View view, AuthRepository auth, SessionManager session) {
        this.view = view;
        this.auth = auth;
        this.session = session;
    }

    @Override
    public void onLoginClicked(String email, String password) {
        email = email == null ? "" : email.trim();
        password = password == null ? "" : password;
        view.clearErrors();

        boolean valid = true;
        if (!Validator.isEmail(email)) { view.showEmailError("Enter a valid email address"); valid = false; }
        if (password.isEmpty()) { view.showPasswordError("Password is required"); valid = false; }
        if (!valid) return;

        User user = auth.login(email, password);
        if (user == null) {
            view.showMessage("Invalid email or password");
            return;
        }
        session.saveSession(user);
        view.onLoginSuccess();
    }
}
