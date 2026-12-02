package com.vioranetwork.airdropmetintasi.metin;

import com.vioranetwork.airdropmetintasi.airdrop.GuiUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public class MetinSilOnayGUI {

    public static final int SLOT_ONAY = 11;
    public static final int SLOT_IPTAL = 15;

    public static void open(Player player, String isim) {
        Inventory inv = MetinGuiHolder.create(MetinGuiHolder.Type.SIL_ONAY, isim, 1, 27,
                GuiUtil.c("&4&lMetin Taşı &8» &cSilmeyi Onayla"));
        GuiUtil.frame(inv);
        inv.setItem(SLOT_ONAY, GuiUtil.item(Material.LIME_CONCRETE, "&a&l✔ Evet, sil",
                "&e" + MetinManager.capitalize(isim) + " &7kalıcı olarak silinecek."));
        inv.setItem(13, MetinGuiUtil.metinItem(isim, "&c"));
        inv.setItem(SLOT_IPTAL, GuiUtil.item(Material.RED_CONCRETE, "&c&l✖ Vazgeç", "&7Hiçbir şey silinmez."));
        GuiUtil.fillEmpty(inv, Material.GRAY_STAINED_GLASS_PANE);
        player.openInventory(inv);
    }
}
