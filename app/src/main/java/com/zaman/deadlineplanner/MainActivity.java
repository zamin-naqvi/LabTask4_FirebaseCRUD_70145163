package com.zaman.deadlineplanner;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements TaskAdapter.OnTaskListener {

    private final List<StudyTask> tasks = new ArrayList<>();
    private TaskAdapter adapter;
    private DatabaseReference tasksRef;
    private Query byDueDate;
    private ValueEventListener listener;
    private ProgressBar progress;
    private TextView tvEmpty;
    private TextView tvCount;
    private View root;
    private ExtendedFloatingActionButton fab;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            openLogin();
            return;
        }
        setContentView(R.layout.activity_main);
        RecyclerView rv = findViewById(R.id.rvTasks);
        Insets.apply(this, findViewById(R.id.appBar), rv, false);

        root = findViewById(R.id.mainRoot);
        progress = findViewById(R.id.progressList);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvCount = findViewById(R.id.tvCount);
        fab = findViewById(R.id.fabAdd);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setSubtitle(user.getEmail());
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_logout) {
                logout();
                return true;
            }
            return false;
        });

        adapter = new TaskAdapter(tasks, this);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);
        rv.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                if (dy > 8) fab.shrink();
                else if (dy < -8) fab.extend();
            }
        });
        fab.setOnClickListener(v -> startActivity(new Intent(this, AddEditActivity.class)));
        final int fabMargin = ((ViewGroup.MarginLayoutParams) fab.getLayoutParams()).bottomMargin;
        ViewCompat.setOnApplyWindowInsetsListener(fab, (v, insets) -> {
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
            lp.bottomMargin = fabMargin + insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom;
            v.setLayoutParams(lp);
            return insets;
        });

        tasksRef = FirebaseDatabase.getInstance().getReference("users").child(user.getUid()).child("tasks");
        byDueDate = tasksRef.orderByChild("dueDate");
        progress.setVisibility(View.VISIBLE);
        listener = new ValueEventListener() {
            @SuppressLint("NotifyDataSetChanged")
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                tasks.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    StudyTask task = child.getValue(StudyTask.class);
                    if (task != null) tasks.add(task);
                }
                adapter.notifyDataSetChanged();
                progress.setVisibility(View.GONE);
                tvEmpty.setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);
                tvCount.setText(getResources().getQuantityString(R.plurals.task_count, tasks.size(), tasks.size()));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progress.setVisibility(View.GONE);
                Toast.makeText(MainActivity.this, error.getMessage(), Toast.LENGTH_LONG).show();
            }
        };
        byDueDate.addValueEventListener(listener);
    }

    @Override
    public void onTaskClick(StudyTask task, int position) {
        Intent intent = new Intent(this, AddEditActivity.class);
        intent.putExtra(AddEditActivity.EXTRA_TASK_ID, task.getId());
        startActivity(intent);
    }

    @Override
    public void onTaskLongClick(StudyTask task, int position) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_title)
                .setMessage(getString(R.string.delete_message, task.getTitle()))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> deleteTask(task))
                .show();
    }

    private void deleteTask(StudyTask task) {
        tasksRef.child(task.getId()).removeValue()
                .addOnSuccessListener(unused -> Snackbar.make(root, R.string.task_deleted, Snackbar.LENGTH_LONG)
                        .setAnchorView(fab)
                        .setAction(R.string.undo, v -> tasksRef.child(task.getId()).setValue(task))
                        .show())
                .addOnFailureListener(e -> Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void logout() {
        FirebaseAuth.getInstance().signOut();
        openLogin();
    }

    private void openLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        if (byDueDate != null && listener != null) byDueDate.removeEventListener(listener);
        super.onDestroy();
    }
}
