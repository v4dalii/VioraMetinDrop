package com.vioranetwork.airdropmetintasi.metin;

import com.vioranetwork.airdropmetintasi.AirDropMetinTasi;
import com.vioranetwork.airdropmetintasi.airdrop.GuiUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public class MetinAyarGUI {

    public static final int SLOT_CAN = 10;
    public static final int SLOT_BLOK = 12;
    public static final int SLOT_SURE = 14;
    public static final int SLOT_MENZIL = 16;
    public static final int SLOT_HASAR = 20;
    public static final int SLOT_KRITIK = 22;
    public static final int SLOT_KILIC = 24;
    public static final int SLOT_GERI = 31;

    public static void open(Player player, String isim) {
        MetinManager m = AirDropMetinTasi.getInstance().getMetinManager();
        Inventory inv = MetinGuiHolder.create(MetinGuiHolder.Type.AYAR, isim, 1, 36,
                GuiUtil.c("&5&lMetin Taşı &8» &fAyarlar &8(" + MetinManager.capitalize(isim) + ")"));
        GuiUtil.frame(inv);
        inv.setItem(4, MetinGuiUtil.metinItem(isim, "&d"));
        inv.setItem(SLOT_CAN, GuiUtil.item(Material.GOLDEN_APPLE, "&c&l❤ Can",
                "&7Taşın toplam canı.",
                "&7Şu an: &f" + MetinManager.formatNumber(m.getCan(isim)),
                "&8Vuruş başına hasar aşağıdan ayarlanır.",
                " ",
                "&e» Tıkla, sonra yeni canı yaz"));
        inv.setItem(SLOT_BLOK, GuiUtil.item(m.getIkon(isim), "&a&l▣ Blok",
                "&7Taşın görüneceği blok.",
                "&7Şu an: &f" + m.getBlokAdi(isim),
                " ",
                "&e» Tıkla, sonra blok adını yaz",
                "&8Örn: EMERALD_BLOCK, DIAMOND_BLOCK"));
        inv.setItem(SLOT_SURE, GuiUtil.item(Material.CLOCK, "&b&l⌚ Kalma Süresi",
                "&7Kimse kırmazsa taş bu süre sonunda",
                "&7kendini kaldırır (bossbarda görünür).",
                "&7Şu an: &f" + MetinManager.formatTime(m.getSure(isim)) + " &7(" + m.getSure(isim) + " sn)",
                " ",
                "&e» Tıkla, sonra saniyeyi yaz"));
        inv.setItem(SLOT_MENZIL, GuiUtil.item(Material.SPYGLASS, "&e&l◎ Oyuncu Menzili",
                "&7%oyuncu% için sayılan yakınlık.",
                "&7Taşın X ve Z konumundan her yöne",
                "&7bu kadar blok (Y önemsiz).",
                "&7Şu an: &f" + m.getMenzil(isim) + " blok",
                " ",
                "&e» Tıkla, sonra blok sayısını yaz"));
        inv.setItem(SLOT_HASAR, GuiUtil.item(Material.IRON_SWORD, "&c&l⚔ Vuruş Hasarı",
                "&7Normal bir vuruşun taşa verdiği hasar.",
                "&7Şu an: &f" + MetinManager.formatNumber(m.getHasar(isim)),
                " ",
                "&e» Tıkla, sonra yeni hasarı yaz"));
        inv.setItem(SLOT_KRITIK, GuiUtil.item(Material.DIAMOND_SWORD, "&6&l✦ Kritik Hasarı",
                "&7Kritik vuruşun (zıplayarak) verdiği hasar.",
                "&7Şu an: &f" + MetinManager.formatNumber(m.getKritikHasar(isim)),
                " ",
                "&e» Tıkla, sonra yeni hasarı yaz"));
        inv.setItem(SLOT_KILIC, GuiUtil.item(Material.NETHERITE_SWORD, "&d&l⚒ Gerekli Kılıç",
                "&7Taşa hangi kılıçlarla vurulabilir.",
                "&7Şu an: &f" + m.kilicOzeti(isim),
                " ",
                "&e» Tıkla, kılıç türlerini seç"));
        inv.setItem(SLOT_GERI, GuiUtil.item(Material.ARROW, "&c← Geri"));
        GuiUtil.fillEmpty(inv, Material.GRAY_STAINED_GLASS_PANE);
        player.openInventory(inv);
    }
}
