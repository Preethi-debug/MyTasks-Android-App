
package com.example.mytasks;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends Activity {

    LinearLayout taskContainer;
    TextView taskCount;

    ArrayList<Task> taskItems = new ArrayList<>();

    ApiService apiService;
    SharedPreferences preferences;

    private static final String PREF_NAME = "MyTasksData";
    private static final String TASKS_KEY = "savedTasks";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        taskContainer = findViewById(R.id.taskContainer);
        taskCount = findViewById(R.id.taskCount);

        Button addButton = findViewById(R.id.addTaskButton);

        apiService = RetrofitClient.getApiService();

        preferences = getSharedPreferences(
                PREF_NAME, MODE_PRIVATE);

        loadTasks();

        fetchTasks();

        addButton.setOnClickListener(v -> showAddTaskDialog());
    }

    // Load saved tasks from local storage
    private void loadTasks() {

        String json = preferences.getString(TASKS_KEY, "");

        if (!json.isEmpty()) {

            try {
                Type type = new TypeToken<ArrayList<Task>>() {
                }.getType();

                ArrayList<Task> savedTasks =
                        new Gson().fromJson(json, type);

                if (savedTasks != null) {
                    taskItems = savedTasks;
                }

            } catch (Exception e) {
                taskItems = new ArrayList<>();
                Toast.makeText(this,
                        "Unable to load saved tasks",
                        Toast.LENGTH_SHORT).show();
            }
        }

        taskContainer.removeAllViews();

        for (Task task : taskItems) {
            displayTask(task);
        }

        updateTaskCount();
    }

    // Save tasks to local storage
    private void saveTasks() {

        String json = new Gson().toJson(taskItems);

        preferences.edit()
                .putString(TASKS_KEY, json)
                .apply();
    }

    // GET API: Check server connection without replacing local tasks
    private void fetchTasks() {

        apiService.getTasks().enqueue(new Callback<List<Task>>() {

            @Override
            public void onResponse(
                    Call<List<Task>> call,
                    Response<List<Task>> response) {

                if (response.isSuccessful()) {

                    Toast.makeText(
                            MainActivity.this,
                            "Server connected successfully",
                            Toast.LENGTH_SHORT
                    ).show();

                } else {

                    Toast.makeText(
                            MainActivity.this,
                            "Server error: " + response.code(),
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }

            @Override
            public void onFailure(
                    Call<List<Task>> call, Throwable t) {

                Toast.makeText(
                        MainActivity.this,
                        "Offline mode: Your tasks are saved locally",
                        Toast.LENGTH_SHORT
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

                    String taskName =
                            input.getText().toString().trim();

                    if (!taskName.isEmpty()) {
                        addNewTask(taskName);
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

    // Save locally first, then send to API
    private void addNewTask(String taskName) {

        Task newTask = new Task();

        newTask.setUserId(1);
        newTask.setId(
                (int) (System.currentTimeMillis() & 0x7fffffff));
        newTask.setTitle(taskName);
        newTask.setCompleted(false);

        taskItems.add(newTask);

        displayTask(newTask);
        saveTasks();
        updateTaskCount();

        ReminderHelper.scheduleReminder(this, newTask);

        Toast.makeText(
                this,
                "Task saved successfully!",
                Toast.LENGTH_SHORT
        ).show();

        sendTaskToAPI(newTask);
    }

    // POST API
    private void sendTaskToAPI(Task newTask) {

        apiService.createTask(newTask).enqueue(new Callback<Task>() {

            @Override
            public void onResponse(
                    Call<Task> call,
                    Response<Task> response) {

                if (!response.isSuccessful()) {
                    Toast.makeText(
                            MainActivity.this,
                            "Task saved locally. API error: "
                                    + response.code(),
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }

            @Override
            public void onFailure(
                    Call<Task> call, Throwable t) {

                Toast.makeText(
                        MainActivity.this,
                        "Task saved locally. API unavailable.",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    // Display task with checkbox and delete option
    private void displayTask(Task task) {

        LinearLayout taskRow = new LinearLayout(this);

        taskRow.setOrientation(LinearLayout.HORIZONTAL);
        taskRow.setGravity(Gravity.CENTER_VERTICAL);
        taskRow.setBackgroundColor(Color.WHITE);
        taskRow.setPadding(12, 4, 12, 4);

        LinearLayout.LayoutParams rowParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);

        rowParams.bottomMargin = 12;

        CheckBox checkBox = new CheckBox(this);

        checkBox.setText(task.getTitle());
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

        taskRow.addView(checkBox, checkParams);

        Button deleteButton = new Button(this);

        deleteButton.setText("Delete");
        deleteButton.setTextSize(11);
        deleteButton.setTextColor(Color.WHITE);

        deleteButton.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(210, 75, 75)));

        taskRow.addView(deleteButton);

        // Restore completion status before adding listener
        checkBox.setChecked(task.isCompleted());

        updateStrikeThrough(checkBox, task.isCompleted());

        checkBox.setOnCheckedChangeListener((button, checked) -> {

            task.setCompleted(checked);

            updateStrikeThrough(checkBox, checked);

            saveTasks();
            updateTaskCount();

            if (checked) {
                ReminderHelper.cancelReminder(this, task);
            } else {
                ReminderHelper.scheduleReminder(this, task);
            }
        });

        deleteButton.setOnClickListener(v -> {

            new AlertDialog.Builder(this)
                    .setTitle("Delete Task")
                    .setMessage(
                            "Are you sure you want to delete this task?")
                    .setPositiveButton("Delete", (dialog, which) -> {

                        ReminderHelper.cancelReminder(this, task);

                        taskContainer.removeView(taskRow);
                        taskItems.remove(task);

                        saveTasks();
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
    }

    // Strike-through completed tasks
    private void updateStrikeThrough(
            CheckBox checkBox, boolean completed) {

        if (completed) {
            checkBox.setPaintFlags(
                    checkBox.getPaintFlags()
                            | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            checkBox.setPaintFlags(
                    checkBox.getPaintFlags()
                            & (~Paint.STRIKE_THRU_TEXT_FLAG));
        }
    }

    // Update completed task count
    private void updateTaskCount() {

        int completed = 0;

        for (Task task : taskItems) {
            if (task.isCompleted()) {
                completed++;
            }
        }

        taskCount.setText(
                completed + " of " + taskItems.size()
                        + " tasks completed");
    }
}
