package com.vioranetwork.airdropmetintasi.metin;

import com.vioranetwork.airdropmetintasi.AirDropMetinTasi;
import com.vioranetwork.airdropmetintasi.airdrop.GuiUtil;
import java.util.Set;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

/** Metin taşına vurmaya izin verilen kılıç türlerini seçme ekranı. */
public class MetinKilicGUI {

    /** MetinManager.KILICLAR sırasıyla kılıçların durduğu slotlar. */
    public static final int[] SLOTS = new int[]{10, 11, 12, 14, 15, 16};
    public static final int SLOT_GERI = 22;

    public static void open(Player player, String isim) {
        MetinManager m = AirDropMetinTasi.getInstance().getMetinManager();
        Set<Material> secili = m.getKiliclar(isim);
        Inventory inv = MetinGuiHolder.create(MetinGuiHolder.Type.KILIC, isim, 1, 27,
                GuiUtil.c("&5&lMetin Taşı &8» &fGerekli Kılıç &8(" + MetinManager.capitalize(isim) + ")"));
        GuiUtil.frame(inv);
        for (int i = 0; i < MetinManager.KILICLAR.length; ++i) {
            Material kilic = MetinManager.KILICLAR[i];
            boolean acik = secili.contains(kilic);
            ItemStack item = GuiUtil.item(kilic, (acik ? "&a&l✔ " : "&c&l✖ ") + MetinManager.kilicAdi(kilic),
                    "&7Durum: " + (acik ? "&aVurulabilir" : "&cVurulamaz"),
                    " ",
                    "&e» Tıkla, aç/kapat");
            inv.setItem(SLOTS[i], item);
        }
        inv.setItem(SLOT_GERI, GuiUtil.item(Material.ARROW, "&c← Geri", "&7Taş ayarlarına dön."));
        GuiUtil.fillEmpty(inv, Material.GRAY_STAINED_GLASS_PANE);
        player.openInventory(inv);
    }
}
