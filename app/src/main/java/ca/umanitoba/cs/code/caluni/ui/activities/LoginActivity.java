package ca.umanitoba.cs.code.caluni.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import ca.umanitoba.cs.code.caluni.R;
import ca.umanitoba.cs.code.caluni.application.Services;
import ca.umanitoba.cs.code.caluni.model.exceptions.AuthenticationException;
import ca.umanitoba.cs.code.caluni.utils.StringUtils;

public class LoginActivity extends AppCompatActivity {
    private final ExecutorService loginExecutor = Executors.newSingleThreadExecutor();

    private TextInputEditText usernameInput;
    private TextInputEditText passwordInput;
    private Button signInButton;
    private View errorBanner;
    private TextView errorText;

    private MaterialButton registerButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        usernameInput = findViewById(R.id.login_username);
        passwordInput = findViewById(R.id.login_password);
        signInButton = findViewById(R.id.login_button);
        errorBanner = findViewById(R.id.login_error_banner);
        errorText = findViewById(R.id.login_error_text);

        signInButton.setOnClickListener(v -> attemptLogin());

        registerButton = findViewById(R.id.register_button);

        registerButton.setOnClickListener(view -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });

    }


    private void attemptLogin() {
        String username = textOf(usernameInput);
        String password = textOf(passwordInput);
        errorBanner.setVisibility(View.GONE);

        if (!StringUtils.verifyNotEmpty(username) || !StringUtils.verifyNotEmpty(password)) {
            showError(R.string.login_empty_fields);
            return;
        }
        signInButton.setEnabled(false);

        loginExecutor.execute(() ->
        {
            boolean success = isValidLogin(username, password);
            runOnUiThread(() -> showLoginResult(success));
        });
    }

    private boolean isValidLogin(String username, String password) {
        try {

            Services.getAuthManager().login(username, password);
            return true;
        } catch (AuthenticationException e) {
            return false;
        }
    }

    private void showLoginResult(boolean success) {
        signInButton.setEnabled(true);
        passwordInput.setText("");
        if (success) {
            startActivity(new Intent(this, MainActivity.class));
            // so pressing back from the main menu doesn't return to the login screen
            finish();
        } else {
            showError(R.string.login_invalid_credentials);
        }
    }

    private void showError(int messageId) {
        errorText.setText(messageId);
        errorBanner.setVisibility(View.VISIBLE);
    }

    private static String textOf(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        loginExecutor.shutdown();
    }

}