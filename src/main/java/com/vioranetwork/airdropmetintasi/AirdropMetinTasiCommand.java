/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 */
package com.vioranetwork.airdropmetintasi;

import com.vioranetwork.airdropmetintasi.AirDropMetinTasi;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class AirdropMetinTasiCommand
implements CommandExecutor {
    private final AirDropMetinTasi plugin;

    public AirdropMetinTasiCommand(AirDropMetinTasi plugin) {
        this.plugin = plugin;
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("airdropmetintasi.reload")) {
            sender.sendMessage("\u00a78\u00bb \u00a7c\u2716 \u00a7cBu komutu kullanamazs\u0131n.");
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            this.plugin.reloadPlugin();
            sender.sendMessage("\u00a78\u00bb \u00a7a\u2714 \u00a7aAirDrop-MetinTasi yeniden y\u00fcklendi!");
            return true;
        }
        sender.sendMessage("\u00a78\u00bb \u00a7e\u27a4 \u00a7eKullan\u0131m: /airdrop-metintasi reload");
        return true;
    }
}

