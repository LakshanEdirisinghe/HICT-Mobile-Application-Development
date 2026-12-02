package edu.lakshaned.lab1_javabasics;

import android.os.Bundle;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "Week1Lab";

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Log.i(TAG, "Hello from my first app!");

        // Variables
        String name = "Lakshan";
        int age = 15;
        Log.i(TAG, "Name: " + name + ", Age: " + age);

        // If
        if (age >= 18) {
            Log.i(TAG, "Adult");
        } else {
            Log.i(TAG, "Minor");
        }
        // Loop
        for (int i = 1; i <= 3; i++) {
            Log.i(TAG, "Count: " + i);
        }

        List<TaskItem> tasks = new ArrayList<>();
        tasks.add(new TaskItem(1, "Install Android Studio"));

        tasks.add(new TaskItem(2, "Create my first project"));
        tasks.add(new TaskItem(3, "Run the app on the emulator"));
        tasks.add(new TaskItem(4, "Learn Java"));

        // Mark the first task as done
        tasks.get(0).markCompleted();
        tasks.get(1).markCompleted();

        // Show every task
        Log.i(TAG, "--- My Tasks ---");
        for (TaskItem task : tasks) {
            Log.i(TAG, task.getSummary());
        }

        // Count the done tasks
        int doneCount = 0;
        for (TaskItem task : tasks) {
            if (task.isCompleted()) {
                doneCount = doneCount + 1;
            }
        }
        Log.i(TAG, "Done tasks: " + doneCount);
    }
}