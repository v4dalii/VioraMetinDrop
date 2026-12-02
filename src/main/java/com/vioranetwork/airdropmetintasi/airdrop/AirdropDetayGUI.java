package com.vioranetwork.airdropmetintasi.airdrop;

import com.vioranetwork.airdropmetintasi.AirDropMetinTasi;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public class AirdropDetayGUI {

    public static final int SLOT_BASLAT = 10;
    public static final int SLOT_KONUM = 12;
    public static final int SLOT_ODUL = 14;
    public static final int SLOT_SURE = 16;
    public static final int SLOT_GERI = 29;
    public static final int SLOT_KAPAT = 31;
    public static final int SLOT_KALDIR = 33;

    public static void open(Player player, String isim) {
        int sure = AirDropMetinTasi.getInstance().getAirdropManager().getAirdropConfig().getInt("airdroplar." + isim + ".sure", 300);
        Inventory inv = AirdropGuiHolder.create(AirdropGuiHolder.Type.DETAY, isim, 1, 36,
                GuiUtil.c("&5&lAirdrop &8» &f" + isim));
        GuiUtil.frame(inv);
        inv.setItem(4, GuiUtil.airdropItem(isim, "&d"));
        inv.setItem(SLOT_BASLAT, GuiUtil.item(Material.EMERALD_BLOCK, "&a&l▶ Başlat",
                "&7Airdropu ayarlı konumda başlatır.",
                " ",
                "&e» Tıkla"));
        inv.setItem(SLOT_KONUM, GuiUtil.item(Material.COMPASS, "&e&l⌖ Konum",
                "&7Şu an: " + GuiUtil.locationText(isim),
                " ",
                "&e» Tıkla, sonra bir bloğa sol tıkla"));
        inv.setItem(SLOT_ODUL, GuiUtil.item(Material.ENDER_CHEST, "&6&l✦ Ödülleri Düzenle",
                "&7Sandıktan çıkacak eşyaları belirle.",
                " ",
                "&e» Tıkla"));
        inv.setItem(SLOT_SURE, GuiUtil.item(Material.CLOCK, "&b&l⌚ Süreyi Ayarla",
                "&7Şu an: &f" + GuiUtil.durationText(sure),
                " ",
                "&e» Tıkla, sonra saniyeyi yaz"));
        inv.setItem(SLOT_GERI, GuiUtil.item(Material.ARROW, "&c← Geri", "&7Airdrop listesine dön."));
        inv.setItem(SLOT_KAPAT, GuiUtil.item(Material.BARRIER, "&c Kapat"));
        inv.setItem(SLOT_KALDIR, GuiUtil.item(Material.REDSTONE_BLOCK, "&c&l✖ Sahadan Kaldır",
                "&7Şu an sahada olan bu airdropu",
                "&7kaldırır. &8(Kayıt silinmez)",
                " ",
                "&e» Tıkla"));
        GuiUtil.fillEmpty(inv, Material.GRAY_STAINED_GLASS_PANE);
        player.openInventory(inv);
    }
}
