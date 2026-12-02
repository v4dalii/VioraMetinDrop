/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.ChatColor
 *  org.bukkit.configuration.file.FileConfiguration
 *  org.bukkit.configuration.file.YamlConfiguration
 */
package com.vioranetwork.airdropmetintasi.config;

import com.vioranetwork.airdropmetintasi.AirDropMetinTasi;
import java.io.File;
import java.io.IOException;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

public class ConfigManager {
    private final AirDropMetinTasi plugin;
    private File metinFile;
    private FileConfiguration metinConfig;
    private File messagesFile;
    private FileConfiguration messagesConfig;

    public ConfigManager(AirDropMetinTasi plugin) {
        this.plugin = plugin;
        this.loadFiles();
    }

    private void loadFiles() {
        if (!this.plugin.getDataFolder().exists()) {
            this.plugin.getDataFolder().mkdirs();
        }
        this.metinFile = new File(this.plugin.getDataFolder(), "metinler.yml");
        if (!this.metinFile.exists()) {
            this.plugin.saveResource("metinler.yml", false);
        }
        this.metinConfig = YamlConfiguration.loadConfiguration((File)this.metinFile);
        this.messagesFile = new File(this.plugin.getDataFolder(), "messages.yml");
        if (!this.messagesFile.exists()) {
            this.plugin.saveResource("messages.yml", false);
        }
        this.messagesConfig = YamlConfiguration.loadConfiguration((File)this.messagesFile);
    }

    public FileConfiguration getMetinConfig() {
        return this.metinConfig;
    }

    public FileConfiguration getMessagesConfig() {
        return this.messagesConfig;
    }

    public void saveMetinler() {
        try {
            this.metinConfig.save(this.metinFile);
        }
        catch (IOException e) {
            this.plugin.getLogger().severe("metinler.yml kaydedilemedi!");
            e.printStackTrace();
        }
    }

    public void reloadMetinler() {
        this.metinConfig = YamlConfiguration.loadConfiguration((File)this.metinFile);
    }

    public String getMessage(String path) {
        String message = this.messagesConfig.getString("messages." + path, "&cMesaj bulunamad\u0131: " + path);
        String prefix = this.messagesConfig.getString("prefix", "");
        message = message.replace("{prefix}", prefix);
        return ChatColor.translateAlternateColorCodes((char)'&', (String)message);
    }

    public String getMessage(String path, String name) {
        return this.getMessage(path).replace("%name%", name);
    }

    public String getMessage(String path, String player, String name) {
        return this.getMessage(path).replace("%player%", player).replace("%name%", name);
    }
}

