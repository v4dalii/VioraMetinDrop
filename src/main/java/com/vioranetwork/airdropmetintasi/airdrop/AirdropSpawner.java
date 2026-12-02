/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.Sound
 *  org.bukkit.block.Chest
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.Inventory
 */
package com.vioranetwork.airdropmetintasi.airdrop;

import com.vioranetwork.airdropmetintasi.AirDropMetinTasi;
import com.vioranetwork.airdropmetintasi.airdrop.ActiveAirdrop;
import com.vioranetwork.airdropmetintasi.airdrop.AirdropHologram;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Chest;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarFlag;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

public class AirdropSpawner {
    private final AirDropMetinTasi plugin;
    private final Map<String, ActiveAirdrop> aktifAirdroplar = new HashMap<String, ActiveAirdrop>();

    /** Airdrop duyurusunun bossbar'ı ekranda kalma süresi (saniye). */
    private static final int DUYURU_SANIYE = 15;
    private final Set<BossBar> duyuruBarlari = new HashSet<BossBar>();

    public AirdropSpawner(AirDropMetinTasi plugin) {
        this.plugin = plugin;
    }

    public void spawn(String isim, Location location, int sure) {
        location.getBlock().setType(Material.CHEST);
        Chest chest = (Chest)location.getBlock().getState();
        Inventory inventory = chest.getInventory();
        ActiveAirdrop active = new ActiveAirdrop(isim, location, sure);
        active.setInventory(inventory);
        AirdropHologram hologram = new AirdropHologram(location);
        active.setHologram(hologram);
        hologram.guncelleSure(sure);
        this.aktifAirdroplar.put(isim, active);
        this.plugin.getLogger().info(isim + " airdrop spawn edildi!");
        this.duyur(location);
        // Ses sadece airdropun düştüğü dünyadaki (trap) oyunculara çalar.
        if (location.getWorld() != null) {
            for (Player oyuncu : location.getWorld().getPlayers()) {
                oyuncu.playSound(oyuncu.getLocation(), Sound.BLOCK_NOTE_BLOCK_IRON_XYLOPHONE, 1.0f, 1.0f);
            }
        }
    }

    /**
     * Airdrop düşünce, airdropun dünyasındaki (trap) herkese 15 saniyelik
     * mor/sarı yanıp sönen bossbar gösterir.
     */
    private void duyur(Location location) {
        World world = location.getWorld();
        if (world == null) {
            return;
        }
        String konum = location.getBlockX() + " " + location.getBlockY() + " " + location.getBlockZ();
        final String mor = "\u00a75\u00a7l\u2726 \u00a7e\u00a7lSUPPLY D\u00dc\u015eT\u00dc! \u00a75\u00a7l\u2726 \u00a7f" + konum + " \u00a77konumuna \u00a75\u00a7l\u2726 \u00a7e\u00a7lSUPPLY D\u00dc\u015eT\u00dc! \u00a75\u00a7l\u2726";
        final String turuncu = "\u00a7e\u00a7l\u2726 \u00a75\u00a7lSUPPLY D\u00dc\u015eT\u00dc! \u00a7e\u00a7l\u2726 \u00a7f" + konum + " \u00a77konumuna \u00a7e\u00a7l\u2726 \u00a75\u00a7lSUPPLY D\u00dc\u015eT\u00dc! \u00a7e\u00a7l\u2726";
        final BossBar bar = Bukkit.createBossBar(mor, BarColor.PURPLE, BarStyle.SOLID, new BarFlag[0]);
        bar.setProgress(1.0);
        for (Player oyuncu : world.getPlayers()) {
            bar.addPlayer(oyuncu);
        }
        this.duyuruBarlari.add(bar);
        new BukkitRunnable(){
            // 0.5 saniyede bir renk değişir; DUYURU_SANIYE * 2 adım sonra bar kalkar.
            int adim = 0;

            public void run() {
                if (this.adim >= DUYURU_SANIYE * 2) {
                    bar.removeAll();
                    AirdropSpawner.this.duyuruBarlari.remove(bar);
                    this.cancel();
                    return;
                }
                boolean morAdim = this.adim % 2 == 0;
                                bar.setColor(morAdim ? BarColor.PURPLE : BarColor.YELLOW);
                bar.setTitle(morAdim ? mor : turuncu);
                ++this.adim;
            }
        }.runTaskTimer((Plugin)this.plugin, 0L, 10L);
    }

    /** Eklenti kapanırken ekranda kalan duyuru bossbarlarını temizler. */
    public void duyurulariTemizle() {
        for (BossBar bar : this.duyuruBarlari) {
            bar.removeAll();
        }
        this.duyuruBarlari.clear();
    }

    public ActiveAirdrop getActive(String isim) {
        return this.aktifAirdroplar.get(isim);
    }

    public Map<String, ActiveAirdrop> getAktifAirdroplar() {
        return this.aktifAirdroplar;
    }

    /** Sahadaki airdropu (sandık, hologram, kayıt) tamamen kaldırır. */
    public void kaldir(ActiveAirdrop airdrop) {
        if (airdrop.getInventory() != null) {
            for (HumanEntity viewer : new ArrayList<HumanEntity>(airdrop.getInventory().getViewers())) {
                viewer.closeInventory();
            }
        }
        if (airdrop.getLocation().getBlock().getType() == Material.CHEST) {
            airdrop.getLocation().getBlock().setType(Material.AIR);
        }
        if (airdrop.getHologram() != null) {
            airdrop.getHologram().sil();
        }
        this.aktifAirdroplar.remove(airdrop.getIsim());
    }
}
