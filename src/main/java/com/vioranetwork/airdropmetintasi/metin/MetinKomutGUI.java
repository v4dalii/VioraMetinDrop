package com.vioranetwork.airdropmetintasi.metin;

import com.vioranetwork.airdropmetintasi.AirDropMetinTasi;
import com.vioranetwork.airdropmetintasi.airdrop.GuiUtil;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public class MetinKomutGUI {

    public static final int SLOT_GERI = 45;
    public static final int SLOT_BILGI = 49;
    public static final int SLOT_EKLE = 53;
    public static final int MAX_KOMUT = GuiUtil.PER_PAGE;

    public static void open(Player player, String isim) {
        MetinManager m = AirDropMetinTasi.getInstance().getMetinManager();
        List<String> komutlar = m.getKomutlar(isim);
        Inventory inv = MetinGuiHolder.create(MetinGuiHolder.Type.KOMUT, isim, 1, 54,
                GuiUtil.c("&5&lKomutlar &8» &f" + MetinManager.capitalize(isim)));
        MetinGuiHolder holder = (MetinGuiHolder) inv.getHolder();
        GuiUtil.frame(inv);

        for (int i = 0; i < komutlar.size() && i < MAX_KOMUT; ++i) {
            String komut = komutlar.get(i);
            holder.getEntries().add(komut);
            inv.setItem(GuiUtil.LIST_SLOTS[i], GuiUtil.item(Material.PAPER, "&f" + (i + 1) + ". Komut",
                    "&8&m                              ",
                    "&e/" + GuiUtil.raw(komut),
                    " ",
                    "&c» Silmek için tıkla"));
        }
        if (komutlar.isEmpty()) {
            inv.setItem(22, GuiUtil.item(Material.BARRIER, "&cHiç komut yok", "&7Sağ alttaki butonla komut ekle."));
        }
        inv.setItem(SLOT_GERI, GuiUtil.item(Material.ARROW, "&c← Geri"));
        inv.setItem(SLOT_BILGI, GuiUtil.item(Material.BOOK, "&b&lBilgi",
                "&7Komutlar taşı kıran oyuncu için",
                "&7konsoldan çalıştırılır.",
                " ",
                "&f%player% &7- Taşı kıran oyuncunun adı",
                "&8Başa / koymana gerek yok.",
                "&7Toplam: &f" + komutlar.size() + "&7/&f" + MAX_KOMUT));
        inv.setItem(SLOT_EKLE, GuiUtil.item(Material.LIME_DYE, "&a&l✚ Komut Ekle",
                "&7Örn: &fgive %player% diamond 5",
                " ",
                "&e» Tıkla, sonra komutu yaz"));
        player.openInventory(inv);
    }
}
