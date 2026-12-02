package com.vioranetwork.airdropmetintasi.airdrop;

import dev.lone.itemsadder.api.CustomStack;
import org.bukkit.inventory.ItemStack;

public class ItemsAdderHook {

    public static ItemStack getItem(String id, int miktar) {
        try {
            CustomStack stack = CustomStack.getInstance(id);
            if (stack == null) {
                return null;
            }
            ItemStack item = stack.getItemStack();
            item.setAmount(miktar);
            return item;
        }
        catch (Throwable e) {
            return null;
        }
    }

    /** Eşya bir ItemsAdder eşyasıysa "namespace:id", değilse (ya da ItemsAdder yoksa) null döner. */
    public static String getNamespacedId(ItemStack item) {
        try {
            CustomStack stack = CustomStack.byItemStack(item);
            return stack == null ? null : stack.getNamespacedID();
        }
        catch (Throwable e) {
            return null;
        }
    }
}
