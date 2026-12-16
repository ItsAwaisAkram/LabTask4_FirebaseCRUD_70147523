package com.example.uoldeadlineplanner;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private final List<StudyTask> taskList = new ArrayList<>();
    private TaskAdapter adapter;
    private DatabaseReference userTasksRef;
    private ValueEventListener tasksListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            goToLogin();
            return;
        }

        userTasksRef = FirebaseDatabase.getInstance()
                .getReference("users")
                .child(currentUser.getUid())
                .child("tasks");

        RecyclerView rvTasks = findViewById(R.id.rvTasks);
        rvTasks.setLayoutManager(new LinearLayoutManager(this));

        adapter = new TaskAdapter(taskList, task -> {
            Intent intent = new Intent(MainActivity.this, AddEditActivity.class);
            intent.putExtra("taskId", task.getTaskId());
            intent.putExtra("title", task.getTitle());
            intent.putExtra("courseCode", task.getCourseCode());
            intent.putExtra("dueDate", task.getDueDate());
            intent.putExtra("priority", task.getPriority());
            intent.putExtra("completed", task.isCompleted());
            startActivity(intent);
        });
        rvTasks.setAdapter(adapter);

        FloatingActionButton fabAddTask = findViewById(R.id.fabAddTask);
        fabAddTask.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AddEditActivity.class))
        );

        Button btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            goToLogin();
        });

        attachSwipeToDelete(rvTasks);
        listenForTasks();
    }

    private void listenForTasks() {
        tasksListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                taskList.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    StudyTask task = child.getValue(StudyTask.class);
                    if (task != null) {
                        if (task.getTaskId() == null) {
                            task.setTaskId(child.getKey());
                        }
                        taskList.add(task);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity.this, "Database error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        };
        userTasksRef.addValueEventListener(tasksListener);
    }

    private void attachSwipeToDelete(RecyclerView rvTasks) {
        ItemTouchHelper.SimpleCallback simpleCallback = new ItemTouchHelper.SimpleCallback(
                0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT
        ) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView,
                                  @NonNull RecyclerView.ViewHolder viewHolder,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int pos = viewHolder.getAdapterPosition();
                if (pos < 0 || pos >= taskList.size()) {
                    return;
                }
                StudyTask deletedTask = taskList.get(pos);
                String taskId = deletedTask.getTaskId();
                if (taskId == null) {
                    adapter.notifyItemChanged(pos);
                    return;
                }

                userTasksRef.child(taskId).removeValue().addOnSuccessListener(unused -> {
                    Snackbar.make(rvTasks, "Deadline deleted", Snackbar.LENGTH_LONG)
                            .setAction("UNDO", v -> userTasksRef.child(taskId).setValue(deletedTask))
                            .show();
                });
            }
        };
        new ItemTouchHelper(simpleCallback).attachToRecyclerView(rvTasks);
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (userTasksRef != null && tasksListener != null) {
            userTasksRef.removeEventListener(tasksListener);
        }
    }
}