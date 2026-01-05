package com.example.smartquizapp.activities;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.smartquizapp.R;
import com.example.smartquizapp.database.DBHelper;

public class ResetPasswordActivity extends AppCompatActivity {

    DBHelper dbHelper;
    EditText edtUsername, edtNickname, edtNewPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        dbHelper = new DBHelper(this);

        edtUsername = findViewById(R.id.edtUsername);
        edtNickname = findViewById(R.id.edtNickname);
        edtNewPassword = findViewById(R.id.edtNewPassword);

        findViewById(R.id.btnReset).setOnClickListener(v -> reset());
    }

    private void reset() {
        String username = edtUsername.getText().toString().trim();
        String nickname = edtNickname.getText().toString().trim();
        String newPassword = edtNewPassword.getText().toString().trim();

        if (!isValidEmail(username)) {
            edtUsername.setError("Invalid email format");
            return;
        }

        if (!isValidPassword(newPassword)) {
            edtNewPassword.setError("Password must be at least 8 characters");
            return;
        }

        boolean success = dbHelper.resetPassword(username, nickname, newPassword);

        if (success) {
            Toast.makeText(this, "Password updated", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Wrong username or nickname", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean isValidEmail(String email) {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    private boolean isValidPassword(String password) {
        return password.length() >= 8;
    }
}