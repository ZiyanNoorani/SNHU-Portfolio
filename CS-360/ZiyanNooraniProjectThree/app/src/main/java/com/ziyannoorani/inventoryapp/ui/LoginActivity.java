package com.ziyannoorani.inventoryapp.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.ziyannoorani.inventoryapp.R;
import com.ziyannoorani.inventoryapp.auth.CredentialValidator;
import com.ziyannoorani.inventoryapp.auth.PasswordHasher;
import com.ziyannoorani.inventoryapp.auth.SessionManager;
import com.ziyannoorani.inventoryapp.data.UserRepository;
import com.ziyannoorani.inventoryapp.util.InsetsHelper;

/**
 * First screen. Existing users log in; first-time users create an account
 * on the same screen. Both paths check the users table in SQLite.
 */
public class LoginActivity extends AppCompatActivity {

    private TextInputLayout usernameLayout;
    private TextInputLayout passwordLayout;
    private TextInputEditText usernameInput;
    private TextInputEditText passwordInput;

    private UserRepository userRepository;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        // Skip the login screen if someone is already signed in.
        if (sessionManager.isLoggedIn()) {
            openInventory();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        InsetsHelper.padForSystemBars(findViewById(R.id.login_root));

        userRepository = new UserRepository(this);
        usernameLayout = findViewById(R.id.username_layout);
        passwordLayout = findViewById(R.id.password_layout);
        usernameInput = findViewById(R.id.username_input);
        passwordInput = findViewById(R.id.password_input);

        findViewById(R.id.login_button).setOnClickListener(v -> attemptLogin());
        findViewById(R.id.create_account_button).setOnClickListener(v -> attemptCreateAccount());
    }

    /** Checks the entered credentials against the database. */
    private void attemptLogin() {
        clearErrors();
        String username = readUsername();
        char[] password = readPassword();
        try {
            if (username.isEmpty()) {
                usernameLayout.setError(getString(R.string.error_username_required));
                return;
            }
            if (password.length == 0) {
                passwordLayout.setError(getString(R.string.error_password_required));
                return;
            }

            long userId = userRepository.authenticate(username, password);
            if (userId == UserRepository.INVALID_USER_ID) {
                // Same message for "no such user" and "wrong password" so the
                // screen does not reveal which usernames exist.
                passwordLayout.setError(getString(R.string.error_login_failed));
                return;
            }
            sessionManager.start(userId, username);
            openInventory();
        } finally {
            PasswordHasher.wipe(password);
        }
    }

    /** Creates a new account, saves it to the users table, then logs the user in. */
    private void attemptCreateAccount() {
        clearErrors();
        String username = readUsername();
        char[] password = readPassword();
        try {
            CredentialValidator.Result usernameCheck = CredentialValidator.checkNewUsername(username);
            if (usernameCheck != CredentialValidator.Result.OK) {
                usernameLayout.setError(messageFor(usernameCheck));
                return;
            }
            CredentialValidator.Result passwordCheck = CredentialValidator.checkNewPassword(password);
            if (passwordCheck != CredentialValidator.Result.OK) {
                passwordLayout.setError(messageFor(passwordCheck));
                return;
            }
            if (userRepository.usernameExists(username)) {
                usernameLayout.setError(getString(R.string.error_username_taken));
                return;
            }

            long userId = userRepository.createUser(username, password);
            if (userId == UserRepository.INVALID_USER_ID) {
                Toast.makeText(this, R.string.error_account_not_created, Toast.LENGTH_LONG).show();
                return;
            }
            Toast.makeText(this, getString(R.string.account_created, username),
                    Toast.LENGTH_SHORT).show();
            sessionManager.start(userId, username);
            openInventory();
        } finally {
            PasswordHasher.wipe(password);
        }
    }

    /** Maps a validation result to a message the user can act on. */
    private String messageFor(CredentialValidator.Result result) {
        switch (result) {
            case USERNAME_EMPTY:
                return getString(R.string.error_username_required);
            case USERNAME_LENGTH:
                return getString(R.string.error_username_length,
                        CredentialValidator.MIN_USERNAME_LENGTH,
                        CredentialValidator.MAX_USERNAME_LENGTH);
            case USERNAME_CHARACTERS:
                return getString(R.string.error_username_characters);
            case PASSWORD_EMPTY:
                return getString(R.string.error_password_required);
            case PASSWORD_TOO_SHORT:
                return getString(R.string.error_password_length,
                        CredentialValidator.MIN_PASSWORD_LENGTH);
            default:
                return "";
        }
    }

    private String readUsername() {
        Editable text = usernameInput.getText();
        return text == null ? "" : text.toString().trim();
    }

    /** Copies the password into a char array (not a String) so it can be wiped after use. */
    private char[] readPassword() {
        Editable text = passwordInput.getText();
        if (text == null) {
            return new char[0];
        }
        char[] password = new char[text.length()];
        text.getChars(0, text.length(), password, 0);
        return password;
    }

    private void clearErrors() {
        usernameLayout.setError(null);
        passwordLayout.setError(null);
    }

    private void openInventory() {
        startActivity(new Intent(this, InventoryActivity.class));
        finish();
    }
}
