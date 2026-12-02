/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.World
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 */
package com.vioranetwork.airdropmetintasi.metin;

import com.vioranetwork.airdropmetintasi.AirDropMetinTasi;
import com.vioranetwork.airdropmetintasi.metin.MetinLocationSession;
import java.util.Arrays;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class MetinCommand
implements CommandExecutor {
    private final AirDropMetinTasi plugin = AirDropMetinTasi.getInstance();

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Player player;
        boolean oyuncu = sender instanceof Player;
        player = oyuncu ? (Player)sender : null;
        if (oyuncu && !player.isOp()) {
            player.sendMessage(this.plugin.getConfigManager().getMessage("general.no-permission"));
            return true;
        }
        if (args.length >= 1 && args[0].equalsIgnoreCase("olu\u015ftur")) {
            if (!oyuncu) {
                sender.sendMessage("\u00a78\u00bb \u00a7c\u2716 \u00a7cBu komut sadece oyuncu taraf\u0131ndan kullan\u0131labilir.");
                return true;
            }
            if (args.length != 2) {
                player.sendMessage(this.plugin.getConfigManager().getMessage("metin.usage-create"));
                return true;
            }
            String isim = args[1].toLowerCase();
            String path = "metinler." + isim;
            if (this.plugin.getConfigManager().getMetinConfig().contains(path)) {
                player.sendMessage(this.plugin.getConfigManager().getMessage("metin.already-exists", this.capitalize(isim)));
                return true;
            }
            this.plugin.getMetinManager().create(isim, player.getLocation());
            player.sendMessage(this.plugin.getConfigManager().getMessage("metin.created", this.capitalize(isim)));
            return true;
        }
        if (args.length >= 1 && args[0].equalsIgnoreCase("konum")) {
            if (!oyuncu) {
                sender.sendMessage("\u00a78\u00bb \u00a7c\u2716 \u00a7cBu komut sadece oyuncu taraf\u0131ndan kullan\u0131labilir.");
                return true;
            }
            if (args.length != 2) {
                player.sendMessage(this.plugin.getConfigManager().getMessage("metin.usage-location"));
                return true;
            }
            String isim = args[1].toLowerCase();
            String path = "metinler." + isim;
            if (!this.plugin.getConfigManager().getMetinConfig().contains(path)) {
                player.sendMessage(this.plugin.getConfigManager().getMessage("metin.not-found", isim));
                return true;
            }
            MetinLocationSession.selecting.put(player.getUniqueId(), isim);
            player.sendMessage("\u00a75\u00a7lVioraNetwork \u00a78\u2503 \u00a7e" + this.capitalize(isim) + " \u00a77i\u00e7in konum belirlemek \u00fczere bir blo\u011fa \u00a7fSOL TIKLA\u00a77.");
            return true;
        }
        if (args.length >= 1 && (args[0].equalsIgnoreCase("baslat") || args[0].equalsIgnoreCase("ba\u015flat"))) {
            if (args.length != 2) {
                sender.sendMessage(this.plugin.getConfigManager().getMessage("metin.usage-start"));
                return true;
            }
            if (!this.plugin.getMetinListener().getAktifMetinler().isEmpty()) {
                sender.sendMessage("\u00a75\u00a7lVioraNetwork \u00a78\u2503 \u00a7cZaten aktif bir Metin Ta\u015f\u0131 var!");
                return true;
            }
            String isim = args[1].toLowerCase();
            String path = "metinler." + isim;
            if (!this.plugin.getConfigManager().getMetinConfig().contains(path)) {
                sender.sendMessage(this.plugin.getConfigManager().getMessage("metin.not-found", isim));
                return true;
            }
            String worldName = this.plugin.getConfigManager().getMetinConfig().getString(path + ".konum.world");
            if (worldName == null) {
                sender.sendMessage(this.plugin.getConfigManager().getMessage("metin.world-not-found"));
                return true;
            }
            World world = this.plugin.getServer().getWorld(worldName);
            if (world == null) {
                sender.sendMessage(this.plugin.getConfigManager().getMessage("metin.world-not-found"));
                return true;
            }
            int x = this.plugin.getConfigManager().getMetinConfig().getInt(path + ".konum.x");
            int y = this.plugin.getConfigManager().getMetinConfig().getInt(path + ".konum.y");
            int z = this.plugin.getConfigManager().getMetinConfig().getInt(path + ".konum.z");
            String blokIsmi = this.plugin.getConfigManager().getMetinConfig().getString(path + ".blok", "EMERALD_BLOCK");
            Material material = Material.matchMaterial((String)blokIsmi);
            if (material == null || !material.isBlock()) {
                material = Material.EMERALD_BLOCK;
            }
            Location location = new Location(world, (double)x, (double)y, (double)z);
            world.getBlockAt(location).setType(material);
            this.plugin.getMetinListener().startMetin(isim);
            sender.sendMessage("\u00a78\u00bb \u00a7a\u2714 \u00a7aMetin Ta\u015f\u0131 ba\u015flat\u0131ld\u0131: \u00a7e" + this.capitalize(isim));
            return true;
        }
        if (args.length >= 1 && (args[0].equalsIgnoreCase("kaldir") || args[0].equalsIgnoreCase("kald\u0131r"))) {
            World world;
            if (args.length != 2) {
                sender.sendMessage(this.plugin.getConfigManager().getMessage("metin.usage-remove"));
                return true;
            }
            String isim = args[1].toLowerCase();
            String path = "metinler." + isim;
            if (!this.plugin.getConfigManager().getMetinConfig().contains(path)) {
                sender.sendMessage(this.plugin.getConfigManager().getMessage("metin.not-found", isim));
                return true;
            }
            String worldName = this.plugin.getConfigManager().getMetinConfig().getString(path + ".konum.world");
            if (worldName != null && (world = Bukkit.getWorld((String)worldName)) != null) {
                int x = this.plugin.getConfigManager().getMetinConfig().getInt(path + ".konum.x");
                int y = this.plugin.getConfigManager().getMetinConfig().getInt(path + ".konum.y");
                int z = this.plugin.getConfigManager().getMetinConfig().getInt(path + ".konum.z");
                if (this.plugin.getMetinListener().getAktifMetinler().containsKey(isim)) {
                    world.getBlockAt(x, y, z).setType(Material.AIR);
                }
            }
            this.plugin.getMetinListener().removeMetin(isim);
            sender.sendMessage(this.plugin.getConfigManager().getMessage("metin.removed", this.capitalize(isim)));
            return true;
        }
        if (args.length == 0) {
            if (!oyuncu) {
                sender.sendMessage("\u00a78\u00bb \u00a7c\u2716 \u00a7cBu komut i\u00e7in oyuncu olmal\u0131s\u0131n.");
                return true;
            }
            MetinGUI.open(player);
            return true;
        }
        sender.sendMessage("\u00a78\u00bb \u00a7c\u2716 \u00a7cBilinmeyen kullan\u0131m.");
        return true;
    }

    private String capitalize(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        return text.substring(0, 1).toUpperCase() + text.substring(1).toLowerCase();
    }

    private void sendHelp(Player player) {
        player.sendMessage("\u00a75\u00a7lVioraNetwork \u00a78\u2503 \u00a7dMetin Ta\u015f\u0131 Komutlar\u0131");
        player.sendMessage("\u00a78  \u2503 \u00a7d/metintasi olu\u015ftur <isim>");
        player.sendMessage("\u00a78  \u2503 \u00a7d/metintasi konum <isim>");
        player.sendMessage("\u00a78  \u2503 \u00a7d/metintasi kaldir <isim>");
        player.sendMessage("\u00a78  \u2503 \u00a7d/metintasi baslat <isim>");
    }
}

