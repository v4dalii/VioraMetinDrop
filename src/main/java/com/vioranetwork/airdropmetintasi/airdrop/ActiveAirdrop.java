/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.inventory.Inventory
 */
package com.vioranetwork.airdropmetintasi.airdrop;

import com.vioranetwork.airdropmetintasi.airdrop.AirdropHologram;
import org.bukkit.Location;
import org.bukkit.inventory.Inventory;

public class ActiveAirdrop {
    private final String isim;
    private final Location location;
    private int kalanSure;
    private boolean acildi;
    private AirdropHologram hologram;
    private Inventory inventory;
    private boolean lootlandi;
    private int imhaKalan = -1;

    public ActiveAirdrop(String isim, Location location, int kalanSure) {
        this.isim = isim;
        this.location = location;
        this.kalanSure = kalanSure;
        this.acildi = false;
        this.inventory = null;
        this.lootlandi = false;
    }

    public String getIsim() {
        return this.isim;
    }

    public Location getLocation() {
        return this.location;
    }

    public int getKalanSure() {
        return this.kalanSure;
    }

    public void setKalanSure(int kalanSure) {
        this.kalanSure = kalanSure;
    }

    public boolean isAcildi() {
        return this.acildi;
    }

    public void setAcildi(boolean acildi) {
        this.acildi = acildi;
    }

    public void setHologram(AirdropHologram hologram) {
        this.hologram = hologram;
    }

    public AirdropHologram getHologram() {
        return this.hologram;
    }

    public Inventory getInventory() {
        return this.inventory;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    public boolean isLootlandi() {
        return this.lootlandi;
    }

    public void setLootlandi(boolean lootlandi) {
        this.lootlandi = lootlandi;
    }

    public int getImhaKalan() {
        return this.imhaKalan;
    }

    public void setImhaKalan(int imhaKalan) {
        this.imhaKalan = imhaKalan;
    }
}
