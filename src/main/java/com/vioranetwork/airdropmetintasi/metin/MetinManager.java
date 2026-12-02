package com.vioranetwork.airdropmetintasi.metin;

import com.vioranetwork.airdropmetintasi.AirDropMetinTasi;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

public class MetinManager {
    public static final String DEFAULT_TEXT = "&d%metin% Taşı &8| &f%can%&7/&d%maxcan% &8| &fOyuncu: &d%oyuncu% &8| &c%sure%";
    public static final String[] COLORS = new String[]{"PINK", "BLUE", "RED", "GREEN", "YELLOW", "PURPLE", "WHITE"};
    public static final String[] STYLES = new String[]{"SOLID", "SEGMENTED_6", "SEGMENTED_10", "SEGMENTED_12", "SEGMENTED_20"};

    /** GUI'de seçilebilen kılıç türleri (sıra GUI sırasıdır). */
    public static final Material[] KILICLAR = new Material[]{
            Material.WOODEN_SWORD, Material.STONE_SWORD, Material.GOLDEN_SWORD,
            Material.IRON_SWORD, Material.DIAMOND_SWORD, Material.NETHERITE_SWORD};

    private final AirDropMetinTasi plugin;

    public MetinManager(AirDropMetinTasi plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        this.plugin.getConfigManager().reloadMetinler();
    }

    private FileConfiguration cfg() {
        return this.plugin.getConfigManager().getMetinConfig();
    }

    public void save() {
        this.plugin.getConfigManager().saveMetinler();
    }

    private String path(String isim) {
        return "metinler." + isim;
    }

    // ---- genel ----

    public List<String> getIsimler() {
        List<String> list = new ArrayList<String>();
        ConfigurationSection section = this.cfg().getConfigurationSection("metinler");
        if (section != null) {
            list.addAll(section.getKeys(false));
        }
        Collections.sort(list);
        return list;
    }

    public boolean exists(String isim) {
        return this.cfg().contains(this.path(isim));
    }

    public boolean isAktif(String isim) {
        return this.plugin.getMetinListener() != null && this.plugin.getMetinListener().getAktifMetinler().containsKey(isim);
    }

    public void create(String isim, Location loc) {
        String p = this.path(isim);
        FileConfiguration c = this.cfg();
        c.set(p + ".can", (Object) this.plugin.getConfig().getInt("metin.default-health", 10000));
        c.set(p + ".blok", (Object) "EMERALD_BLOCK");
        c.set(p + ".sure", (Object) this.plugin.getConfig().getInt("metin.default-duration-seconds", 600));
        c.set(p + ".menzil", (Object) 4);
        c.set(p + ".hasar", (Object) this.plugin.getConfig().getDouble("metin.default-damage", 5.0));
        c.set(p + ".kritik-hasar", (Object) this.plugin.getConfig().getDouble("metin.default-crit-damage", 10.0));
        c.set(p + ".kiliclar", Arrays.asList("DIAMOND_SWORD", "NETHERITE_SWORD"));
        c.set(p + ".oduller.komutlar", Arrays.asList("eco give %player% 5000"));
        c.set(p + ".oduller.itemler", Arrays.asList("DIAMOND:5"));
        c.set(p + ".bossbar.renk", (Object) "PURPLE");
        c.set(p + ".bossbar.stil", (Object) "SOLID");
        c.set(p + ".bossbar.text", (Object) DEFAULT_TEXT);
        c.set(p + ".konum.world", (Object) loc.getWorld().getName());
        c.set(p + ".konum.x", (Object) loc.getBlockX());
        c.set(p + ".konum.y", (Object) loc.getBlockY());
        c.set(p + ".konum.z", (Object) loc.getBlockZ());
        this.save();
    }

    /** Kaydı siler; sahada aktifse önce kaldırır. */
    public boolean delete(String isim) {
        if (!this.exists(isim)) {
            return false;
        }
        if (this.isAktif(isim)) {
            Block block = this.getBlock(isim);
            if (block != null) {
                block.setType(Material.AIR);
            }
            this.plugin.getMetinListener().removeMetin(isim);
        }
        this.cfg().set(this.path(isim), null);
        this.save();
        return true;
    }

    public void set(String isim, String key, Object value) {
        this.cfg().set(this.path(isim) + "." + key, value);
        this.save();
    }

    // ---- okuma ----

    public double getCan(String isim) {
        return this.cfg().getDouble(this.path(isim) + ".can", (double) this.plugin.getConfig().getInt("metin.default-health", 10000));
    }

    public int getSure(String isim) {
        return this.cfg().getInt(this.path(isim) + ".sure", this.plugin.getConfig().getInt("metin.default-duration-seconds", 600));
    }

    public int getMenzil(String isim) {
        return this.cfg().getInt(this.path(isim) + ".menzil", 4);
    }

    /** Normal vuruş hasarı (kayıt yoksa config.yml varsayılanı). */
    public double getHasar(String isim) {
        return this.cfg().getDouble(this.path(isim) + ".hasar", this.plugin.getConfig().getDouble("metin.default-damage", 5.0));
    }

    /** Kritik vuruş hasarı (kayıt yoksa config.yml varsayılanı). */
    public double getKritikHasar(String isim) {
        return this.cfg().getDouble(this.path(isim) + ".kritik-hasar", this.plugin.getConfig().getDouble("metin.default-crit-damage", 10.0));
    }

    /** Taşa vurmaya izin verilen kılıç türleri. Kayıt yoksa elmas ve netherite. */
    public Set<Material> getKiliclar(String isim) {
        Set<Material> sonuc = new LinkedHashSet<Material>();
        String yol = this.path(isim) + ".kiliclar";
        if (this.cfg().contains(yol)) {
            for (String ad : this.cfg().getStringList(yol)) {
                Material material = Material.matchMaterial(ad);
                if (material != null) {
                    sonuc.add(material);
                }
            }
            return sonuc;
        }
        sonuc.add(Material.DIAMOND_SWORD);
        sonuc.add(Material.NETHERITE_SWORD);
        return sonuc;
    }

    public void setKiliclar(String isim, Set<Material> kiliclar) {
        List<String> adlar = new ArrayList<String>();
        for (Material material : KILICLAR) {
            if (kiliclar.contains(material)) {
                adlar.add(material.name());
            }
        }
        this.set(isim, "kiliclar", adlar);
    }

    /** Seçili kılıçların okunur listesi: "Elmas Kılıç, Netherite Kılıç". */
    public String kilicOzeti(String isim) {
        StringBuilder sb = new StringBuilder();
        for (Material material : this.getKiliclar(isim)) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(kilicAdi(material));
        }
        return sb.length() == 0 ? "Hiçbiri" : sb.toString();
    }

    public String getBlokAdi(String isim) {
        return this.cfg().getString(this.path(isim) + ".blok", "EMERALD_BLOCK");
    }

    /** Taşın bloğu; geçersizse EMERALD_BLOCK. */
    public Material getBlok(String isim) {
        Material material = Material.matchMaterial(this.getBlokAdi(isim));
        if (material == null || !material.isBlock()) {
            return Material.EMERALD_BLOCK;
        }
        return material;
    }

    /** GUI ikonu olarak kullanılabilecek materyal. */
    public Material getIkon(String isim) {
        Material material = this.getBlok(isim);
        return material.isItem() ? material : Material.EMERALD_BLOCK;
    }

    public String getRenk(String isim) {
        return this.cfg().getString(this.path(isim) + ".bossbar.renk", "PURPLE").toUpperCase();
    }

    public String getStil(String isim) {
        return this.cfg().getString(this.path(isim) + ".bossbar.stil", "SOLID").toUpperCase();
    }

    public String getText(String isim) {
        return this.cfg().getString(this.path(isim) + ".bossbar.text", DEFAULT_TEXT);
    }

    public List<String> getKomutlar(String isim) {
        return new ArrayList<String>(this.cfg().getStringList(this.path(isim) + ".oduller.komutlar"));
    }

    public void setKomutlar(String isim, List<String> komutlar) {
        this.set(isim, "oduller.komutlar", komutlar);
    }

    public List<String> getItemler(String isim) {
        return new ArrayList<String>(this.cfg().getStringList(this.path(isim) + ".oduller.itemler"));
    }

    public void setItemler(String isim, List<String> itemler) {
        this.set(isim, "oduller.itemler", itemler);
    }

    public boolean hasKonum(String isim) {
        return this.cfg().getString(this.path(isim) + ".konum.world") != null;
    }

    public String locationText(String isim) {
        String p = this.path(isim) + ".konum";
        String world = this.cfg().getString(p + ".world");
        if (world == null) {
            return "&cAyarlanmamış";
        }
        return "&f" + world + " &7(" + this.cfg().getInt(p + ".x") + ", " + this.cfg().getInt(p + ".y") + ", " + this.cfg().getInt(p + ".z") + ")";
    }

    /** Taşın konumundaki blok; dünya yoksa null. */
    public Block getBlock(String isim) {
        String p = this.path(isim) + ".konum";
        String worldName = this.cfg().getString(p + ".world");
        if (worldName == null) {
            return null;
        }
        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            return null;
        }
        return world.getBlockAt(this.cfg().getInt(p + ".x"), this.cfg().getInt(p + ".y"), this.cfg().getInt(p + ".z"));
    }

    // ---- biçimlendirme ----

    public static String formatTime(int saniye) {
        if (saniye < 0) {
            saniye = 0;
        }
        return String.format("%d:%02d", saniye / 60, saniye % 60);
    }

    public static String formatNumber(double number) {
        if (number == (double) ((long) number)) {
            return String.format("%,d", (long) number);
        }
        return String.format("%.1f", number);
    }

    public static String capitalize(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        return text.substring(0, 1).toUpperCase() + text.substring(1).toLowerCase();
    }

    public static String kilicAdi(Material material) {
        switch (material) {
            case WOODEN_SWORD: return "Tahta Kılıç";
            case STONE_SWORD: return "Taş Kılıç";
            case GOLDEN_SWORD: return "Altın Kılıç";
            case IRON_SWORD: return "Demir Kılıç";
            case DIAMOND_SWORD: return "Elmas Kılıç";
            case NETHERITE_SWORD: return "Netherite Kılıç";
            default: return material.name();
        }
    }

    public static String renkAdi(String renk) {
        switch (renk) {
            case "PINK": return "Pembe";
            case "BLUE": return "Mavi";
            case "RED": return "Kırmızı";
            case "GREEN": return "Yeşil";
            case "YELLOW": return "Sarı";
            case "PURPLE": return "Mor";
            case "WHITE": return "Beyaz";
            default: return renk;
        }
    }

    public static String stilAdi(String stil) {
        switch (stil) {
            case "SOLID": return "Düz";
            case "SEGMENTED_6": return "6 Parçalı";
            case "SEGMENTED_10": return "10 Parçalı";
            case "SEGMENTED_12": return "12 Parçalı";
            case "SEGMENTED_20": return "20 Parçalı";
            default: return stil;
        }
    }
}
