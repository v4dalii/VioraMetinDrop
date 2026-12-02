package com.vioranetwork.airdropmetintasi.metin;

import com.vioranetwork.airdropmetintasi.AirDropMetinTasi;
import com.vioranetwork.airdropmetintasi.airdrop.GuiUtil;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

/** Metin taşı ödül eşyaları editörü (airdrop editörüyle aynı kullanım). */
public class MetinOdulGUI {

    public static final int REWARD_SLOTS = 27;
    public static final int SLOT_IPTAL = 38;
    public static final int SLOT_KAYDET = 40;
    public static final int SLOT_TEMIZLE = 42;

    public static void open(Player player, String isim) {
        AirDropMetinTasi plugin = AirDropMetinTasi.getInstance();
        Inventory inv = MetinGuiHolder.create(MetinGuiHolder.Type.ODUL, isim, 1, 45,
                GuiUtil.c("&5&lÖdüller &8» &f" + MetinManager.capitalize(isim)));

        for (String odul : plugin.getMetinManager().getItemler(isim)) {
            ItemStack item = plugin.getRewardManager().parseReward(odul);
            if (item == null) continue;
            int bos = inv.firstEmpty();
            if (bos < 0 || bos >= REWARD_SLOTS) break;
            inv.setItem(bos, item);
        }

        ItemStack mor = GuiUtil.pane(Material.PURPLE_STAINED_GLASS_PANE);
        for (int i = REWARD_SLOTS; i < REWARD_SLOTS + 9; ++i) {
            inv.setItem(i, mor);
        }
        inv.setItem(31, GuiUtil.item(Material.BOOK, "&d&lNasıl kullanılır?",
                "&7Bu alan taşı kıran oyuncuya verilecek",
                "&7eşyaları gösterir.",
                " ",
                "&f• Kendi envanterindeki eşyaya",
                "&f  &aSol tık&f: tüm yığını ekler",
                "&f  &aSağ tık&f: 1 adet ekler",
                "&f• Ödül alanındaki eşyaya",
                "&f  &cSol tık&f: kaldırır",
                "&f  &eSağ tık&f: 1 azaltır",
                "&f  &eShift+Sağ tık&f: 1 arttırır",
                " ",
                "&8Eşyaların kopyası alınır, envanterin değişmez."));
        inv.setItem(SLOT_IPTAL, GuiUtil.item(Material.RED_CONCRETE, "&c&l✖ İptal", "&7Değişiklikleri kaydetmeden çık."));
        inv.setItem(SLOT_KAYDET, GuiUtil.item(Material.LIME_CONCRETE, "&a&l✔ Kaydet",
                "&7Ödülleri kaydet.", "&7En fazla &f" + REWARD_SLOTS + " &7eşya."));
        inv.setItem(SLOT_TEMIZLE, GuiUtil.item(Material.ORANGE_CONCRETE, "&6&l⟲ Temizle",
                "&7Ödül alanını boşaltır.", "&8(Kaydedene kadar kalıcı değil)"));
        for (int i = REWARD_SLOTS + 9; i < 45; ++i) {
            if (inv.getItem(i) != null) continue;
            inv.setItem(i, GuiUtil.pane(Material.BLACK_STAINED_GLASS_PANE));
        }
        player.openInventory(inv);
    }
}
