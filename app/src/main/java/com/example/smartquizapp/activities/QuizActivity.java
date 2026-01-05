package com.example.smartquizapp.activities;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.smartquizapp.R;
import com.example.smartquizapp.database.DBHelper;
import com.example.smartquizapp.models.Question;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class QuizActivity extends AppCompatActivity {

    TextView timerText, txtQuestion, questionCounter;
    CountDownTimer countDownTimer;
    int timeLeft = 10;

    DBHelper dbHelper;
    RadioGroup optionsGroup;
    RadioButton option1, option2, option3, option4;
    Button btnNext;
    ImageView backBtn;

    ArrayList<Question> questionList;
    int currentQuestionIndex = 0;
    int score = 0;
    String username, category;

    private boolean answerChecked = false;
    private Handler handler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        handler = new Handler(Looper.getMainLooper());
        timerText = findViewById(R.id.timerText);
        txtQuestion = findViewById(R.id.txtQuestion);
        questionCounter = findViewById(R.id.question_counter);
        backBtn = findViewById(R.id.backBtn);

        optionsGroup = findViewById(R.id.optionsGroup);
        option1 = findViewById(R.id.opt1);
        option2 = findViewById(R.id.opt2);
        option3 = findViewById(R.id.opt3);
        option4 = findViewById(R.id.opt4);
        btnNext = findViewById(R.id.btnNext);

        username = getIntent().getStringExtra("username");
        category = getIntent().getStringExtra("category");
        if (category == null) category = "General Knowledge";

        dbHelper = new DBHelper(this);
        questionList = new ArrayList<>();

        loadQuestions();

        if (!questionList.isEmpty()) {
            showQuestion(currentQuestionIndex);
        } else {
            Toast.makeText(this, "No questions found for: " + category, Toast.LENGTH_LONG).show();
            finish(); // End activity if no questions
        }

        btnNext.setOnClickListener(v -> {
            if (optionsGroup.getCheckedRadioButtonId() == -1) {
                Toast.makeText(this, "Please select an option", Toast.LENGTH_SHORT).show();
            } else {
                checkAnswer();
            }
        });

        backBtn.setOnClickListener(v -> onBackPressed());
    }

    @Override
    public void onBackPressed() {
        finishQuiz("Quiz aborted! Your score: ");
    }

    private void startTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        timeLeft = 10;
        timerText.setText("Time: " + timeLeft + "s");

        countDownTimer = new CountDownTimer(10000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeft--;
                timerText.setText("Time: " + timeLeft + "s");
            }

            @Override
            public void onFinish() {
                timerText.setText("Time's up!");
                checkAnswer();
            }
        }.start();
    }

    private void loadQuestions() {
        Cursor cursor = dbHelper.getQuestionsByCategory(category);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                try {
                    String question = cursor.getString(cursor.getColumnIndexOrThrow("question"));
                    String o1 = cursor.getString(cursor.getColumnIndexOrThrow("option1"));
                    String o2 = cursor.getString(cursor.getColumnIndexOrThrow("option2"));
                    String o3 = cursor.getString(cursor.getColumnIndexOrThrow("option3"));
                    String o4 = cursor.getString(cursor.getColumnIndexOrThrow("option4"));
                    String answer = cursor.getString(cursor.getColumnIndexOrThrow("answer"));
                    questionList.add(new Question(question, o1, o2, o3, o4, answer));
                } catch (IllegalArgumentException e) {
                    // Column doesn't exist, handle error
                }
            }
            cursor.close();
        }
    }

    private void showQuestion(int index) {
        answerChecked = false;
        btnNext.setText("Submit");
        btnNext.setEnabled(true);
        optionsGroup.clearCheck();
        resetOptionStyles();

        if (index < questionList.size()) {
            Question q = questionList.get(index);
            questionCounter.setText("Question: " + (index + 1) + "/" + questionList.size());
            txtQuestion.setText(q.getQuestion());
            option1.setText(q.getOption1());
            option2.setText(q.getOption2());
            option3.setText(q.getOption3()); // Corrected bug
            option4.setText(q.getOption4());
            startTimer();
        }
    }

    private void resetOptionStyles() {
        List<RadioButton> options = Arrays.asList(option1, option2, option3, option4);
        for (RadioButton option : options) {
            option.setEnabled(true);
            option.setBackgroundResource(R.drawable.option_background);
            option.setTextColor(ContextCompat.getColor(this, R.color.black));
        }
    }

    private void checkAnswer() {
        if (answerChecked) return;
        answerChecked = true;
        btnNext.setEnabled(false);
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        Question currentQuestion = questionList.get(currentQuestionIndex);
        String correctAnswer = currentQuestion.getCorrectAnswer();
        int selectedId = optionsGroup.getCheckedRadioButtonId();

        RadioButton selectedButton = null;
        if(selectedId != -1) {
            selectedButton = findViewById(selectedId);
        }

        List<RadioButton> options = Arrays.asList(option1, option2, option3, option4);
        for (RadioButton option : options) {
            option.setEnabled(false);
            if (option.getText().toString().equals(correctAnswer)) {
                option.setBackgroundResource(R.drawable.option_background_correct);
                option.setTextColor(ContextCompat.getColor(this, R.color.white));
            } else if (option.getId() == selectedId) {
                option.setBackgroundResource(R.drawable.option_background_incorrect);
                option.setTextColor(ContextCompat.getColor(this, R.color.white));
            }
        }
        
        if (selectedButton != null && selectedButton.getText().toString().equals(correctAnswer)) {
            score++;
        }

        handler.postDelayed(this::loadNextQuestion, 2000);
    }

    private void loadNextQuestion() {
        currentQuestionIndex++;
        if (currentQuestionIndex < questionList.size()) {
            showQuestion(currentQuestionIndex);
        } else {
            finishQuiz("Quiz Completed! Your score: ");
        }
    }

    private void finishQuiz(String message) {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        handler.removeCallbacksAndMessages(null);
        dbHelper.saveScore(username, score, category);
        Intent intent = new Intent(QuizActivity.this, DashboardActivity.class);
        intent.putExtra("username", username);
        Toast.makeText(this, message + score, Toast.LENGTH_LONG).show();
        startActivity(intent);
        finish();
    }
}
