package com.example.societyhub.ui.auth;

/** MVP contract for the login screen. */
public interface LoginContract {
    interface View {
        void clearErrors();
        void showEmailError(String msg);
        void showPasswordError(String msg);
        void showMessage(String msg);
        void onLoginSuccess();
    }

    interface Presenter {
        void onLoginClicked(String email, String password);
    }
}
