package com.vioranetwork.airdropmetintasi.airdrop;

import com.vioranetwork.airdropmetintasi.AirDropMetinTasi;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

/**
 * Airdrop GUI'leri için ortak yardımcılar.
 */
public final class GuiUtil {

    /** Listeleme ekranlarında (54'lük) eşyaların dizildiği 4x7'lik iç alan. */
    public static final int[] LIST_SLOTS = new int[]{
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
    };
    public static final int PER_PAGE = LIST_SLOTS.length;

    private GuiUtil() {
    }

    public static String c(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    /** Renk kodlarını çevirmeden (& işaretleri görünür kalacak şekilde) göstermek için. */
    public static String raw(String text) {
        return text.replace("&", "&\u200b");
    }

    public static ItemStack item(Material material, String name, String... lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(GuiUtil.c(name));
            if (lore.length > 0) {
                List<String> lines = new ArrayList<String>();
                for (String line : lore) {
                    lines.add(GuiUtil.c(line));
                }
                meta.setLore(lines);
            }
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack pane(Material material) {
        return GuiUtil.item(material, " ");
    }

    /** Boş olan tüm slotları verilen cam ile doldurur. */
    public static void fillEmpty(Inventory inv, Material material) {
        ItemStack pane = GuiUtil.pane(material);
        for (int i = 0; i < inv.getSize(); ++i) {
            if (inv.getItem(i) != null) continue;
            inv.setItem(i, pane);
        }
    }

    /** Dış çerçeveyi siyah, köşeleri mor cam yapar. */
    public static void frame(Inventory inv) {
        int rows = inv.getSize() / 9;
        ItemStack black = GuiUtil.pane(Material.BLACK_STAINED_GLASS_PANE);
        ItemStack purple = GuiUtil.pane(Material.PURPLE_STAINED_GLASS_PANE);
        for (int i = 0; i < inv.getSize(); ++i) {
            int row = i / 9;
            int col = i % 9;
            if (row != 0 && row != rows - 1 && col != 0 && col != 8) continue;
            boolean corner = (row == 0 || row == rows - 1) && (col == 0 || col == 8);
            inv.setItem(i, corner ? purple : black);
        }
    }

    public static void click(Player player) {
        player.playSound(player.getLocation(), "minecraft:ui.button.click", 0.6f, 1.2f);
    }

    public static void success(Player player) {
        player.playSound(player.getLocation(), "minecraft:entity.experience_orb.pickup", 0.8f, 1.2f);
    }

    public static void error(Player player) {
        player.playSound(player.getLocation(), "minecraft:block.note_block.bass", 0.8f, 0.8f);
    }

    public static boolean hasLocation(String isim) {
        FileConfiguration cfg = AirDropMetinTasi.getInstance().getAirdropManager().getAirdropConfig();
        return cfg.getString("airdroplar." + isim + ".konum.world") != null;
    }

    public static String locationText(String isim) {
        FileConfiguration cfg = AirDropMetinTasi.getInstance().getAirdropManager().getAirdropConfig();
        String path = "airdroplar." + isim + ".konum";
        String world = cfg.getString(path + ".world");
        if (world == null) {
            return "&cAyarlanmamış";
        }
        return "&f" + world + " &7(" + cfg.getInt(path + ".x") + ", " + cfg.getInt(path + ".y") + ", " + cfg.getInt(path + ".z") + ")";
    }

    public static String durationText(int saniye) {
        return String.format("%02d:%02d", saniye / 60, saniye % 60) + " &7(" + saniye + " sn)";
    }

    /** Bir airdrop'u özetleyen, listelerde ve detay ekranında kullanılan sandık eşyası. */
    public static ItemStack airdropItem(String isim, String color, String... footer) {
        AirDropMetinTasi plugin = AirDropMetinTasi.getInstance();
        FileConfiguration cfg = plugin.getAirdropManager().getAirdropConfig();
        String base = "airdroplar." + isim;
        boolean aktif = plugin.getAirdropSpawner().getAktifAirdroplar().containsKey(isim);
        int odulSayisi = cfg.getStringList(base + ".oduller").size();
        List<String> lore = new ArrayList<String>();
        lore.add("&8&m                              ");
        lore.add("&7Durum: " + (aktif ? "&a● Sahada aktif" : "&8● Beklemede"));
        lore.add("&7Süre: &f" + GuiUtil.durationText(cfg.getInt(base + ".sure", 300)));
        lore.add("&7Konum: " + GuiUtil.locationText(isim));
        lore.add("&7Ödül: &f" + odulSayisi + " &7eşya");
        if (footer.length > 0) {
            lore.add(" ");
            for (String line : footer) {
                lore.add(line);
            }
        }
        return GuiUtil.item(Material.CHEST, color + "&l" + isim, lore.toArray(new String[0]));
    }
}
