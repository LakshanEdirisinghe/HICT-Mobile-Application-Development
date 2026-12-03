package edu.lakshaned.lab1_javabasics;

import static edu.lakshaned.lab1_javabasics.DashboardActivity.STORAGE_TAG;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.CheckBox;

import edu.lakshaned.lab1_javabasics.AppDatabase;
import edu.lakshaned.lab1_javabasics.UserRecord;

import android.widget.CheckBox;

import android.media.AudioManager;
import android.media.ToneGenerator;

import android.content.Intent;
import android.content.SharedPreferences;

import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {


    private static final String TAG = "LifecycleTracker";



    private static final int COLOR_NORMAL = Color.parseColor("#6200EE");
    private static final int COLOR_PRESSED = Color.parseColor("#4CAF50");

    public static final String PREFS_NAME = "UserPrefs";
    public static final String KEY_USERNAME = "username";
    public static final String KEY_REMEMBER = "remember";

    private ToneGenerator toneGenerator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.mainLayout), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                });

        toneGenerator = new ToneGenerator(AudioManager.STREAM_MUSIC, 100);

        Log.d(TAG, "onCreate: Activity is being created");

        // Find Views
        ConstraintLayout mainLayout = findViewById(R.id.mainLayout);

        EditText editUsername = findViewById(R.id.editUsername);

        Button btnSave = findViewById(R.id.btnSave);

        CheckBox chkRemember = findViewById(R.id.chkRemember);

        // SharedPreferences
        SharedPreferences prefs = getSharedPreferences(
                PREFS_NAME,
                MODE_PRIVATE
        );

        // Load Saved Data
        boolean remember = prefs.getBoolean(KEY_REMEMBER, false);

        chkRemember.setChecked(remember);

        if (remember) {

            String savedUsername = prefs.getString(KEY_USERNAME, "");

            editUsername.setText(savedUsername);

            Toast.makeText(
                    this,
                    "Welcome back, " + savedUsername + "!",
                    Toast.LENGTH_SHORT
            ).show();
        }

        // Button Normal Color
        btnSave.setBackgroundColor(COLOR_NORMAL);

        // Save Button Click
        btnSave.setOnClickListener(v -> {

            String username = editUsername.getText().toString();

            String userName = username.trim();

            if (userName.isEmpty()) {
                userName = "Student";
            }

            // Save Remember-Me Data
            SharedPreferences.Editor editor = prefs.edit();

            if (chkRemember.isChecked()) {

                editor.putString(KEY_USERNAME, userName);
                editor.putBoolean(KEY_REMEMBER, true);

            } else {

                editor.remove(KEY_USERNAME);
                editor.putBoolean(KEY_REMEMBER, false);
            }

            boolean saved = editor.commit();

            Log.d(
                    STORAGE_TAG,
                    "Preferences saved: " + saved
            );

            // Toast Message
            Toast.makeText(
                    this,
                    "Hello " + userName,
                    Toast.LENGTH_SHORT
            ).show();

            // Button Color Change
            btnSave.setBackgroundColor(COLOR_PRESSED);

            new Handler(Looper.getMainLooper()).postDelayed(
                    () -> btnSave.setBackgroundColor(COLOR_NORMAL),
                    3000
            );

            // Play Sound
            toneGenerator.startTone(ToneGenerator.TONE_PROP_ACK, 400);

            // Create Green Text
            TextView result = new TextView(this);

            result.setId(View.generateViewId());

            result.setText("Profile Saved Successfully!");

            result.setTextColor(Color.parseColor("#2E7D32"));

            result.setTextSize(18);

            ConstraintLayout.LayoutParams params =
                    new ConstraintLayout.LayoutParams(
                            ConstraintLayout.LayoutParams.WRAP_CONTENT,
                            ConstraintLayout.LayoutParams.WRAP_CONTENT
                    );

            // Position Green Text below Remember-Me Checkbox
            params.topToBottom = R.id.chkRemember;

            params.startToStart = ConstraintLayout.LayoutParams.PARENT_ID;

            params.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID;

            params.topMargin = 48;

            mainLayout.addView(result, params);

            // Save User to Room Database (Background Thread)
            final String nameToSave = userName;

            AppDatabase.databaseExecutor.execute(() -> {

                UserDao dao = AppDatabase
                        .getInstance(getApplicationContext())
                        .userDao();

                int count = dao.countByName(nameToSave);

                if (count == 0) {

                    long insertedId = dao.insert(new UserRecord(nameToSave));

                    Log.d("RoomLab", "Inserted " + nameToSave + ", id = " + insertedId);

                } else {

                    Log.d("RoomLab", "Duplicate name not inserted: " + nameToSave);
                }
            });

            // Send Data to Dashboard
            Intent intent = new Intent(
                    MainActivity.this,
                    DashboardActivity.class
            );

            intent.putExtra("USER_NAME", userName);

            intent.putExtra("USER_AGE", 20);

            startActivity(intent);
        });
    }

    @Override
    protected void onStart() {
        super.onStart();

        Log.d(TAG, "onStart: Activity is becoming visible");
    }

    @Override
    protected void onResume() {
        super.onResume();

        Log.d(TAG, "onResume: Activity is in the foreground");
    }

    @Override
    protected void onPause() {
        super.onPause();

        Log.d(TAG, "onPause: Activity is losing focus");
    }

    @Override
    protected void onStop() {
        super.onStop();

        Log.d(TAG, "onStop: Activity is no longer visible");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        Log.d(TAG, "onDestroy: Activity is being destroyed");

        if (toneGenerator != null) {
            toneGenerator.release();
        }
    }
}