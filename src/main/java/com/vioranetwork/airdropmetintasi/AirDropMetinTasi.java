package com.vioranetwork.airdropmetintasi;

import com.vioranetwork.airdropmetintasi.airdrop.AirDropCommand;
import com.vioranetwork.airdropmetintasi.airdrop.AirdropChatListener;
import com.vioranetwork.airdropmetintasi.airdrop.AirdropGuiListener;
import com.vioranetwork.airdropmetintasi.airdrop.AirdropListener;
import com.vioranetwork.airdropmetintasi.airdrop.AirdropManager;
import com.vioranetwork.airdropmetintasi.airdrop.AirdropRewardManager;
import com.vioranetwork.airdropmetintasi.airdrop.AirdropSpawner;
import com.vioranetwork.airdropmetintasi.airdrop.AirdropTabCompleter;
import com.vioranetwork.airdropmetintasi.airdrop.AirdropTimer;
import com.vioranetwork.airdropmetintasi.config.ConfigManager;
import com.vioranetwork.airdropmetintasi.metin.MetinChatListener;
import com.vioranetwork.airdropmetintasi.metin.MetinCommand;
import com.vioranetwork.airdropmetintasi.metin.MetinGuiListener;
import com.vioranetwork.airdropmetintasi.metin.MetinJoinListener;
import com.vioranetwork.airdropmetintasi.metin.MetinListener;
import com.vioranetwork.airdropmetintasi.metin.MetinManager;
import com.vioranetwork.airdropmetintasi.metin.MetinTabCompleter;
import org.bukkit.plugin.java.JavaPlugin;

public final class AirDropMetinTasi extends JavaPlugin {
    private static AirDropMetinTasi instance;
    private ConfigManager configManager;
    private MetinListener metinListener;
    private AirdropManager airdropManager;
    private AirdropSpawner airdropSpawner;
    private AirdropRewardManager rewardManager;
    private MetinManager metinManager;
    private AirdropTimer airdropTimer;

    @Override
    public void onEnable() {
        instance = this;
        this.saveDefaultConfig();

        // 1. Önce tüm yöneticileri (Manager) başlat
        this.configManager = new ConfigManager(this);
        this.airdropManager = new AirdropManager(this);
        this.metinManager = new MetinManager(this);
        this.airdropSpawner = new AirdropSpawner(this);
        this.rewardManager = new AirdropRewardManager(this);
        this.metinListener = new MetinListener(this);

        // 2. Zamanlayıcıyı başlat
        this.airdropTimer = new AirdropTimer(this);
        this.airdropTimer.baslat();

        // 3. Komutları kaydet
        if (this.getCommand("airdrop") != null) {
            this.getCommand("airdrop").setExecutor(new AirDropCommand(this));
            this.getCommand("airdrop").setTabCompleter(new AirdropTabCompleter(this));
        }
        if (this.getCommand("airdrop-metintasi") != null) {
            this.getCommand("airdrop-metintasi").setExecutor(new AirdropMetinTasiCommand(this));
            this.getCommand("airdrop-metintasi").setTabCompleter(new AirdropMetinTasiTabCompleter());
        }
        if (this.getCommand("metintasi") != null) {
            this.getCommand("metintasi").setExecutor(new MetinCommand());
            this.getCommand("metintasi").setTabCompleter(new MetinTabCompleter());
        }

        // 4. Eventleri (Listener) bağımsız olarak kaydet
        var pm = this.getServer().getPluginManager();
        pm.registerEvents(new AirdropListener(this), this);
        pm.registerEvents(new AirdropChatListener(this), this);
        pm.registerEvents(new AirdropGuiListener(this), this);
        pm.registerEvents(this.metinListener, this);
        pm.registerEvents(new MetinJoinListener(this), this);
        pm.registerEvents(new MetinGuiListener(this), this);
        pm.registerEvents(new MetinChatListener(this), this);

        this.getLogger().info("VioraMetinDrop aktif edildi!");
    }

    @Override
    public void onDisable() {
        if (this.metinListener != null) {
            this.metinListener.removeAllBossBars();
        }
        if (this.airdropSpawner != null) {
            this.airdropSpawner.duyurulariTemizle();
        }
        this.getLogger().info("VioraMetinDrop kapatildi!");
    }

    public static AirDropMetinTasi getInstance() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return this.configManager;
    }

    public MetinListener getMetinListener() {
        return this.metinListener;
    }

    public AirdropManager getAirdropManager() {
        return this.airdropManager;
    }

    public AirdropSpawner getAirdropSpawner() {
        return this.airdropSpawner;
    }

    public MetinManager getMetinManager() {
        return this.metinManager;
    }

    public AirdropRewardManager getRewardManager() {
        return this.rewardManager;
    }

    public void reloadPlugin() {
        this.reloadConfig();
        this.getAirdropManager().reload();
        this.getMetinManager().reload();
        if (this.metinListener != null) {
            this.metinListener.reloadBossBars();
        }
    }
}