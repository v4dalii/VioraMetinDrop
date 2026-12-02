package com.vioranetwork.airdropmetintasi.airdrop;

import com.vioranetwork.airdropmetintasi.AirDropMetinTasi;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public class AirdropGUI {

    public static final int SLOT_YENI = 11;
    public static final int SLOT_YONET = 13;
    public static final int SLOT_SIL = 15;
    public static final int SLOT_KAPAT = 22;

    public static void open(Player player) {
        int toplam = AirDropMetinTasi.getInstance().getAirdropManager().getAirdroplar().size();
        Inventory inv = AirdropGuiHolder.create(AirdropGuiHolder.Type.MENU, null, 1, 27, GuiUtil.c("&5&lAirdrop &8» &fMenü"));
        GuiUtil.frame(inv);
        inv.setItem(4, GuiUtil.item(Material.NETHER_STAR, "&d&lAirdrop Sistemi",
                "&7Kayıtlı airdrop: &f" + toplam,
                "&7Bir işlem seçerek devam et."));
        inv.setItem(SLOT_YENI, GuiUtil.item(Material.CHEST, "&a&l✚ Yeni Airdrop",
                "&7Yeni bir airdrop oluştur.",
                " ",
                "&e» Tıkla ve sohbete ismi yaz"));
        inv.setItem(SLOT_YONET, GuiUtil.item(Material.BOOK, "&e&l✎ Airdropları Yönet",
                "&7Süre, konum ve ödülleri düzenle,",
                "&7airdropu başlat.",
                " ",
                "&e» Tıkla"));
        inv.setItem(SLOT_SIL, GuiUtil.item(Material.REDSTONE_BLOCK, "&c&l✖ Airdrop Sil",
                "&7Kayıtlı bir airdropu kalıcı",
                "&7olarak sil.",
                " ",
                "&e» Tıkla"));
        inv.setItem(SLOT_KAPAT, GuiUtil.item(Material.BARRIER, "&c Kapat"));
        GuiUtil.fillEmpty(inv, Material.GRAY_STAINED_GLASS_PANE);
        player.openInventory(inv);
    }
}
