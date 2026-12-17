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

public class MainActivity extends Activity {

    LinearLayout taskContainer;
    TextView taskCount;
    ArrayList<CheckBox> tasks = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        taskContainer = findViewById(R.id.taskContainer);
        taskCount = findViewById(R.id.taskCount);
        Button addButton = findViewById(R.id.addTaskButton);

        addTask("Complete college assignment");
        addTask("Practice Java programming");
        addTask("Read for 30 minutes");

        addButton.setOnClickListener(v -> showAddTaskDialog());
    }

    private void showAddTaskDialog() {

        EditText input = new EditText(this);
        input.setHint("Enter your task");
        input.setPadding(30, 20, 30, 20);

        new AlertDialog.Builder(this)
                .setTitle("Add New Task")
                .setMessage("What do you need to do?")
                .setView(input)
                .setPositiveButton("Add", (dialog, which) -> {

                    String task = input.getText().toString().trim();

                    if (!task.isEmpty()) {
                        addTask(task);
                        Toast.makeText(this,
                                "Task added successfully!",
                                Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this,
                                "Please enter a task",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void addTask(String taskName) {

        CheckBox checkBox = new CheckBox(this);

        checkBox.setText(taskName);
        checkBox.setTextSize(15);
        checkBox.setTextColor(Color.rgb(48, 52, 74));
        checkBox.setButtonTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(102, 88, 211)));

        checkBox.setPadding(20, 12, 20, 12);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);

        params.bottomMargin = 12;

        checkBox.setBackgroundColor(Color.WHITE);

        taskContainer.addView(checkBox, params);
        tasks.add(checkBox);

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

        updateTaskCount();
    }

    private void updateTaskCount() {

        int completed = 0;

        for (CheckBox task : tasks) {
            if (task.isChecked()) {
                completed++;
            }
        }

        taskCount.setText(
                completed + " of " + tasks.size() + " tasks completed");
    }
}
