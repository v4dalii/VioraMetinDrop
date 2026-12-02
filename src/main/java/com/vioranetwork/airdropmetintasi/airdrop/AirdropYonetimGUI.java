package com.vioranetwork.airdropmetintasi.airdrop;

import com.vioranetwork.airdropmetintasi.AirDropMetinTasi;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public class AirdropYonetimGUI {

    public static final int SLOT_GERI = 45;
    public static final int SLOT_MENU = 49;
    public static final int SLOT_ILERI = 53;

    public static void open(Player player) {
        AirdropYonetimGUI.open(player, 1);
    }

    public static void open(Player player, int page) {
        AirDropMetinTasi plugin = AirDropMetinTasi.getInstance();
        List<String> airdroplar = new ArrayList<String>(plugin.getAirdropManager().getAirdroplar().keySet());
        Collections.sort(airdroplar);
        int toplamSayfa = Math.max(1, (int) Math.ceil((double) airdroplar.size() / (double) GuiUtil.PER_PAGE));
        page = Math.max(1, Math.min(page, toplamSayfa));

        Inventory inv = AirdropGuiHolder.create(AirdropGuiHolder.Type.YONETIM, null, page, 54,
                GuiUtil.c("&5&lAirdrop &8» &fYönetim &8(" + page + "/" + toplamSayfa + ")"));
        AirdropGuiHolder holder = (AirdropGuiHolder) inv.getHolder();
        GuiUtil.frame(inv);

        int start = (page - 1) * GuiUtil.PER_PAGE;
        for (int i = 0; i < GuiUtil.PER_PAGE && start + i < airdroplar.size(); ++i) {
            String isim = airdroplar.get(start + i);
            holder.getEntries().add(isim);
            inv.setItem(GuiUtil.LIST_SLOTS[i], GuiUtil.airdropItem(isim, "&e", "&e» Tıkla ve yönet"));
        }
        if (airdroplar.isEmpty()) {
            inv.setItem(22, GuiUtil.item(Material.BARRIER, "&cHiç airdrop yok",
                    "&7Ana menüden yeni bir airdrop oluştur."));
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
