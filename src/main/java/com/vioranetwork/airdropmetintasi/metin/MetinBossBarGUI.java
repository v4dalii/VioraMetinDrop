package com.vioranetwork.airdropmetintasi.metin;

import com.vioranetwork.airdropmetintasi.AirDropMetinTasi;
import com.vioranetwork.airdropmetintasi.airdrop.GuiUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public class MetinBossBarGUI {

    public static final int SLOT_RENK = 11;
    public static final int SLOT_STIL = 13;
    public static final int SLOT_TEXT = 15;
    public static final int SLOT_PLACEHOLDER = 21;
    public static final int SLOT_SIFIRLA = 23;
    public static final int SLOT_GERI = 31;

    public static Material renkIkon(String renk) {
        switch (renk) {
            case "PINK": return Material.PINK_DYE;
            case "BLUE": return Material.BLUE_DYE;
            case "RED": return Material.RED_DYE;
            case "GREEN": return Material.LIME_DYE;
            case "YELLOW": return Material.YELLOW_DYE;
            case "PURPLE": return Material.PURPLE_DYE;
            default: return Material.WHITE_DYE;
        }
    }

    public static void open(Player player, String isim) {
        AirDropMetinTasi plugin = AirDropMetinTasi.getInstance();
        MetinManager m = plugin.getMetinManager();
        String renk = m.getRenk(isim);
        String stil = m.getStil(isim);
        String text = m.getText(isim);
        String onizleme = plugin.getMetinListener().formatText(isim, text, m.getCan(isim) * 0.75, m.getCan(isim), 2, m.getSure(isim), "Steve");

        Inventory inv = MetinGuiHolder.create(MetinGuiHolder.Type.BOSSBAR, isim, 1, 36,
                GuiUtil.c("&5&lMetin Taşı &8» &fBossBar &8(" + MetinManager.capitalize(isim) + ")"));
        GuiUtil.frame(inv);
        inv.setItem(4, GuiUtil.item(Material.NAME_TAG, "&d&lÖnizleme",
                "&7Örnek değerlerle (%75 can, 2 oyuncu):",
                " ",
                onizleme));
        inv.setItem(SLOT_RENK, GuiUtil.item(renkIkon(renk), "&d&l◉ Renk",
                "&7Şu an: &f" + MetinManager.renkAdi(renk),
                " ",
                "&eSol tık&7: sonraki renk",
                "&eSağ tık&7: önceki renk"));
        inv.setItem(SLOT_STIL, GuiUtil.item(Material.COMPARATOR, "&d&l▤ Stil (Tip)",
                "&7Şu an: &f" + MetinManager.stilAdi(stil),
                " ",
                "&eSol tık&7: sonraki stil",
                "&eSağ tık&7: önceki stil"));
        inv.setItem(SLOT_TEXT, GuiUtil.item(Material.WRITABLE_BOOK, "&d&l✎ Yazı",
                "&7Şu an:",
                "&f" + GuiUtil.raw(text),
                " ",
                "&e» Tıkla, sonra yeni yazıyı yaz",
                "&8Renk kodları için & kullan"));
        inv.setItem(SLOT_PLACEHOLDER, GuiUtil.item(Material.BOOK, "&b&lKullanılabilir Placeholderlar",
                "&f%metin% &7- Metin taşı ismi",
                "&f%can% &7- Kalan can",
                "&f%maxcan% &7- Toplam can",
                "&f%yuzde% &7- Can yüzdesi",
                "&f%oyuncu% &7- Taşın yanındaki oyuncu sayısı",
                "&f%sure% &7- Kendini kaldırmasına kalan süre",
                "&f%son_vuran% &7- Son vuran oyuncu"));
        inv.setItem(SLOT_SIFIRLA, GuiUtil.item(Material.HOPPER, "&6&l⟲ Yazıyı Sıfırla",
                "&7Varsayılan yazıya döndürür:",
                "&f" + GuiUtil.raw(MetinManager.DEFAULT_TEXT),
                " ",
                "&e» Tıkla"));
        inv.setItem(SLOT_GERI, GuiUtil.item(Material.ARROW, "&c← Geri"));
        GuiUtil.fillEmpty(inv, Material.GRAY_STAINED_GLASS_PANE);
        player.openInventory(inv);
    }
}
