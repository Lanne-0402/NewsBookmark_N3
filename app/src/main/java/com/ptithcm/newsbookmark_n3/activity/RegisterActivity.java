package com.ptithcm.newsbookmark_n3.activity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.ptithcm.newsbookmark_n3.R;

public class RegisterActivity extends AppCompatActivity {
    private EditText edtRegUsername, edtRegPassword, edtRegConfirmPassword;
    private Button btnRegister;
    private TextView tvBackToLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets safe = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime());
            v.setPadding(safe.left, safe.top, safe.right, safe.bottom);
            return insets;
        });
        edtRegUsername = findViewById(R.id.edtRegUsername);
        edtRegPassword = findViewById(R.id.edtRegPassword);
        edtRegConfirmPassword = findViewById(R.id.edtRegConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);

        tvBackToLogin.setOnClickListener(v -> finish());
        btnRegister.setOnClickListener(v -> register());
    }

    private void register() {
        String username = edtRegUsername.getText().toString().trim();
        String password = edtRegPassword.getText().toString();
        String confirm = edtRegConfirmPassword.getText().toString();

        if(username.isEmpty() || password.isEmpty() || confirm.isEmpty()){
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
            return;
        }

        if(!password.equals(confirm)){
            Toast.makeText(this, "Mật khẩu nhập lại không khớp!", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences account = getSharedPreferences(LoginActivity.PREFS_ACCOUNTS, MODE_PRIVATE);
        if(username.equals("admin") || account.contains(username)) {
            Toast.makeText(this, "Tài khoản này đã tồn tại!", Toast.LENGTH_SHORT).show();
            return;
        }
        account.edit().putString(username, password).apply();
        Toast.makeText(this, "Đăng ký thành công! Vui lòng đăng nhập.", Toast.LENGTH_SHORT).show();
        finish();
    }
}