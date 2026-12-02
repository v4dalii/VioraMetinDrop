package com.vioranetwork.airdropmetintasi.airdrop;

import org.bukkit.entity.Player;

/**
 * Eski sınıf adı korunuyor; airdrop oluşturulduktan sonra açılan ekran artık
 * {@link AirdropOdulGUI} ile aynı (mevcut ödüller de görünür, Kaydet çalışır).
 */
public class AirdropEditGUI {

    public static void open(Player player, String isim) {
        AirdropOdulGUI.open(player, isim);
    }
}
