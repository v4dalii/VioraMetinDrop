package com.vioranetwork.airdropmetintasi.metin;

import com.vioranetwork.airdropmetintasi.AirDropMetinTasi;
import com.vioranetwork.airdropmetintasi.airdrop.GuiUtil;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.inventory.ItemStack;

final class MetinGuiUtil {

    private MetinGuiUtil() {
    }

    /** Bir metin taşını özetleyen eşya (ikon: taşın kendi bloğu). */
    static ItemStack metinItem(String isim, String color, String... footer) {
        MetinManager m = AirDropMetinTasi.getInstance().getMetinManager();
        List<String> lore = new ArrayList<String>();
        lore.add("&8&m                              ");
        lore.add("&7Durum: " + (m.isAktif(isim) ? "&a● Sahada aktif" : "&8● Beklemede"));
        lore.add("&7Can: &f" + MetinManager.formatNumber(m.getCan(isim)));
        lore.add("&7Süre: &f" + MetinManager.formatTime(m.getSure(isim)) + " &8(kırılmazsa)");
        lore.add("&7Menzil: &f" + m.getMenzil(isim) + " blok");
        lore.add("&7Hasar: &f" + MetinManager.formatNumber(m.getHasar(isim)) + " &8/ &6" + MetinManager.formatNumber(m.getKritikHasar(isim)) + " &8(kritik)");
        lore.add("&7Kılıç: &f" + m.kilicOzeti(isim));
        lore.add("&7Konum: " + m.locationText(isim));
        lore.add("&7Ödül: &f" + m.getItemler(isim).size() + " &7eşya, &f" + m.getKomutlar(isim).size() + " &7komut");
        lore.add("&7BossBar: &f" + MetinManager.renkAdi(m.getRenk(isim)) + " &8/ &f" + MetinManager.stilAdi(m.getStil(isim)));
        if (footer.length > 0) {
            lore.add(" ");
            for (String line : footer) {
                lore.add(line);
            }
        }
        return GuiUtil.item(m.getIkon(isim), color + "&l" + MetinManager.capitalize(isim), lore.toArray(new String[0]));
    }
}
