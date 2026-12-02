/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandSender
 *  org.bukkit.command.TabCompleter
 */
package com.vioranetwork.airdropmetintasi.airdrop;

import com.vioranetwork.airdropmetintasi.AirDropMetinTasi;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

public class AirdropTabCompleter
implements TabCompleter {
    private final AirDropMetinTasi plugin;

    public AirdropTabCompleter(AirDropMetinTasi plugin) {
        this.plugin = plugin;
    }

    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        ArrayList<String> liste = new ArrayList<String>();
        if (args.length == 1) {
            liste.add("belirle");
            liste.add("ba\u015flat");
            liste.add("liste");
            liste.add("kaldir");
        }
        if (args.length == 2 && (args[0].equalsIgnoreCase("belirle") || args[0].equalsIgnoreCase("ba\u015flat") || args[0].equalsIgnoreCase("kaldir")) && this.plugin.getAirdropManager() != null) {
            liste.addAll(this.plugin.getAirdropManager().getAirdroplar().keySet());
        }
        return liste;
    }
}

