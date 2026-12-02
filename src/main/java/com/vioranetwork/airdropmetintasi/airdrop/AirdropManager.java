/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.configuration.file.FileConfiguration
 *  org.bukkit.configuration.file.YamlConfiguration
 */
package com.vioranetwork.airdropmetintasi.airdrop;

import com.vioranetwork.airdropmetintasi.AirDropMetinTasi;
import com.vioranetwork.airdropmetintasi.airdrop.AirDrop;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

public class AirdropManager {
    private final AirDropMetinTasi plugin;
    private final Map<String, AirDrop> airdroplar = new HashMap<String, AirDrop>();
    private File airdropFile;
    private FileConfiguration airdropConfig;

    public AirdropManager(AirDropMetinTasi plugin) {
        this.plugin = plugin;
        this.loadFile();
        this.loadAirdroplar();
    }

    private void loadFile() {
        if (!this.plugin.getDataFolder().exists()) {
            this.plugin.getDataFolder().mkdirs();
        }
        this.airdropFile = new File(this.plugin.getDataFolder(), "airdroplar.yml");
        if (!this.airdropFile.exists()) {
            try {
                this.airdropFile.createNewFile();
            }
            catch (IOException e) {
                e.printStackTrace();
            }
        }
        this.airdropConfig = YamlConfiguration.loadConfiguration((File)this.airdropFile);
    }

    public FileConfiguration getAirdropConfig() {
        return this.airdropConfig;
    }

    public void saveAirdroplar() {
        try {
            this.airdropConfig.save(this.airdropFile);
        }
        catch (IOException e) {
            this.plugin.getLogger().severe("airdroplar.yml kaydedilemedi!");
            e.printStackTrace();
        }
    }

    public boolean exists(String isim) {
        return this.airdropConfig.contains("airdroplar." + isim);
    }

    public void createAirdrop(String isim) {
        String path = "airdroplar." + isim;
        this.airdropConfig.set(path + ".sure", (Object)300);
        this.airdropConfig.set(path + ".oduller", null);
        this.plugin.getAirdropManager().getAirdroplar().remove(isim);
        this.saveAirdroplar();
    }

    public boolean create(String isim) {
        if (this.exists(isim)) {
            return false;
        }
        this.createAirdrop(isim);
        this.airdroplar.put(isim, new AirDrop(isim));
        return true;
    }

    public AirDrop getAirdrop(String isim) {
        return this.airdroplar.get(isim);
    }

    public Map<String, AirDrop> getAirdroplar() {
        return this.airdroplar;
    }

    public boolean isLoaded(String isim) {
        return this.airdroplar.containsKey(isim);
    }

    public void saveRewards(String isim, List<String> oduller) {
        String path = "airdroplar." + isim + ".oduller";
        this.airdropConfig.set(path, oduller);
        this.saveAirdroplar();
    }

    public void loadAirdroplar() {
        this.airdroplar.clear();
        if (!this.airdropConfig.contains("airdroplar")) {
            return;
        }
        for (String isim : this.airdropConfig.getConfigurationSection("airdroplar").getKeys(false)) {
            this.airdroplar.put(isim, new AirDrop(isim));
        }
        this.plugin.getLogger().info("Airdroplar y\u00fcklendi: " + this.airdroplar.size());
    }

    public boolean delete(String isim) {
        if (!this.exists(isim)) {
            return false;
        }
        this.airdropConfig.set("airdroplar." + isim, null);
        this.airdroplar.remove(isim);
        this.saveAirdroplar();
        return true;
    }

    public void reload() {
        this.loadFile();
        this.loadAirdroplar();
    }
}

