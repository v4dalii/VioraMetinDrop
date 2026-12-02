package com.vioranetwork.airdropmetintasi.metin;

import com.vioranetwork.airdropmetintasi.airdrop.GuiUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public class MetinDetayGUI {

    public static final int SLOT_BASLAT = 10;
    public static final int SLOT_KONUM = 12;
    public static final int SLOT_AYAR = 14;
    public static final int SLOT_BOSSBAR = 16;
    public static final int SLOT_ESYA = 20;
    public static final int SLOT_KOMUT = 22;
    public static final int SLOT_KALDIR = 24;
    public static final int SLOT_GERI = 30;
    public static final int SLOT_KAPAT = 32;

    public static void open(Player player, String isim) {
        MetinManager m = com.vioranetwork.airdropmetintasi.AirDropMetinTasi.getInstance().getMetinManager();
        Inventory inv = MetinGuiHolder.create(MetinGuiHolder.Type.DETAY, isim, 1, 45,
                GuiUtil.c("&5&lMetin Taşı &8» &f" + MetinManager.capitalize(isim)));
        GuiUtil.frame(inv);
        inv.setItem(4, MetinGuiUtil.metinItem(isim, "&d"));
        inv.setItem(SLOT_BASLAT, GuiUtil.item(Material.EMERALD_BLOCK, "&a&l▶ Başlat",
                "&7Metin taşını ayarlı konumda başlatır.",
                "&8(Aynı anda tek aktif taş olabilir)",
                " ",
                "&e» Tıkla"));
        inv.setItem(SLOT_KONUM, GuiUtil.item(Material.COMPASS, "&e&l⌖ Konum",
                "&7Şu an: " + m.locationText(isim),
                " ",
                "&e» Tıkla, sonra bir bloğa sol tıkla"));
        inv.setItem(SLOT_AYAR, GuiUtil.item(Material.ANVIL, "&b&l⚙ Taş Ayarları",
                "&7Can, blok, süre ve menzil.",
                " ",
                "&e» Tıkla"));
        inv.setItem(SLOT_BOSSBAR, GuiUtil.item(Material.DRAGON_HEAD, "&d&l❖ BossBar Ayarları",
                "&7Renk, stil ve yazı.",
                " ",
                "&e» Tıkla"));
        inv.setItem(SLOT_ESYA, GuiUtil.item(Material.ENDER_CHEST, "&6&l✦ Ödül Eşyaları",
                "&7Taş kırılınca verilecek eşyalar.",
                "&7Şu an: &f" + m.getItemler(isim).size() + " &7eşya",
                " ",
                "&e» Tıkla"));
        inv.setItem(SLOT_KOMUT, GuiUtil.item(Material.COMMAND_BLOCK, "&6&l⌨ Ödül Komutları",
                "&7Taş kırılınca konsoldan çalışacak",
                "&7komutlar. Şu an: &f" + m.getKomutlar(isim).size() + " &7komut",
                " ",
                "&e» Tıkla"));
        inv.setItem(SLOT_KALDIR, GuiUtil.item(Material.REDSTONE_BLOCK, "&c&l✖ Sahadan Kaldır",
                "&7Şu an sahada olan bu taşı kaldırır.",
                "&8(Kayıt silinmez)",
                " ",
                "&e» Tıkla"));
        inv.setItem(SLOT_GERI, GuiUtil.item(Material.ARROW, "&c← Geri", "&7Metin listesine dön."));
        inv.setItem(SLOT_KAPAT, GuiUtil.item(Material.BARRIER, "&c Kapat"));
        GuiUtil.fillEmpty(inv, Material.GRAY_STAINED_GLASS_PANE);
        player.openInventory(inv);
    }
}
