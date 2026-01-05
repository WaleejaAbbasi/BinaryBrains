package com.example.smartquizapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.smartquizapp.R;
import com.example.smartquizapp.database.DBHelper;
import com.example.smartquizapp.utils.SessionManager;

public class LoginActivity extends AppCompatActivity {

    DBHelper dbHelper;
    EditText edtUsername, edtPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new DBHelper(this);
        edtUsername = findViewById(R.id.edtUsername);
        edtPassword = findViewById(R.id.edtPassword);

        findViewById(R.id.btnLogin).setOnClickListener(v -> login());
        findViewById(R.id.tvSignup).setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, SignupActivity.class)));
        findViewById(R.id.tvForgotPassword).setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, ResetPasswordActivity.class)));
    }

    private void login() {
        String username = edtUsername.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();

        if (!isValidEmail(username)) {
            edtUsername.setError("Invalid email format");
            return;
        }

        if (!isValidPassword(password)) {
            edtPassword.setError("Password must be at least 8 characters");
            return;
        }

        boolean valid = dbHelper.checkUser(username, password);
        if (valid) {
            SessionManager sessionManager = new SessionManager(getApplicationContext());
            sessionManager.saveUsername(username);

            Intent i = new Intent(LoginActivity.this, DashboardActivity.class);
            i.putExtra("username", username);
            startActivity(i);
            finish();
        } else {
            Toast.makeText(this, "Invalid credentials", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean isValidEmail(String email) {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    private boolean isValidPassword(String password) {
        return password.length() >= 8;
    }
}