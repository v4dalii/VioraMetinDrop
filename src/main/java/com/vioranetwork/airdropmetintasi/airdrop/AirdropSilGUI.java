package com.vioranetwork.airdropmetintasi.airdrop;

import com.vioranetwork.airdropmetintasi.AirDropMetinTasi;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public class AirdropSilGUI {

    public static final int SLOT_GERI = 45;
    public static final int SLOT_MENU = 49;
    public static final int SLOT_ILERI = 53;

    public static void open(Player player) {
        AirdropSilGUI.open(player, 1);
    }

    public static void open(Player player, int sayfa) {
        AirDropMetinTasi plugin = AirDropMetinTasi.getInstance();
        List<String> airdroplar = new ArrayList<String>(plugin.getAirdropManager().getAirdroplar().keySet());
        Collections.sort(airdroplar);
        int toplamSayfa = Math.max(1, (int) Math.ceil((double) airdroplar.size() / (double) GuiUtil.PER_PAGE));
        sayfa = Math.max(1, Math.min(sayfa, toplamSayfa));

        Inventory inv = AirdropGuiHolder.create(AirdropGuiHolder.Type.SIL, null, sayfa, 54,
                GuiUtil.c("&4&lAirdrop &8» &cSil &8(" + sayfa + "/" + toplamSayfa + ")"));
        AirdropGuiHolder holder = (AirdropGuiHolder) inv.getHolder();
        GuiUtil.frame(inv);
        // Silme ekranı kırmızı çerçeve
        for (int i = 0; i < 54; ++i) {
            if (inv.getItem(i) == null) continue;
            inv.setItem(i, GuiUtil.pane(i == 0 || i == 8 || i == 45 || i == 53
                    ? Material.RED_STAINED_GLASS_PANE : Material.BLACK_STAINED_GLASS_PANE));
        }

        int start = (sayfa - 1) * GuiUtil.PER_PAGE;
        for (int i = 0; i < GuiUtil.PER_PAGE && start + i < airdroplar.size(); ++i) {
            String isim = airdroplar.get(start + i);
            holder.getEntries().add(isim);
            inv.setItem(GuiUtil.LIST_SLOTS[i], GuiUtil.airdropItem(isim, "&c", "&c» Silmek için tıkla"));
        }
        if (airdroplar.isEmpty()) {
            inv.setItem(22, GuiUtil.item(Material.BARRIER, "&cSilinecek airdrop yok"));
        }
        if (sayfa > 1) {
            inv.setItem(SLOT_GERI, GuiUtil.item(Material.ARROW, "&c← Önceki Sayfa", "&7Sayfa " + (sayfa - 1)));
        }
        inv.setItem(SLOT_MENU, GuiUtil.item(Material.NETHER_STAR, "&d Ana Menü", "&7Sayfa &f" + sayfa + "&7/&f" + toplamSayfa));
        if (sayfa < toplamSayfa) {
            inv.setItem(SLOT_ILERI, GuiUtil.item(Material.ARROW, "&aSonraki Sayfa →", "&7Sayfa " + (sayfa + 1)));
        }
        player.openInventory(inv);
    }
}
