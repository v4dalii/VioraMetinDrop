package com.vioranetwork.airdropmetintasi.metin;

import com.vioranetwork.airdropmetintasi.AirDropMetinTasi;
import com.vioranetwork.airdropmetintasi.airdrop.GuiUtil;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

/** Yönetim ve silme listeleri (aynı yerleşim, farklı tema). */
public class MetinListGUI {

    public static final int SLOT_GERI = 45;
    public static final int SLOT_MENU = 49;
    public static final int SLOT_ILERI = 53;

    public static void openYonetim(Player player, int page) {
        MetinListGUI.open(player, page, false);
    }

    public static void openSil(Player player, int page) {
        MetinListGUI.open(player, page, true);
    }

    private static void open(Player player, int page, boolean sil) {
        MetinManager m = AirDropMetinTasi.getInstance().getMetinManager();
        List<String> metinler = m.getIsimler();
        int toplamSayfa = Math.max(1, (int) Math.ceil((double) metinler.size() / (double) GuiUtil.PER_PAGE));
        page = Math.max(1, Math.min(page, toplamSayfa));

        String title = sil
                ? GuiUtil.c("&4&lMetin Taşı &8» &cSil &8(" + page + "/" + toplamSayfa + ")")
                : GuiUtil.c("&5&lMetin Taşı &8» &fYönetim &8(" + page + "/" + toplamSayfa + ")");
        Inventory inv = MetinGuiHolder.create(sil ? MetinGuiHolder.Type.SIL : MetinGuiHolder.Type.YONETIM, null, page, 54, title);
        MetinGuiHolder holder = (MetinGuiHolder) inv.getHolder();
        GuiUtil.frame(inv);
        if (sil) {
            for (int i = 0; i < 54; ++i) {
                if (inv.getItem(i) == null) continue;
                inv.setItem(i, GuiUtil.pane(i == 0 || i == 8 || i == 45 || i == 53
                        ? Material.RED_STAINED_GLASS_PANE : Material.BLACK_STAINED_GLASS_PANE));
            }
        }

        int start = (page - 1) * GuiUtil.PER_PAGE;
        for (int i = 0; i < GuiUtil.PER_PAGE && start + i < metinler.size(); ++i) {
            String isim = metinler.get(start + i);
            holder.getEntries().add(isim);
            inv.setItem(GuiUtil.LIST_SLOTS[i], sil
                    ? MetinGuiUtil.metinItem(isim, "&c", "&c» Silmek için tıkla")
                    : MetinGuiUtil.metinItem(isim, "&e", "&e» Tıkla ve yönet"));
        }
        if (metinler.isEmpty()) {
            inv.setItem(22, GuiUtil.item(Material.BARRIER, "&cHiç metin taşı yok",
                    "&7Ana menüden yeni bir metin taşı oluştur."));
        }
        if (page > 1) {
            inv.setItem(SLOT_GERI, GuiUtil.item(Material.ARROW, "&c← Önceki Sayfa", "&7Sayfa " + (page - 1)));
        }
        inv.setItem(SLOT_MENU, GuiUtil.item(Material.NETHER_STAR, "&d Ana Menü", "&7Sayfa &f" + page + "&7/&f" + toplamSayfa));
        if (page < toplamSayfa) {
            inv.setItem(SLOT_ILERI, GuiUtil.item(Material.ARROW, "&aSonraki Sayfa →", "&7Sayfa " + (page + 1)));
        }
        player.openInventory(inv);
    }
}
