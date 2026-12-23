
package com.example.mytasks;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends Activity {

    LinearLayout taskContainer;
    TextView taskCount;
    ArrayList<CheckBox> tasks = new ArrayList<>();

    ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        taskContainer = findViewById(R.id.taskContainer);
        taskCount = findViewById(R.id.taskCount);
        Button addButton = findViewById(R.id.addTaskButton);

        apiService = RetrofitClient.getApiService();

        taskCount.setText("Connecting to server...");

        fetchTasks();

        addButton.setOnClickListener(v -> showAddTaskDialog());
    }

    // GET API: Check API connection
    private void fetchTasks() {

        apiService.getTasks().enqueue(new Callback<List<Task>>() {

            @Override
            public void onResponse(
                    Call<List<Task>> call,
                    Response<List<Task>> response) {

                if (response.isSuccessful() && response.body() != null) {

                    // Start with an empty task list
                    taskContainer.removeAllViews();
                    tasks.clear();
                    updateTaskCount();

                    Toast.makeText(
                            MainActivity.this,
                            "Connected! Add your own tasks.",
                            Toast.LENGTH_SHORT
                    ).show();

                } else {

                    taskCount.setText("Unable to connect");

                    Toast.makeText(
                            MainActivity.this,
                            "Server error: " + response.code(),
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }

            @Override
            public void onFailure(Call<List<Task>> call, Throwable t) {

                taskCount.setText("Connection failed");

                Toast.makeText(
                        MainActivity.this,
                        "Network error: " + t.getMessage(),
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    // Add task dialog
    private void showAddTaskDialog() {

        EditText input = new EditText(this);
        input.setHint("Enter your task");
        input.setPadding(30, 20, 30, 20);

        new AlertDialog.Builder(this)
                .setTitle("Add New Task")
                .setMessage("What do you need to do?")
                .setView(input)
                .setPositiveButton("Add", (dialog, which) -> {

                    String taskName = input.getText().toString().trim();

                    if (!taskName.isEmpty()) {
                        sendTaskToAPI(taskName);
                    } else {
                        Toast.makeText(
                                this,
                                "Please enter a task",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // POST API: Send new task
    private void sendTaskToAPI(String taskName) {

        Task newTask = new Task();
        newTask.setUserId(1);
        newTask.setTitle(taskName);
        newTask.setCompleted(false);

        apiService.createTask(newTask).enqueue(new Callback<Task>() {

            @Override
            public void onResponse(
                    Call<Task> call,
                    Response<Task> response) {

                if (response.isSuccessful() && response.body() != null) {

                    addTask(taskName, false);

                    Toast.makeText(
                            MainActivity.this,
                            "Task added successfully!",
                            Toast.LENGTH_SHORT
                    ).show();

                } else {

                    Toast.makeText(
                            MainActivity.this,
                            "Unable to add task: " + response.code(),
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }

            @Override
            public void onFailure(Call<Task> call, Throwable t) {

                Toast.makeText(
                        MainActivity.this,
                        "Failed to add task: " + t.getMessage(),
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    // Display task with delete option
    private void addTask(String taskName, boolean completed) {

        LinearLayout taskRow = new LinearLayout(this);
        taskRow.setOrientation(LinearLayout.HORIZONTAL);
        taskRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
        taskRow.setBackgroundColor(Color.WHITE);
        taskRow.setPadding(12, 4, 12, 4);

        LinearLayout.LayoutParams rowParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);

        rowParams.bottomMargin = 12;

        CheckBox checkBox = new CheckBox(this);
        checkBox.setText(taskName);
        checkBox.setTextSize(15);
        checkBox.setTextColor(Color.rgb(48, 52, 74));
        checkBox.setButtonTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(102, 88, 211)));

        LinearLayout.LayoutParams checkParams =
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        1);

        checkBox.setOnCheckedChangeListener((button, checked) -> {

            if (checked) {
                checkBox.setPaintFlags(
                        checkBox.getPaintFlags()
                                | Paint.STRIKE_THRU_TEXT_FLAG);
            } else {
                checkBox.setPaintFlags(
                        checkBox.getPaintFlags()
                                & (~Paint.STRIKE_THRU_TEXT_FLAG));
            }

            updateTaskCount();
        });

        taskRow.addView(checkBox, checkParams);

        Button deleteButton = new Button(this);
        deleteButton.setText("Delete");
        deleteButton.setTextSize(11);
        deleteButton.setTextColor(Color.WHITE);
        deleteButton.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(210, 75, 75)));

        taskRow.addView(deleteButton);

        deleteButton.setOnClickListener(v -> {

            new AlertDialog.Builder(this)
                    .setTitle("Delete Task")
                    .setMessage("Are you sure you want to delete this task?")
                    .setPositiveButton("Delete", (dialog, which) -> {

                        taskContainer.removeView(taskRow);
                        tasks.remove(checkBox);
                        updateTaskCount();

                        Toast.makeText(
                                this,
                                "Task deleted!",
                                Toast.LENGTH_SHORT
                        ).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        taskContainer.addView(taskRow, rowParams);
        tasks.add(checkBox);

        checkBox.setChecked(completed);

        updateTaskCount();
    }

    // Update completed task count
    private void updateTaskCount() {

        int completed = 0;

        for (CheckBox task : tasks) {
            if (task.isChecked()) {
                completed++;
            }
        }

        taskCount.setText(
                completed + " of " + tasks.size()
                        + " tasks completed");
    }
}
