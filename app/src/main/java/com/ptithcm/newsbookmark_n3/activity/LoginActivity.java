package com.ptithcm.newsbookmark_n3.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.ptithcm.newsbookmark_n3.R;

public class LoginActivity extends AppCompatActivity {
    public static final String PREFS_NAME = "login_check";
    public static final String KEY_REMEMBER_LOGIN = "remember_login";
    public static final String PREFS_ACCOUNTS = "user_account";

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
        findViewById(R.id.tvDangKy).setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void init() {
        edtUsername = findViewById(R.id.edtUsername);
        edtPassword = findViewById(R.id.edtPassword);
        cbRemember = findViewById(R.id.cbRemember);
    }

    private boolean checkLogin() {
        SharedPreferences preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        if (preferences.getBoolean(KEY_REMEMBER_LOGIN, false)) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return true;
        }
        return false;
    }

    private void login() {
        String username = edtUsername.getText().toString().trim();
        String password = edtPassword.getText().toString();
        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ tài khoản và mật khẩu!", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences accounts = getSharedPreferences(PREFS_ACCOUNTS, MODE_PRIVATE);
        String savedPass = accounts.getString(username, null);
        if ((username.equals("admin") && password.equals("123456")) || password.equals(savedPass)) {
            SharedPreferences preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            preferences.edit().putBoolean(KEY_REMEMBER_LOGIN, cbRemember.isChecked()).apply();
            startActivity(new Intent(this, MainActivity.class));
            finish();
        } else {
            Toast.makeText(this, "Tài khoản hoặc mật khẩu chưa đúng!", Toast.LENGTH_SHORT).show();
        }
    }
}
