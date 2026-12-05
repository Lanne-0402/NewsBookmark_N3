package com.ptithcm.newsbookmark_n3.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.ptithcm.newsbookmark_n3.R;

public class LoginActivity extends AppCompatActivity {
    public static final String PREFS_NAME = "login_check";
    public static final String KEY_REMEMBER_LOGIN = "remember_login";

    private EditText edtUsername, edtPassword;
    private CheckBox cbRemember;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (checkLogin()) {
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets safe = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime());
            view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
            return insets;
        });

        init();
        Button btnLogin = findViewById(R.id.btnLogin);
        btnLogin.setOnClickListener(view -> login());
    }

    private void init() {
        edtUsername = findViewById(R.id.edtUsername);
        edtPassword = findViewById(R.id.edtPassword);
        cbRemember = findViewById(R.id.cbRemember);
        clearErrorOnChange(edtUsername);
        clearErrorOnChange(edtPassword);
    }

    private void clearErrorOnChange(EditText editText) {
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
                editText.setError(null);
            }

            @Override
            public void afterTextChanged(Editable text) {
            }
        });
    }

    private boolean checkLogin() {
        SharedPreferences preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        if (preferences.getBoolean(KEY_REMEMBER_LOGIN, false)) {
            openMainActivity();
            return true;
        }
        return false;
    }

    private void login() {
        String username = edtUsername.getText().toString().trim();
        String password = edtPassword.getText().toString();
        if (username.isEmpty()) {
            edtUsername.setError(getString(R.string.username_required));
            edtUsername.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            edtPassword.setError(getString(R.string.password_required));
            edtPassword.requestFocus();
            return;
        }

        // Tài khoản minh họa giống project LoginShareReference.
        if (!"admin".equals(username) || !"123456".equals(password)) {
            edtPassword.setError(getString(R.string.login_invalid));
            edtPassword.requestFocus();
            return;
        }

        getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit()
                .putBoolean(KEY_REMEMBER_LOGIN, cbRemember.isChecked()).apply();
        openMainActivity();
    }

    private void openMainActivity() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
