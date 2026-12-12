package com.ziyannoorani.inventoryapp.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.ziyannoorani.inventoryapp.R;
import com.ziyannoorani.inventoryapp.data.InventoryItem;

/**
 * Binds inventory items to the cards in the grid. ListAdapter compares each
 * new list with the old one and animates only the cards that changed.
 */
public class InventoryAdapter extends ListAdapter<InventoryItem, InventoryAdapter.ItemViewHolder> {

    /** Actions a user can take on a card. InventoryActivity handles them. */
    public interface ItemActionListener {
        void onEditItem(InventoryItem item);

        void onChangeQuantity(InventoryItem item, int delta);

        void onDeleteItem(InventoryItem item);
    }

    private static final DiffUtil.ItemCallback<InventoryItem> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<InventoryItem>() {
                @Override
                public boolean areItemsTheSame(@NonNull InventoryItem oldItem,
                                               @NonNull InventoryItem newItem) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull InventoryItem oldItem,
                                                  @NonNull InventoryItem newItem) {
                    return oldItem.equals(newItem);
                }
            };

    private final ItemActionListener listener;

    public InventoryAdapter(ItemActionListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_inventory, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    /** Holds the views of one card so they are looked up once, not on every scroll. */
    static class ItemViewHolder extends RecyclerView.ViewHolder {

        // Material guidance for disabled controls: 38% opacity.
        private static final float DISABLED_ALPHA = 0.38f;

        private final TextView nameText;
        private final TextView quantityText;
        private final TextView lowStockLabel;
        private final ImageButton decreaseButton;
        private final ImageButton increaseButton;
        private final ImageButton deleteButton;

        ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.item_name);
            quantityText = itemView.findViewById(R.id.item_quantity);
            lowStockLabel = itemView.findViewById(R.id.item_low_stock);
            decreaseButton = itemView.findViewById(R.id.button_decrease);
            increaseButton = itemView.findViewById(R.id.button_increase);
            deleteButton = itemView.findViewById(R.id.button_delete);
        }

        void bind(InventoryItem item, ItemActionListener listener) {
            Context context = itemView.getContext();

            nameText.setText(item.getName());
            quantityText.setText(context.getString(R.string.item_quantity_format, item.getQuantity()));
            lowStockLabel.setVisibility(item.isLowStock() ? View.VISIBLE : View.GONE);
            // Count cannot go below zero, so grey out "-" at zero.
            boolean canDecrease = item.getQuantity() > 0;
            decreaseButton.setEnabled(canDecrease);
            decreaseButton.setAlpha(canDecrease ? 1f : DISABLED_ALPHA);

            // Screen readers announce which item each icon button acts on.
            decreaseButton.setContentDescription(
                    context.getString(R.string.cd_decrease_item, item.getName()));
            increaseButton.setContentDescription(
                    context.getString(R.string.cd_increase_item, item.getName()));
            deleteButton.setContentDescription(
                    context.getString(R.string.cd_delete_item, item.getName()));

            itemView.setOnClickListener(v -> listener.onEditItem(item));
            decreaseButton.setOnClickListener(v -> listener.onChangeQuantity(item, -1));
            increaseButton.setOnClickListener(v -> listener.onChangeQuantity(item, 1));
            deleteButton.setOnClickListener(v -> listener.onDeleteItem(item));
        }
    }
}
