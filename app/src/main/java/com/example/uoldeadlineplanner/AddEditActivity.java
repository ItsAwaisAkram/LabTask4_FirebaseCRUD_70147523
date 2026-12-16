package com.example.uoldeadlineplanner;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class AddEditActivity extends AppCompatActivity {

    private EditText etTitle, etCourse, etDueDate;
    private Spinner spPriority;
    private CheckBox cbCompleted;
    private DatabaseReference userTasksRef;
    private String existingTaskId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            finish();
            return;
        }

        String uid = currentUser.getUid();
        userTasksRef = FirebaseDatabase.getInstance()
                .getReference("users")
                .child(uid)
                .child("tasks");

        etTitle = findViewById(R.id.etTaskTitle);
        etCourse = findViewById(R.id.etCourseCode);
        etDueDate = findViewById(R.id.etDueDate);
        spPriority = findViewById(R.id.spPriority);
        cbCompleted = findViewById(R.id.cbCompleted);
        Button btnSave = findViewById(R.id.btnSaveTask);

        String[] priorities = {"High", "Medium", "Low"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                priorities
        );
        spPriority.setAdapter(adapter);

        existingTaskId = getIntent().getStringExtra("taskId");
        if (existingTaskId != null) {
            setTitle("Edit Deadline");
            etTitle.setText(getIntent().getStringExtra("title"));
            etCourse.setText(getIntent().getStringExtra("courseCode"));
            etDueDate.setText(getIntent().getStringExtra("dueDate"));
            cbCompleted.setChecked(getIntent().getBooleanExtra("completed", false));
            String priority = getIntent().getStringExtra("priority");
            if (priority != null) {
                int pos = adapter.getPosition(priority);
                if (pos >= 0) {
                    spPriority.setSelection(pos);
                }
            }
        } else {
            setTitle("Add Deadline");
        }

        btnSave.setOnClickListener(v -> saveTask());
    }

    private void saveTask() {
        String title = etTitle.getText().toString().trim();
        String course = etCourse.getText().toString().trim();
        String dueDate = etDueDate.getText().toString().trim();
        String priority = spPriority.getSelectedItem().toString();
        boolean completed = cbCompleted.isChecked();

        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(course) || TextUtils.isEmpty(dueDate)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String id = (existingTaskId != null) ? existingTaskId : userTasksRef.push().getKey();
        if (id == null) {
            Toast.makeText(this, "Could not generate task ID", Toast.LENGTH_SHORT).show();
            return;
        }

        StudyTask task = new StudyTask(id, title, course, dueDate, priority, completed);
        userTasksRef.child(id).setValue(task)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Task saved", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    String msg = (e.getMessage() != null) ? e.getMessage() : "Unknown error";
                    Toast.makeText(this, "Error: " + msg, Toast.LENGTH_SHORT).show();
                });
    }
}