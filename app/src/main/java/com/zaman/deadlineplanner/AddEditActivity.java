package com.zaman.deadlineplanner;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AddEditActivity extends AppCompatActivity {

    public static final String EXTRA_TASK_ID = "TASK_ID";
    public static final String STATUS_PENDING = "Pending";
    public static final String STATUS_DONE = "Done";

    private final SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    private DatabaseReference tasksRef;
    private String taskId;
    private StudyTask original;

    private TextInputLayout tilTitle;
    private TextInputLayout tilCourse;
    private TextInputLayout tilDate;
    private TextInputEditText etTitle;
    private TextInputEditText etCourse;
    private TextInputEditText etDueDate;
    private Spinner spType;
    private RadioGroup rgStatus;
    private TextView tvStatusHint;
    private MaterialButton btnSave;
    private LinearProgressIndicator progress;
    private String[] types;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            finish();
            return;
        }
        setContentView(R.layout.activity_add_edit);
        Insets.apply(this, findViewById(R.id.appBar), findViewById(R.id.form), false);

        tasksRef = FirebaseDatabase.getInstance().getReference("users").child(user.getUid()).child("tasks");

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        tilTitle = findViewById(R.id.tilTitle);
        tilCourse = findViewById(R.id.tilCourse);
        tilDate = findViewById(R.id.tilDate);
        etTitle = findViewById(R.id.etTitle);
        etCourse = findViewById(R.id.etCourse);
        etDueDate = findViewById(R.id.etDueDate);
        spType = findViewById(R.id.spType);
        rgStatus = findViewById(R.id.rgStatus);
        tvStatusHint = findViewById(R.id.tvStatusHint);
        btnSave = findViewById(R.id.btnSave);
        progress = findViewById(R.id.progressSave);

        types = getResources().getStringArray(R.array.task_types);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, types);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spType.setAdapter(adapter);

        clearErrorOnType(etTitle, tilTitle);
        clearErrorOnType(etCourse, tilCourse);
        etDueDate.setOnClickListener(v -> showDatePicker());
        tilDate.setEndIconOnClickListener(v -> showDatePicker());

        taskId = getIntent().getStringExtra(EXTRA_TASK_ID);
        if (taskId == null) {
            toolbar.setTitle(R.string.add_task);
            btnSave.setText(R.string.save_task);
            rgStatus.check(R.id.rbPending);
            setStatusEnabled(false);
            btnSave.setOnClickListener(v -> createTask());
        } else {
            toolbar.setTitle(R.string.edit_task);
            btnSave.setText(R.string.save_changes);
            tvStatusHint.setVisibility(View.GONE);
            btnSave.setEnabled(false);
            loadTask();
            btnSave.setOnClickListener(v -> updateTask());
        }
    }

    private void clearErrorOnType(TextInputEditText field, TextInputLayout layout) {
        field.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 0) layout.setError(null);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void setStatusEnabled(boolean enabled) {
        for (int i = 0; i < rgStatus.getChildCount(); i++) rgStatus.getChildAt(i).setEnabled(enabled);
    }

    private void showDatePicker() {
        Calendar c = Calendar.getInstance();
        String current = text(etDueDate);
        if (!current.isEmpty()) {
            try {
                c.setTime(format.parse(current));
            } catch (ParseException ignored) {
            }
        }
        new DatePickerDialog(this, (view, year, month, day) -> {
            Calendar picked = Calendar.getInstance();
            picked.set(year, month, day);
            etDueDate.setText(format.format(picked.getTime()));
            tilDate.setError(null);
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private String text(TextInputEditText e) {
        return e.getText() == null ? "" : e.getText().toString().trim();
    }

    private String selectedStatus() {
        return rgStatus.getCheckedRadioButtonId() == R.id.rbDone ? STATUS_DONE : STATUS_PENDING;
    }

    private boolean validate() {
        boolean ok = true;
        if (text(etTitle).isEmpty()) {
            tilTitle.setError(getString(R.string.err_title));
            ok = false;
        } else {
            tilTitle.setError(null);
        }
        if (text(etCourse).isEmpty()) {
            tilCourse.setError(getString(R.string.err_course));
            ok = false;
        } else {
            tilCourse.setError(null);
        }
        if (text(etDueDate).isEmpty()) {
            tilDate.setError(getString(R.string.err_date));
            ok = false;
        } else {
            tilDate.setError(null);
        }
        return ok;
    }

    private void createTask() {
        if (!validate()) return;
        String id = tasksRef.push().getKey();
        if (id == null) return;
        StudyTask task = new StudyTask(id, text(etTitle), text(etCourse), spType.getSelectedItem().toString(),
                text(etDueDate), STATUS_PENDING);
        setBusy(true);
        tasksRef.child(id).setValue(task)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, R.string.task_saved, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    setBusy(false);
                    Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void loadTask() {
        setBusy(true);
        tasksRef.child(taskId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                setBusy(false);
                original = snapshot.getValue(StudyTask.class);
                if (original == null) {
                    Toast.makeText(AddEditActivity.this, "This task no longer exists", Toast.LENGTH_LONG).show();
                    finish();
                    return;
                }
                etTitle.setText(original.getTitle());
                etCourse.setText(original.getCourse());
                etDueDate.setText(original.getDueDate());
                for (int i = 0; i < types.length; i++) {
                    if (types[i].equals(original.getType())) spType.setSelection(i);
                }
                rgStatus.check(STATUS_DONE.equals(original.getStatus()) ? R.id.rbDone : R.id.rbPending);
                btnSave.setEnabled(true);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                setBusy(false);
                Toast.makeText(AddEditActivity.this, error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void updateTask() {
        if (original == null || !validate()) return;
        Map<String, Object> changes = new HashMap<>();
        putIfChanged(changes, "title", original.getTitle(), text(etTitle));
        putIfChanged(changes, "course", original.getCourse(), text(etCourse));
        putIfChanged(changes, "type", original.getType(), spType.getSelectedItem().toString());
        putIfChanged(changes, "dueDate", original.getDueDate(), text(etDueDate));
        putIfChanged(changes, "status", original.getStatus(), selectedStatus());
        if (changes.isEmpty()) {
            Toast.makeText(this, R.string.nothing_changed, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        setBusy(true);
        tasksRef.child(taskId).updateChildren(changes)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, R.string.task_updated, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    setBusy(false);
                    Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void putIfChanged(Map<String, Object> map, String key, String oldValue, String newValue) {
        if (oldValue == null || !oldValue.equals(newValue)) map.put(key, newValue);
    }

    private void setBusy(boolean busy) {
        progress.setVisibility(busy ? View.VISIBLE : View.INVISIBLE);
        btnSave.setEnabled(!busy);
    }
}
