/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.ChatColor
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.player.AsyncPlayerChatEvent
 *  org.bukkit.plugin.Plugin
 */
package com.vioranetwork.airdropmetintasi.airdrop;

import com.vioranetwork.airdropmetintasi.AirDropMetinTasi;
import com.vioranetwork.airdropmetintasi.airdrop.AirdropCreateSession;
import com.vioranetwork.airdropmetintasi.airdrop.AirdropEditGUI;
import com.vioranetwork.airdropmetintasi.airdrop.AirdropSureSession;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.plugin.Plugin;

public class AirdropChatListener
implements Listener {
    private final AirDropMetinTasi plugin;

    public AirdropChatListener(AirDropMetinTasi plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        if (!AirdropCreateSession.waiting.contains(player.getUniqueId()) && !AirdropSureSession.waiting.containsKey(player.getUniqueId())) {
            return;
        }
        if (AirdropSureSession.waiting.containsKey(player.getUniqueId())) {
            int sure;
            event.setCancelled(true);
            String isim = AirdropSureSession.waiting.get(player.getUniqueId());
            try {
                sure = Integer.parseInt(event.getMessage());
            }
            catch (Exception e) {
                player.sendMessage("\u00a78\u00bb \u00a7c\u2716 \u00a7cSadece say\u0131 gir.");
                return;
            }
            this.plugin.getAirdropManager().getAirdropConfig().set("airdroplar." + isim + ".sure", (Object)sure);
            this.plugin.getAirdropManager().saveAirdroplar();
            AirdropSureSession.waiting.remove(player.getUniqueId());
            player.sendMessage("\u00a78\u00bb \u00a7a\u2714 \u00a7aAirdrop s\u00fcresi ayarland\u0131: \u00a7e" + sure + " saniye");
            return;
        }
        event.setCancelled(true);
        String mesaj = event.getMessage().trim();
        if (mesaj.equalsIgnoreCase("iptal")) {
            AirdropCreateSession.waiting.remove(player.getUniqueId());
            player.sendMessage("\u00a78\u00bb \u00a7c\u2716 \u00a7cAirdrop olu\u015fturma i\u015flemi iptal edildi.");
            return;
        }
        String isim = mesaj.toLowerCase();
        if (isim.contains(" ")) {
            player.sendMessage("\u00a78\u00bb \u00a7c\u2716 \u00a7cAirdrop ismi bo\u015fluk i\u00e7eremez.");
            return;
        }
        if (isim.contains(" ")) {
            player.sendMessage("\u00a78\u00bb \u00a7c\u2716 \u00a7cAirdrop ismi bo\u015fluk i\u00e7eremez.");
            return;
        }
        if (this.plugin.getAirdropManager().exists(isim)) {
            player.sendMessage("\u00a78\u00bb \u00a7c\u2716 \u00a7cBu isimde airdrop zaten var.");
            return;
        }
        this.plugin.getAirdropManager().create(isim);
        AirdropCreateSession.waiting.remove(player.getUniqueId());
        player.sendMessage("\u00a78\u00bb \u00a7a\u2714 \u00a7aAirdrop olu\u015fturuldu: \u00a7e" + ChatColor.GREEN + isim);
        player.sendMessage("\u00a78  \u2503 \u00a77\u015eimdi \u00f6d\u00fcl edit\u00f6r\u00fc a\u00e7\u0131l\u0131yor...");
        this.plugin.getServer().getScheduler().runTask((Plugin)this.plugin, () -> AirdropEditGUI.open(player, isim));
    }
}

