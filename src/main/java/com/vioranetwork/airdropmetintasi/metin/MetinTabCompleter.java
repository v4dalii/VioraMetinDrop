/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandSender
 *  org.bukkit.command.TabCompleter
 */
package com.vioranetwork.airdropmetintasi.metin;

import com.vioranetwork.airdropmetintasi.AirDropMetinTasi;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

public class MetinTabCompleter
implements TabCompleter {
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.isOp()) {
            return Collections.emptyList();
        }
        ArrayList<String> result = new ArrayList<String>();
        if (args.length == 1) {
            String[] komutlar;
            String girilen = args[0].toLowerCase();
            for (String komut : komutlar = new String[]{"olu\u015ftur", "konum", "baslat", "kaldir"}) {
                if (!komut.startsWith(girilen)) continue;
                result.add(komut);
            }
            return result;
        }
        if (args.length == 2) {
            if (args[0].equalsIgnoreCase("konum") || args[0].equalsIgnoreCase("baslat") || args[0].equalsIgnoreCase("kaldir") || args[0].equalsIgnoreCase("kald\u0131r")) {
                String girilen = args[1].toLowerCase();
                AirDropMetinTasi plugin = AirDropMetinTasi.getInstance();
                if (plugin.getConfigManager().getMetinConfig().getConfigurationSection("metinler") == null) {
                    return result;
                }
                for (String isim : plugin.getConfigManager().getMetinConfig().getConfigurationSection("metinler").getKeys(false)) {
                    if (!isim.toLowerCase().startsWith(girilen)) continue;
                    result.add(isim);
                }
            }
            return result;
        }
        return result;
    }
}

