package com.vioranetwork.airdropmetintasi.metin;

import com.vioranetwork.airdropmetintasi.AirDropMetinTasi;
import com.vioranetwork.airdropmetintasi.airdrop.GuiUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public class MetinGUI {

    public static final int SLOT_YENI = 11;
    public static final int SLOT_YONET = 13;
    public static final int SLOT_SIL = 15;
    public static final int SLOT_KAPAT = 22;

    public static void open(Player player) {
        MetinManager m = AirDropMetinTasi.getInstance().getMetinManager();
        int aktif = AirDropMetinTasi.getInstance().getMetinListener().getAktifMetinler().size();
        Inventory inv = MetinGuiHolder.create(MetinGuiHolder.Type.MENU, null, 1, 27, GuiUtil.c("&5&lMetin Taşı &8» &fMenü"));
        GuiUtil.frame(inv);
        inv.setItem(4, GuiUtil.item(Material.NETHER_STAR, "&d&lMetin Taşı Sistemi",
                "&7Kayıtlı metin taşı: &f" + m.getIsimler().size(),
                "&7Sahada aktif: &f" + aktif));
        inv.setItem(SLOT_YENI, GuiUtil.item(Material.EMERALD_BLOCK, "&a&l✚ Yeni Metin Taşı",
                "&7Bulunduğun konumda yeni bir",
                "&7metin taşı kaydı oluştur.",
                " ",
                "&e» Tıkla ve sohbete ismi yaz"));
        inv.setItem(SLOT_YONET, GuiUtil.item(Material.BOOK, "&e&l✎ Metin Taşlarını Yönet",
                "&7Can, ödül, bossbar ve süreyi düzenle,",
                "&7taşı başlat.",
                " ",
                "&e» Tıkla"));
        inv.setItem(SLOT_SIL, GuiUtil.item(Material.REDSTONE_BLOCK, "&c&l✖ Metin Taşı Sil",
                "&7Kayıtlı bir metin taşını kalıcı",
                "&7olarak sil.",
                " ",
                "&e» Tıkla"));
        inv.setItem(SLOT_KAPAT, GuiUtil.item(Material.BARRIER, "&c Kapat"));
        GuiUtil.fillEmpty(inv, Material.GRAY_STAINED_GLASS_PANE);
        player.openInventory(inv);
    }
}
