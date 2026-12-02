/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.ChatColor
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.block.Action
 *  org.bukkit.event.inventory.ClickType
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.event.inventory.InventoryDragEvent
 *  org.bukkit.event.player.PlayerInteractEvent
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.scheduler.BukkitRunnable
 */
package com.vioranetwork.airdropmetintasi.airdrop;

import com.vioranetwork.airdropmetintasi.AirDropMetinTasi;
import com.vioranetwork.airdropmetintasi.airdrop.ActiveAirdrop;
import com.vioranetwork.airdropmetintasi.airdrop.AirdropCreateSession;
import com.vioranetwork.airdropmetintasi.airdrop.AirdropDetayGUI;
import com.vioranetwork.airdropmetintasi.airdrop.AirdropLocationSession;
import com.vioranetwork.airdropmetintasi.airdrop.AirdropOdulGUI;
import com.vioranetwork.airdropmetintasi.airdrop.AirdropSilGUI;
import com.vioranetwork.airdropmetintasi.airdrop.AirdropSureSession;
import com.vioranetwork.airdropmetintasi.airdrop.AirdropYonetimGUI;
import java.util.ArrayList;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

public class AirdropListener
implements Listener {
    private final AirDropMetinTasi plugin;

    public AirdropListener(AirDropMetinTasi plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onLocationSelect(PlayerInteractEvent event) {
        if (event.getAction() != Action.LEFT_CLICK_BLOCK) {
            return;
        }
        Player player = event.getPlayer();
        if (!AirdropLocationSession.selecting.containsKey(player.getUniqueId())) {
            return;
        }
        Block block = event.getClickedBlock();
        if (block == null) {
            return;
        }
        String isim = AirdropLocationSession.selecting.get(player.getUniqueId());
        String path = "airdroplar." + isim + ".konum";
        this.plugin.getAirdropManager().getAirdropConfig().set(path + ".world", (Object)block.getWorld().getName());
        this.plugin.getAirdropManager().getAirdropConfig().set(path + ".x", (Object)block.getX());
        this.plugin.getAirdropManager().getAirdropConfig().set(path + ".y", (Object)block.getY());
        this.plugin.getAirdropManager().getAirdropConfig().set(path + ".z", (Object)block.getZ());
        this.plugin.getAirdropManager().saveAirdroplar();
        AirdropLocationSession.selecting.remove(player.getUniqueId());
        player.sendMessage("\u00a78\u00bb \u00a7a\u2714 \u00a7aAirdrop konumu ayarland\u0131!");
        event.setCancelled(true);
    }

    @EventHandler
    public void onAirdropDrag(InventoryDragEvent event) {
        for (ActiveAirdrop airdrop : this.plugin.getAirdropSpawner().getAktifAirdroplar().values()) {
            if (airdrop.getInventory() == null || !event.getInventory().equals(airdrop.getInventory())) continue;
            event.setCancelled(true);
            return;
        }
    }

    @EventHandler
    public void onAirdropInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        for (ActiveAirdrop airdrop : this.plugin.getAirdropSpawner().getAktifAirdroplar().values()) {
            if (airdrop.getInventory() == null || !event.getInventory().equals(airdrop.getInventory())) continue;
            if (event.isShiftClick()) {
                event.setCancelled(true);
                return;
            }
            if (event.getClick().isKeyboardClick()) {
                event.setCancelled(true);
                return;
            }
            if (event.getClick() != ClickType.DOUBLE_CLICK) continue;
            event.setCancelled(true);
            return;
        }
    }

    @EventHandler
    public void onAirdropLoot(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        for (ActiveAirdrop airdrop : this.plugin.getAirdropSpawner().getAktifAirdroplar().values()) {
            if (airdrop.getInventory() == null || !event.getInventory().equals(airdrop.getInventory())) continue;
            if (!airdrop.isAcildi()) {
                event.setCancelled(true);
            }
            return;
        }
    }

    @EventHandler
    public void onAirdropClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        Block block = event.getClickedBlock();
        if (block == null) {
            return;
        }
        if (block.getType() != Material.CHEST) {
            return;
        }
        for (ActiveAirdrop airdrop : this.plugin.getAirdropSpawner().getAktifAirdroplar().values()) {
            if (!airdrop.getLocation().getBlock().equals(block)) continue;
            if (airdrop.isAcildi()) {
                return;
            }
            event.setCancelled(true);
            Player player = event.getPlayer();
            int kalan = airdrop.getKalanSure();
            int dakika = kalan / 60;
            int saniye = kalan % 60;
            player.sendMessage("\u00a78\u00bb \u00a7c\u2716 \u00a7cAirDrop hen\u00fcz a\u00e7\u0131lmad\u0131!");
            player.sendMessage("\u00a78  \u2503 \u00a77Kalan s\u00fcre: \u00a7e" + String.format("%02d:%02d", dakika, saniye));
            return;
        }
    }
}
