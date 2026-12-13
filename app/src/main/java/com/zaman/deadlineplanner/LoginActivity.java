package com.zaman.deadlineplanner;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    private static final String PREFS = "login_prefs";
    private static final String KEY_EMAIL = "saved_email";
    private static final String KEY_REMEMBER = "remember";

    private FirebaseAuth auth;
    private SharedPreferences prefs;
    private TextInputLayout tilEmail;
    private TextInputLayout tilPassword;
    private TextInputEditText etEmail;
    private TextInputEditText etPassword;
    private MaterialCheckBox cbRemember;
    private MaterialButton btnLogin;
    private View tvCreate;
    private LinearProgressIndicator progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() != null) {
            openMain();
            return;
        }
        setContentView(R.layout.activity_login);
        View root = findViewById(R.id.loginRoot);
        Insets.apply(this, root, root, true);

        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        cbRemember = findViewById(R.id.cbRemember);
        btnLogin = findViewById(R.id.btnLogin);
        tvCreate = findViewById(R.id.tvCreate);
        progress = findViewById(R.id.progressLogin);

        boolean remember = prefs.getBoolean(KEY_REMEMBER, false);
        cbRemember.setChecked(remember);
        if (remember) etEmail.setText(prefs.getString(KEY_EMAIL, ""));

        String prompt = getString(R.string.new_here) + " " + getString(R.string.create_account);
        SpannableString span = new SpannableString(prompt);
        int start = prompt.indexOf(getString(R.string.create_account));
        span.setSpan(new ForegroundColorSpan(ContextCompat.getColor(this, R.color.teal)), start, prompt.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        span.setSpan(new StyleSpan(android.graphics.Typeface.BOLD), start, prompt.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ((android.widget.TextView) tvCreate).setText(span);

        etEmail.addTextChangedListener(new ClearError(tilEmail));
        etPassword.addTextChangedListener(new ClearError(tilPassword));

        btnLogin.setOnClickListener(v -> {
            if (!validate()) return;
            setBusy(true);
            auth.signInWithEmailAndPassword(email(), password())
                    .addOnCompleteListener(this::onAuthResult);
        });
        tvCreate.setOnClickListener(v -> {
            if (!validate()) return;
            setBusy(true);
            auth.createUserWithEmailAndPassword(email(), password())
                    .addOnCompleteListener(this::onAuthResult);
        });
    }

    private String email() {
        return etEmail.getText() == null ? "" : etEmail.getText().toString().trim();
    }

    private String password() {
        return etPassword.getText() == null ? "" : etPassword.getText().toString();
    }

    private boolean validate() {
        boolean ok = true;
        String e = email();
        if (e.isEmpty()) {
            tilEmail.setError(getString(R.string.err_email));
            ok = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(e).matches()) {
            tilEmail.setError(getString(R.string.err_email_format));
            ok = false;
        } else {
            tilEmail.setError(null);
        }
        if (password().length() < 6) {
            tilPassword.setError(getString(R.string.err_password));
            ok = false;
        } else {
            tilPassword.setError(null);
        }
        return ok;
    }

    private void onAuthResult(Task<AuthResult> task) {
        setBusy(false);
        if (task.isSuccessful()) {
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean(KEY_REMEMBER, cbRemember.isChecked());
            if (cbRemember.isChecked()) editor.putString(KEY_EMAIL, email());
            else editor.remove(KEY_EMAIL);
            editor.apply();
            openMain();
        } else {
            String msg = task.getException() != null ? task.getException().getMessage() : "Sign in failed";
            Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
        }
    }

    private void setBusy(boolean busy) {
        progress.setVisibility(busy ? View.VISIBLE : View.INVISIBLE);
        btnLogin.setEnabled(!busy);
        tvCreate.setEnabled(!busy);
    }

    private static class ClearError implements android.text.TextWatcher {
        private final TextInputLayout layout;

        ClearError(TextInputLayout layout) {
            this.layout = layout;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            layout.setError(null);
        }

        @Override
        public void afterTextChanged(android.text.Editable s) {
        }
    }

    private void openMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
