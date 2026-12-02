package com.vioranetwork.airdropmetintasi.metin;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

/** Metin taşı GUI'lerini başlığa bakmadan tanımak için. */
public class MetinGuiHolder implements InventoryHolder {

    public enum Type {
        MENU, YONETIM, SIL, SIL_ONAY, DETAY, AYAR, BOSSBAR, ODUL, KOMUT, KILIC
    }

    private final Type type;
    private final String isim;
    private final int page;
    private final List<String> entries = new ArrayList<String>();
    private Inventory inventory;

    private MetinGuiHolder(Type type, String isim, int page) {
        this.type = type;
        this.isim = isim;
        this.page = page;
    }

    public static Inventory create(Type type, String isim, int page, int size, String title) {
        MetinGuiHolder holder = new MetinGuiHolder(type, isim, page);
        holder.inventory = Bukkit.createInventory(holder, size, title);
        return holder.inventory;
    }

    public Type getType() {
        return this.type;
    }

    public String getIsim() {
        return this.isim;
    }

    public int getPage() {
        return this.page;
    }

    public List<String> getEntries() {
        return this.entries;
    }

    @Override
    public Inventory getInventory() {
        return this.inventory;
    }
}
