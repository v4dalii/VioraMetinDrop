/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.inventory.ItemStack
 */
package com.vioranetwork.airdropmetintasi.airdrop;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

public class AirDrop {
    private final String isim;
    private int sure;
    private Location konum;
    private List<ItemStack> itemler;

    public AirDrop(String isim) {
        this.isim = isim;
        this.sure = 300;
        this.itemler = new ArrayList<ItemStack>();
    }

    public String getIsim() {
        return this.isim;
    }

    public int getSure() {
        return this.sure;
    }

    public void setSure(int sure) {
        this.sure = sure;
    }

    public Location getKonum() {
        return this.konum;
    }

    public void setKonum(Location konum) {
        this.konum = konum;
    }

    public List<ItemStack> getItemler() {
        return this.itemler;
    }

    public void setItemler(List<ItemStack> itemler) {
        this.itemler = itemler;
    }

    public void addItem(ItemStack item) {
        this.itemler.add(item);
    }
}

