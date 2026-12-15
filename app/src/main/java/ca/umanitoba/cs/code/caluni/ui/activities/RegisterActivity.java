package ca.umanitoba.cs.code.caluni.ui.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import ca.umanitoba.cs.code.caluni.R;
import ca.umanitoba.cs.code.caluni.application.Services;
import ca.umanitoba.cs.code.caluni.model.exceptions.EmailTakenException;
import ca.umanitoba.cs.code.caluni.model.exceptions.InvalidEmailException;
import ca.umanitoba.cs.code.caluni.model.exceptions.InvalidPasswordException;
import ca.umanitoba.cs.code.caluni.model.exceptions.InvalidUserException;
import ca.umanitoba.cs.code.caluni.model.exceptions.UsernameTakenException;
import ca.umanitoba.cs.code.caluni.utils.StringUtils;

public class RegisterActivity extends AppCompatActivity {

    // registering hashes the password, so it is kept off the UI thread (same style as login activity)
    private final ExecutorService registerExecutor = Executors.newSingleThreadExecutor();

    private TextInputEditText firstName;
    private TextInputEditText lastName;
    private TextInputEditText username;
    private TextInputEditText emailAddress;
    private TextInputEditText password;

    private TextInputLayout firstNameLayout;
    private TextInputLayout lastNameLayout;
    private TextInputLayout usernameLayout;
    private TextInputLayout emailAddressLayout;
    private TextInputLayout passwordLayout;

    private MaterialButton registerButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        firstName = findViewById(R.id.register_first_name);
        lastName = findViewById(R.id.register_last_name);
        username = findViewById(R.id.register_username);
        emailAddress = findViewById(R.id.register_email);
        password = findViewById(R.id.register_password);

        firstNameLayout = findViewById(R.id.register_first_name_layout);
        lastNameLayout = findViewById(R.id.register_last_name_layout);
        usernameLayout = findViewById(R.id.register_username_layout);
        emailAddressLayout = findViewById(R.id.register_email_layout);
        passwordLayout = findViewById(R.id.register_password_layout);

        registerButton = findViewById(R.id.register_submit_button);
        MaterialButton backToLoginButton = findViewById(R.id.register_back_button);

        registerButton.setOnClickListener(view -> attemptRegistration());
        backToLoginButton.setOnClickListener(view -> backToLogin());

    }

    private void backToLogin() {
        finish();
    }

    private void attemptRegistration() {
        clearErrors();

        // checked here so every empty field can be marked at once (logic layer only reports the first problem)
        if (!allFieldsFilled()) {
            return;
        }

        String first = textOf(firstName);
        String last = textOf(lastName);
        String user = textOf(username);
        String email = textOf(emailAddress);
        String pass = textOf(password);
        registerButton.setEnabled(false);

        registerExecutor.execute(() -> {
            try {

                Services.getAuthManager().register(user, pass, first, last, email);
                runOnUiThread(() -> openMainMenu());
            } catch (UsernameTakenException e) {
                runOnUiThread(() -> showError(usernameLayout, getString(R.string.username_taken_error)));
            } catch (EmailTakenException e) {
                runOnUiThread(() -> showError(emailAddressLayout, getString(R.string.email_taken_error)));
            } catch (InvalidEmailException e) {
                runOnUiThread(() -> showError(emailAddressLayout, getString(R.string.email_format_error)));
            } catch (InvalidPasswordException e) {
                runOnUiThread(() -> showError(passwordLayout,
                        getString(R.string.password_length_error, StringUtils.MIN_PASSWORD_LENGTH)));
            } catch (InvalidUserException e) {
                // fields were already checked for being empty, so this shouldn't happen
                runOnUiThread(() -> showError(usernameLayout, getString(R.string.generic_error)));
            }
        });
    }

    /**
     * marks every empty field as required
     *
     * @return true if none of the fields are empty
     */
    private boolean allFieldsFilled() {
        boolean filled = true;
        TextInputEditText[] inputs = {firstName, lastName, username, emailAddress, password};
        TextInputLayout[] layouts = {firstNameLayout, lastNameLayout, usernameLayout, emailAddressLayout, passwordLayout};

        for (int i = 0; i < inputs.length; i++) {
            if (!StringUtils.verifyNotEmpty(textOf(inputs[i]))) {
                layouts[i].setError(getString(R.string.field_required_error));
                filled = false;
            }
        }
        return filled;
    }

    private void showError(TextInputLayout layout, String message) {
        registerButton.setEnabled(true);
        layout.setError(message);
    }

    private void clearErrors() {
        firstNameLayout.setError(null);
        lastNameLayout.setError(null);
        usernameLayout.setError(null);
        emailAddressLayout.setError(null);
        passwordLayout.setError(null);
    }

    // the new user is already logged in, so login/register are cleared from the back stack
    private void openMainMenu() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private static String textOf(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        registerExecutor.shutdown();
    }
}
