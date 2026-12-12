package com.ziyannoorani.inventoryapp.ui;

import android.os.Bundle;
import android.text.Editable;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.ziyannoorani.inventoryapp.R;
import com.ziyannoorani.inventoryapp.auth.SessionManager;
import com.ziyannoorani.inventoryapp.data.InventoryItem;
import com.ziyannoorani.inventoryapp.data.InventoryRepository;
import com.ziyannoorani.inventoryapp.notify.SmsAlertManager;
import com.ziyannoorani.inventoryapp.util.InsetsHelper;

/**
 * Adds a new item (Create) or edits an existing one (Update). The caller
 * passes EXTRA_ITEM_ID; NEW_ITEM_ID means "add".
 */
public class ItemEditorActivity extends AppCompatActivity {

    public static final String EXTRA_ITEM_ID = "com.ziyannoorani.inventoryapp.EXTRA_ITEM_ID";

    private static final int MAX_NAME_LENGTH = 50;
    private static final int MAX_COUNT = 1_000_000;
    private static final int DEFAULT_THRESHOLD = 5;

    private TextInputLayout nameLayout;
    private TextInputLayout quantityLayout;
    private TextInputLayout thresholdLayout;
    private TextInputEditText nameInput;
    private TextInputEditText quantityInput;
    private TextInputEditText thresholdInput;

    private InventoryRepository inventoryRepository;
    private SmsAlertManager smsAlertManager;
    private SessionManager sessionManager;

    /** The item as it was when the screen opened; null when adding. */
    private InventoryItem originalItem;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_item_editor);
        InsetsHelper.padForSystemBars(findViewById(R.id.editor_root));

        inventoryRepository = new InventoryRepository(this);
        smsAlertManager = new SmsAlertManager(this);
        sessionManager = new SessionManager(this);

        nameLayout = findViewById(R.id.name_layout);
        quantityLayout = findViewById(R.id.quantity_layout);
        thresholdLayout = findViewById(R.id.threshold_layout);
        nameInput = findViewById(R.id.name_input);
        quantityInput = findViewById(R.id.quantity_input);
        thresholdInput = findViewById(R.id.threshold_input);

        long itemId = getIntent().getLongExtra(EXTRA_ITEM_ID, InventoryItem.NEW_ITEM_ID);
        if (itemId != InventoryItem.NEW_ITEM_ID) {
            originalItem = inventoryRepository.getItem(itemId);
            if (originalItem == null) {
                // The item was deleted elsewhere; nothing to edit.
                Toast.makeText(this, R.string.error_item_missing, Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
        }

        setUpToolbar();
        // Only fill the fields on first launch; after rotation Android restores what the user typed.
        if (savedInstanceState == null) {
            fillFields();
        }
        findViewById(R.id.save_button).setOnClickListener(v -> saveItem());
    }

    private boolean isEditMode() {
        return originalItem != null;
    }

    private void setUpToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setTitle(isEditMode() ? R.string.title_edit_item : R.string.title_add_item);
        }
    }

    private void fillFields() {
        if (isEditMode()) {
            nameInput.setText(originalItem.getName());
            quantityInput.setText(String.valueOf(originalItem.getQuantity()));
            thresholdInput.setText(String.valueOf(originalItem.getLowStockThreshold()));
        } else {
            thresholdInput.setText(String.valueOf(DEFAULT_THRESHOLD));
        }
    }

    /** Validates the form, then inserts or updates the row in SQLite. */
    private void saveItem() {
        nameLayout.setError(null);
        quantityLayout.setError(null);
        thresholdLayout.setError(null);

        String name = textOf(nameInput);
        Integer quantity = parseCount(textOf(quantityInput), quantityLayout);
        Integer threshold = parseCount(textOf(thresholdInput), thresholdLayout);

        boolean nameValid = validateName(name);
        if (!nameValid || quantity == null || threshold == null) {
            return;
        }

        long excludeId = isEditMode() ? originalItem.getId() : InventoryItem.NEW_ITEM_ID;
        if (inventoryRepository.isNameTaken(name, excludeId)) {
            nameLayout.setError(getString(R.string.error_name_taken));
            return;
        }

        InventoryItem saved;
        if (isEditMode()) {
            saved = new InventoryItem(originalItem.getId(), name, quantity, threshold);
            if (!inventoryRepository.updateItem(saved)) {
                Toast.makeText(this, R.string.error_item_not_saved, Toast.LENGTH_LONG).show();
                return;
            }
        } else {
            long newId = inventoryRepository.addItem(name, quantity, threshold);
            if (newId == -1) {
                Toast.makeText(this, R.string.error_item_not_saved, Toast.LENGTH_LONG).show();
                return;
            }
            saved = new InventoryItem(newId, name, quantity, threshold);
        }

        boolean wasLowBefore = isEditMode() && originalItem.isLowStock();
        reportLowStock(wasLowBefore, saved);
        Toast.makeText(this, R.string.item_saved, Toast.LENGTH_SHORT).show();
        finish();
    }

    private void reportLowStock(boolean wasLowBefore, InventoryItem item) {
        SmsAlertManager.LowStockOutcome outcome =
                smsAlertManager.handleStockChange(sessionManager.getUserId(), wasLowBefore, item);
        if (outcome == SmsAlertManager.LowStockOutcome.TEXT_SENT) {
            Toast.makeText(this, getString(R.string.low_stock_text_sent, item.getName()),
                    Toast.LENGTH_LONG).show();
        } else if (outcome == SmsAlertManager.LowStockOutcome.IN_APP_ONLY) {
            Toast.makeText(this, getString(R.string.low_stock_in_app, item.getName()),
                    Toast.LENGTH_LONG).show();
        }
    }

    private boolean validateName(String name) {
        if (name.isEmpty()) {
            nameLayout.setError(getString(R.string.error_name_required));
            return false;
        }
        if (name.length() > MAX_NAME_LENGTH) {
            nameLayout.setError(getString(R.string.error_name_length, MAX_NAME_LENGTH));
            return false;
        }
        return true;
    }

    /**
     * Parses a whole number from 0 to MAX_COUNT.
     *
     * @return the number, or null after showing an error on the field
     */
    private Integer parseCount(String text, TextInputLayout layout) {
        if (text.isEmpty()) {
            layout.setError(getString(R.string.error_number_required));
            return null;
        }
        try {
            int value = Integer.parseInt(text);
            if (value < 0 || value > MAX_COUNT) {
                layout.setError(getString(R.string.error_number_range, MAX_COUNT));
                return null;
            }
            return value;
        } catch (NumberFormatException e) {
            // Digits-only keyboard makes this rare, but pasted text can still get here.
            layout.setError(getString(R.string.error_number_range, MAX_COUNT));
            return null;
        }
    }

    private static String textOf(TextInputEditText input) {
        Editable text = input.getText();
        return text == null ? "" : text.toString().trim();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
