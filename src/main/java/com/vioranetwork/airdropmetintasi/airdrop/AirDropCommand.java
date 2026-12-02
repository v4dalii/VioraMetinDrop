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
package com.vioranetwork.airdropmetintasi.airdrop;

import com.vioranetwork.airdropmetintasi.AirDropMetinTasi;
import com.vioranetwork.airdropmetintasi.airdrop.ActiveAirdrop;
import com.vioranetwork.airdropmetintasi.airdrop.AirdropGUI;
import com.vioranetwork.airdropmetintasi.airdrop.AirdropLocationSession;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class AirDropCommand
implements CommandExecutor {
    private final AirDropMetinTasi plugin;

    public AirDropCommand(AirDropMetinTasi plugin) {
        this.plugin = plugin;
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Player player;
        boolean oyuncu = sender instanceof Player;
        player = oyuncu ? (Player)sender : null;
        if (oyuncu && !player.isOp()) {
            player.sendMessage("\u00a78\u00bb \u00a7c\u2716 \u00a7cBu komutu kullanamazs\u0131n.");
            return true;
        }
        if (args.length >= 2 && args[0].equalsIgnoreCase("belirle")) {
            if (!oyuncu) {
                sender.sendMessage("\u00a78\u00bb \u00a7c\u2716 \u00a7cBu komut sadece oyuncu taraf\u0131ndan kullan\u0131labilir.");
                return true;
            }
            String isim = args[1];
            if (!this.plugin.getAirdropManager().exists(isim)) {
                player.sendMessage("\u00a78\u00bb \u00a7c\u2716 \u00a7cB\u00f6yle bir airdrop yok.");
                return true;
            }
            AirdropLocationSession.selecting.put(player.getUniqueId(), isim);
            player.sendMessage("\u00a78\u00bb \u00a7a\u2714 \u00a7aAirdrop konumu i\u00e7in bir blo\u011fa sol t\u0131kla.");
            return true;
        }
        if (args.length >= 1 && args[0].equalsIgnoreCase("liste")) {
            sender.sendMessage("\u00a75\u00a7lVioraNetwork \u00a78\u2503 \u00a7dKay\u0131tl\u0131 Airdroplar:");
            if (this.plugin.getAirdropManager().getAirdroplar().isEmpty()) {
                sender.sendMessage("\u00a78\u00bb \u00a7c\u2716 \u00a7cHi\u00e7 airdrop yok.");
                return true;
            }
            for (String isim : this.plugin.getAirdropManager().getAirdroplar().keySet()) {
                sender.sendMessage("\u00a78  \u2503 \u00a77- \u00a7f" + isim);
            }
            return true;
        }
        if (args.length >= 2 && (args[0].equalsIgnoreCase("ba\u015flat") || args[0].equalsIgnoreCase("baslat"))) {
            String isim = args[1].toLowerCase();
            if (!this.plugin.getAirdropManager().exists(isim)) {
                sender.sendMessage("\u00a78\u00bb \u00a7c\u2716 \u00a7cB\u00f6yle bir airdrop yok.");
                return true;
            }
            String path = "airdroplar." + isim + ".konum";
            String worldName = this.plugin.getAirdropManager().getAirdropConfig().getString(path + ".world");
            if (worldName == null) {
                sender.sendMessage("\u00a78\u00bb \u00a7c\u2716 \u00a7cBu airdropun konumu ayarlanmam\u0131\u015f.");
                return true;
            }
            World world = Bukkit.getWorld((String)worldName);
            if (world == null) {
                sender.sendMessage("\u00a78\u00bb \u00a7c\u2716 \u00a7cD\u00fcnya bulunamad\u0131.");
                return true;
            }
            double x = this.plugin.getAirdropManager().getAirdropConfig().getDouble(path + ".x");
            double y = this.plugin.getAirdropManager().getAirdropConfig().getDouble(path + ".y");
            double z = this.plugin.getAirdropManager().getAirdropConfig().getDouble(path + ".z");
            Location location = new Location(world, x, y, z);
            int sure = this.plugin.getAirdropManager().getAirdropConfig().getInt("airdroplar." + isim + ".sure");
            this.plugin.getAirdropSpawner().spawn(isim, location, sure);
            sender.sendMessage("\u00a78\u00bb \u00a7a\u2714 \u00a7aAirdrop spawn edildi!");
            return true;
        }
        if (args.length >= 2 && (args[0].equalsIgnoreCase("kaldir") || args[0].equalsIgnoreCase("kald\u0131r"))) {
            String isim = args[1].toLowerCase();
            ActiveAirdrop airdrop = this.plugin.getAirdropSpawner().getAktifAirdroplar().get(isim);
            if (airdrop == null) {
                sender.sendMessage("\u00a78\u00bb \u00a7c\u2716 \u00a7cBu isimde aktif airdrop yok.");
                return true;
            }
            if (airdrop.getLocation().getBlock().getType() == Material.CHEST) {
                airdrop.getLocation().getBlock().setType(Material.AIR);
            }
            if (airdrop.getHologram() != null) {
                airdrop.getHologram().sil();
            }
            this.plugin.getAirdropSpawner().getAktifAirdroplar().remove(isim);
            sender.sendMessage("\u00a78\u00bb \u00a7a\u2714 \u00a7aAirdrop kald\u0131r\u0131ld\u0131!");
            return true;
        }
        if (args.length == 0) {
            if (!oyuncu) {
                sender.sendMessage("\u00a78\u00bb \u00a7c\u2716 \u00a7cBu komut i\u00e7in oyuncu olmal\u0131s\u0131n.");
                return true;
            }
            player.sendMessage("\u00a75\u00a7lVioraNetwork \u00a78\u2503 \u00a7dAirdrop men\u00fcs\u00fc a\u00e7\u0131l\u0131yor...");
            AirdropGUI.open(player);
            return true;
        }
        sender.sendMessage("\u00a78\u00bb \u00a7c\u2716 \u00a7cBilinmeyen kullan\u0131m.");
        return true;
    }
}

