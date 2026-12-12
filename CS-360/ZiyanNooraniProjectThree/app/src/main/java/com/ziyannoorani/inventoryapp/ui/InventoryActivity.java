package com.ziyannoorani.inventoryapp.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.ziyannoorani.inventoryapp.R;
import com.ziyannoorani.inventoryapp.auth.SessionManager;
import com.ziyannoorani.inventoryapp.data.InventoryItem;
import com.ziyannoorani.inventoryapp.data.InventoryRepository;
import com.ziyannoorani.inventoryapp.notify.SmsAlertManager;
import com.ziyannoorani.inventoryapp.util.InsetsHelper;

import java.util.List;

/**
 * Main screen. Shows every inventory item as a card in a grid, with quick
 * +/- and delete buttons on each card. Tapping a card opens the editor.
 */
public class InventoryActivity extends AppCompatActivity
        implements InventoryAdapter.ItemActionListener {

    private InventoryRepository inventoryRepository;
    private SessionManager sessionManager;
    private SmsAlertManager smsAlertManager;
    private InventoryAdapter adapter;

    private View rootView;
    private TextView emptyStateText;
    private TextView smsStatusBanner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            // Guard against opening this screen without a session.
            returnToLogin();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_inventory);
        rootView = findViewById(R.id.inventory_root);
        InsetsHelper.padForSystemBars(rootView);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setSubtitle(getString(R.string.signed_in_as, sessionManager.getUsername()));

        inventoryRepository = new InventoryRepository(this);
        smsAlertManager = new SmsAlertManager(this);

        emptyStateText = findViewById(R.id.empty_state);
        smsStatusBanner = findViewById(R.id.sms_status_banner);
        smsStatusBanner.setOnClickListener(v -> openSmsSettings());

        setUpGrid();
        findViewById(R.id.add_item_fab).setOnClickListener(v -> openEditor(InventoryItem.NEW_ITEM_ID));

        offerSmsAlertsOnce();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh in case the editor or settings screen changed something.
        if (adapter != null) {
            reloadItems();
            updateSmsBanner();
        }
    }

    // ------------------------------------------------------------- Grid setup

    private void setUpGrid() {
        RecyclerView grid = findViewById(R.id.inventory_grid);
        // 2 columns on phones, 3 on tablets (see values-sw600dp/integers.xml).
        int columns = getResources().getInteger(R.integer.grid_column_count);
        grid.setLayoutManager(new GridLayoutManager(this, columns));
        adapter = new InventoryAdapter(this);
        grid.setAdapter(adapter);
    }

    /** Reads every item from SQLite and hands the list to the grid. */
    private void reloadItems() {
        List<InventoryItem> items = inventoryRepository.getAllItems();
        adapter.submitList(items);
        emptyStateText.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
    }

    // ------------------------------------------------- Card actions (callbacks)

    @Override
    public void onEditItem(InventoryItem item) {
        openEditor(item.getId());
    }

    @Override
    public void onChangeQuantity(InventoryItem item, int delta) {
        InventoryItem updated = item.withQuantity(item.getQuantity() + delta);
        if (!inventoryRepository.updateQuantity(updated.getId(), updated.getQuantity())) {
            showMessage(getString(R.string.error_item_not_saved));
            return;
        }
        reloadItems();
        reportLowStock(item.isLowStock(), updated);
    }

    @Override
    public void onDeleteItem(InventoryItem item) {
        // Confirm first because a delete cannot be undone.
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_item_title)
                .setMessage(getString(R.string.delete_item_message, item.getName()))
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> deleteItem(item))
                .show();
    }

    private void deleteItem(InventoryItem item) {
        if (inventoryRepository.deleteItem(item.getId())) {
            reloadItems();
            showMessage(getString(R.string.item_deleted, item.getName()));
        } else {
            showMessage(getString(R.string.error_item_not_deleted));
        }
    }

    /** Sends a text if alerts are on; otherwise shows the warning in the app. */
    private void reportLowStock(boolean wasLowBefore, InventoryItem item) {
        SmsAlertManager.LowStockOutcome outcome =
                smsAlertManager.handleStockChange(sessionManager.getUserId(), wasLowBefore, item);
        if (outcome == SmsAlertManager.LowStockOutcome.TEXT_SENT) {
            showMessage(getString(R.string.low_stock_text_sent, item.getName()));
        } else if (outcome == SmsAlertManager.LowStockOutcome.IN_APP_ONLY) {
            showMessage(getString(R.string.low_stock_in_app, item.getName()));
        }
    }

    // ------------------------------------------------------------ SMS prompt

    /**
     * The first time each user reaches this screen, ask whether they want
     * low-stock texts. Saying no is fine: the app works the same without them.
     */
    private void offerSmsAlertsOnce() {
        long userId = sessionManager.getUserId();
        if (smsAlertManager.wasPrompted(userId)) {
            return;
        }
        smsAlertManager.markPrompted(userId);
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.sms_offer_title)
                .setMessage(R.string.sms_offer_message)
                .setNegativeButton(R.string.action_not_now, null)
                .setPositiveButton(R.string.action_set_up, (dialog, which) -> openSmsSettings())
                .show();
    }

    private void updateSmsBanner() {
        boolean active = smsAlertManager.areAlertsActive(sessionManager.getUserId());
        smsStatusBanner.setText(active ? R.string.sms_banner_on : R.string.sms_banner_off);
    }

    // ------------------------------------------------------------------ Menu

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_inventory, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_sms_settings) {
            openSmsSettings();
            return true;
        } else if (id == R.id.action_logout) {
            sessionManager.end();
            returnToLogin();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ------------------------------------------------------------ Navigation

    private void openEditor(long itemId) {
        Intent intent = new Intent(this, ItemEditorActivity.class);
        intent.putExtra(ItemEditorActivity.EXTRA_ITEM_ID, itemId);
        startActivity(intent);
    }

    private void openSmsSettings() {
        startActivity(new Intent(this, SmsSettingsActivity.class));
    }

    private void returnToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        // Clear the back stack so Back cannot reopen the inventory after logout.
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void showMessage(String message) {
        Snackbar.make(rootView, message, Snackbar.LENGTH_LONG)
                .setAnchorView(R.id.add_item_fab)
                .show();
    }
}
