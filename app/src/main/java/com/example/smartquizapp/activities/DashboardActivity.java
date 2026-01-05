package com.example.smartquizapp.activities;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.smartquizapp.R;
import com.example.smartquizapp.database.DBHelper;
import com.example.smartquizapp.utils.SessionManager;

import java.util.ArrayList;

public class DashboardActivity extends AppCompatActivity {

    TextView txtWelcome, txtScore;
    // New TextViews added for stats
    TextView txtTotalQuiz, txtPassedQuiz, txtAvgScore;

    String username;
    DBHelper dbHelper;
    SessionManager sessionManager;

    Spinner spinnerCategories;
    Button btnStartQuiz, btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        dbHelper = new DBHelper(this);
        sessionManager = new SessionManager(this);

        txtWelcome = findViewById(R.id.txtWelcome);
        txtScore = findViewById(R.id.txtScore);
        spinnerCategories = findViewById(R.id.spinnerCategories);
        btnStartQuiz = findViewById(R.id.btnPlayAgain);
        btnLogout = findViewById(R.id.btnLogout);

        // Initialize new TextViews
        txtTotalQuiz = findViewById(R.id.txtTotalQuiz);
        txtPassedQuiz = findViewById(R.id.txtPassedQuiz);
        txtAvgScore = findViewById(R.id.txtAvgScore);

        username = getIntent().getStringExtra("username");
        if (username == null) {
            username = sessionManager.getUsername();
        }

        txtWelcome.setText("Welcome, " + username);
        int lastScore = dbHelper.getLastScore(username);
        txtScore.setText("Last Score: " + lastScore);

        // Load user statistics
        loadUserStatistics(username);
        // End of new code for user statistics

        loadCategoriesIntoSpinner();

        btnStartQuiz.setOnClickListener(v -> {
            String category = spinnerCategories.getSelectedItem().toString();
            Intent intent = new Intent(DashboardActivity.this, QuizActivity.class);
            intent.putExtra("username", username);
            intent.putExtra("category", category); // pass selected category
            startActivity(intent);
            finish();
        });

        btnLogout.setOnClickListener(v -> {
            sessionManager.clearSession();
            Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    // New method to load and display user statistics
    private void loadUserStatistics(String username) {
        // DBHelper db is already initialized as dbHelper in onCreate.
        // Reusing dbHelper here to avoid creating a new instance.

        int total = dbHelper.getTotalQuizzes(username);
        int passed = dbHelper.getPassedQuizzes(username);
        double avg = dbHelper.getAverageScore(username);

        txtTotalQuiz.setText("" + total);
        txtPassedQuiz.setText("" + passed);
        txtAvgScore.setText("" + String.format("%.2f", avg));
    }

    private void loadCategoriesIntoSpinner() {
        Cursor cursor = dbHelper.getAllCategories();
        ArrayList<String> categories = new ArrayList<>();
        while (cursor.moveToNext()) {
            categories.add(cursor.getString(0));
        }
        cursor.close();

        if (categories.isEmpty()) {
            // fallback if DB empty
            categories.add("General Knowledge");
            categories.add("Programming");
            categories.add("Networking");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategories.setAdapter(adapter);
    }
}