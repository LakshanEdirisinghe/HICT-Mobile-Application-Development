package edu.lakshaned.lab1_javabasics;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.database.Cursor;
import android.widget.Toast;

import java.util.List;

public class UsersActivity extends AppCompatActivity {

    private static final String TAG = "RoomLab";

    private RecyclerView recyclerViewUsers;
    private UserAdapter userAdapter;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_users);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.activity_users), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        // Initialize RecyclerView
        recyclerViewUsers = findViewById(R.id.recyclerViewUsers);

        recyclerViewUsers.setLayoutManager(
                new LinearLayoutManager(this)
        );

        // Create and set Adapter
        userAdapter = new UserAdapter(user -> {

            AppDatabase.databaseExecutor.execute(() -> {

                AppDatabase.getInstance(getApplicationContext())
                        .userDao().delete(user);

                Log.d(TAG, "Deleted user: " + user.name);

                loadUsers();

            });

        });
        recyclerViewUsers.setAdapter(userAdapter);

        // Initialize Buttons
        Button btnAddJohn = findViewById(R.id.btnAddJohn);
        Button btnClearAll = findViewById(R.id.btnClearAll);
        Button btnReadProvider = findViewById(R.id.btnReadProvider);

        // Add John Button
        btnAddJohn.setOnClickListener(v -> {

            AppDatabase.databaseExecutor.execute(() -> {

                long id = AppDatabase
                        .getInstance(getApplicationContext())
                        .userDao()
                        .insert(new UserRecord("John"));

                Log.d(TAG, "John inserted, id = " + id);

                loadUsers();
            });

        });

        // Clear All Button
        btnClearAll.setOnClickListener(v -> {

            AppDatabase.databaseExecutor.execute(() -> {

                int deletedCount = AppDatabase
                        .getInstance(getApplicationContext())
                        .userDao()
                        .deleteAll();

                Log.d(TAG, "Deleted users = " + deletedCount);

                loadUsers();
            });

        });

        btnReadProvider.setOnClickListener(v -> {

            AppDatabase.databaseExecutor.execute(() -> {

                int count = 0;

                try (Cursor cursor = getContentResolver().query(
                        UserProvider.CONTENT_URI,
                        null,
                        null,
                        null,
                        null)) {

                    if (cursor != null) {

                        int nameIndex = cursor.getColumnIndexOrThrow("name");

                        while (cursor.moveToNext()) {

                            String name = cursor.getString(nameIndex);

                            Log.d(TAG, "Provider User: " + name);

                            count++;
                        }
                    }

                } catch (Exception e) {

                    Log.e(TAG, "Provider query failed", e);
                }

                final int finalCount = count;

                runOnUiThread(() -> Toast.makeText(
                        UsersActivity.this,
                        "Provider returned " + finalCount + " rows",
                        Toast.LENGTH_SHORT
                ).show());

            });

        });



    }

    // Load users from database
    private void loadUsers() {

        AppDatabase.databaseExecutor.execute(() -> {

            // Read users from database (Background Thread)
            List<UserRecord> users = AppDatabase
                    .getInstance(getApplicationContext())
                    .userDao()
                    .getAll();

            Log.d(TAG, "Loaded users = " + users.size());

            // Update RecyclerView (Main Thread)
            runOnUiThread(() -> {
                userAdapter.setUsers(users);
            });

        });

    }
//    private void loadUsers() {
//
//        Log.d(TAG, "Starting database query on MAIN THREAD");
//
//        List<UserRecord> users = AppDatabase
//                .getInstance(getApplicationContext())
//                .userDao()
//                .getAll();
//
//        Log.d(TAG, "Loaded users = " + users.size());
//
//        userAdapter.setUsers(users);
//    }

    @Override
    protected void onResume() {
        super.onResume();

        loadUsers();
    }
}