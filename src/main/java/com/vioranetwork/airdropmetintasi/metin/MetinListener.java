package com.vioranetwork.airdropmetintasi.metin;

import com.vioranetwork.airdropmetintasi.AirDropMetinTasi;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarFlag;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

public class MetinListener
implements Listener {
    private static final String PREFIX = "&5&lVioraNetwork &8┃ ";

    private final AirDropMetinTasi plugin;
    private final Map<String, BossBar> bossBars = new HashMap<String, BossBar>();
    private final Map<String, Double> metinCanlari = new HashMap<String, Double>();
    private final Map<String, String> sonVuran = new HashMap<String, String>();
    /** Taş kırılmazsa kendini kaldırmasına kalan saniye. */
    private final Map<String, Integer> kalanSureler = new HashMap<String, Integer>();

    public MetinListener(AirDropMetinTasi plugin) {
        this.plugin = plugin;
        new BukkitRunnable(){

            public void run() {
                MetinListener.this.tick();
            }
        }.runTaskTimer((Plugin)plugin, 20L, 20L);
    }

    /** Herkese giden, başlıklı ve çerçeveli duyuru. */
    private void duyuru(String baslik, String... satirlar) {
        String cizgi = "&8&m          ";
        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', cizgi + "&r " + baslik + " " + cizgi));
        for (String satir : satirlar) {
            Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', "  " + satir));
        }
        Bukkit.broadcastMessage(" ");
    }

    /** Parlayan oyuncular ve parlamayı bitirecek görevleri. */
    private final Map<UUID, BukkitTask> parlayanlar = new HashMap<UUID, BukkitTask>();

    /**
     * Oyuncuyu 15 saniye parlatır. Efekt değil bayrak olduğu için süt içmekle kalkmaz.
     */
    private void parlat(final Player player) {
        BukkitTask eski = this.parlayanlar.remove(player.getUniqueId());
        if (eski != null) {
            eski.cancel();
        }
        player.setGlowing(true);
        final UUID id = player.getUniqueId();
        BukkitTask gorev = new BukkitRunnable(){

            public void run() {
                MetinListener.this.parlayanlar.remove(id);
                player.setGlowing(false);
            }
        }.runTaskLater((Plugin)this.plugin, 15L * 20L);
        this.parlayanlar.put(id, gorev);
    }

    private void parlamayiKaldir(Player player) {
        BukkitTask gorev = this.parlayanlar.remove(player.getUniqueId());
        if (gorev != null) {
            gorev.cancel();
            player.setGlowing(false);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        this.parlamayiKaldir(event.getPlayer());
    }

    private MetinManager manager() {
        return this.plugin.getMetinManager();
    }

    private void tick() {
        for (String isim : new ArrayList<String>(this.bossBars.keySet())) {
            BossBar bossBar = this.bossBars.get(isim);
            if (bossBar == null) continue;
            if (this.kalanSureler.containsKey(isim)) {
                int kalan = this.kalanSureler.get(isim) - 1;
                if (kalan <= 0) {
                    this.expireMetin(isim);
                    continue;
                }
                this.kalanSureler.put(isim, kalan);
            }
            this.updateBossBar(isim, bossBar);
        }
    }

    /** Süre içinde kimse kırmadıysa taşı kaldırır. */
    private void expireMetin(String isim) {
        Block block = this.manager().getBlock(isim);
        if (block != null) {
            block.setType(Material.AIR);
        }
        this.removeMetin(isim);
        this.duyuru("&c&l✖ TAŞ YOK OLDU",
                "&d&l" + MetinManager.capitalize(isim) + " Taşı &7kimse tarafından kırılamadı ve &cyok oldu&7!");
    }

    @EventHandler
    public void onMetinLocationSelect(PlayerInteractEvent event) {
        if (event.getAction() != Action.LEFT_CLICK_BLOCK) {
            return;
        }
        Player player = event.getPlayer();
        if (!MetinLocationSession.selecting.containsKey(player.getUniqueId())) {
            return;
        }
        Block block = event.getClickedBlock();
        if (block == null) {
            return;
        }
        String isim = MetinLocationSession.selecting.get(player.getUniqueId());
        String path = "metinler." + isim + ".konum";
        this.plugin.getConfigManager().getMetinConfig().set(path + ".world", (Object)block.getWorld().getName());
        this.plugin.getConfigManager().getMetinConfig().set(path + ".x", (Object)block.getX());
        this.plugin.getConfigManager().getMetinConfig().set(path + ".y", (Object)block.getY());
        this.plugin.getConfigManager().getMetinConfig().set(path + ".z", (Object)block.getZ());
        this.plugin.getConfigManager().saveMetinler();
        MetinLocationSession.selecting.remove(player.getUniqueId());
        player.sendMessage("§8» §a✔ §a" + MetinManager.capitalize(isim) + " metin taşının konumu ayarlandı!");
        event.setCancelled(true);
    }

    /** Aktif metin taşının bloğu normal kırma ile bozulamasın. */
    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        String metin = this.getMetinAtBlock(event.getBlock());
        if (metin != null && this.bossBars.containsKey(metin)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onMetinHit(PlayerInteractEvent event) {
        BossBar bossBar;
        boolean kritik;
        if (event.getAction() != Action.LEFT_CLICK_BLOCK) {
            return;
        }
        Block block = event.getClickedBlock();
        if (block == null) {
            return;
        }
        Player player = event.getPlayer();
        Material item = player.getInventory().getItemInMainHand().getType();
        String metin = this.getMetinAtBlock(block);
        if (metin == null) {
            return;
        }
        if (!this.manager().getKiliclar(metin).contains(item)) {
            String prefix = this.plugin.getConfigManager().getMessagesConfig().getString("prefix", "");
            player.sendMessage(ChatColor.translateAlternateColorCodes('&',
                    prefix + "&c✖ &cBu Taşa sadece &e" + this.manager().kilicOzeti(metin) + " &cile vurabilirsin!"));
            return;
        }
        event.setCancelled(true);
        if (!this.bossBars.containsKey(metin)) {
            return;
        }
        double hasar = this.manager().getHasar(metin);
        kritik = !player.isOnGround() && player.getFallDistance() > 0.0f && !player.isSprinting() && !player.isInsideVehicle() && !player.isSwimming() && !player.hasPotionEffect(PotionEffectType.BLINDNESS);
        if (kritik) {
            hasar = this.manager().getKritikHasar(metin);
        }
        double mevcutCan = this.metinCanlari.getOrDefault(metin, 0.0);
        if ((mevcutCan -= hasar) < 0.0) {
            mevcutCan = 0.0;
        }
        this.metinCanlari.put(metin, mevcutCan);
        this.sonVuran.put(metin, player.getName());
        player.playSound(block.getLocation(), "entity.player.attack.strong", 1.0f, kritik ? 1.2f : 1.0f);
        if (kritik) {
            player.spawnParticle(Particle.CRIT, block.getLocation().add(0.5, 0.5, 0.5), 15, 0.3, 0.3, 0.3, 0.1);
        } else {
            player.spawnParticle(Particle.DAMAGE_INDICATOR, block.getLocation().add(0.5, 0.5, 0.5), 8, 0.3, 0.3, 0.3, 0.1);
        }
        if (kritik) {
            player.playSound(block.getLocation(), "entity.player.attack.crit", 1.0f, 1.0f);
        }
        if ((bossBar = this.bossBars.get(metin)) != null) {
            this.updateBossBar(metin, bossBar);
        }
        if (mevcutCan <= 0.0) {
            String kazanan = this.sonVuran.get(metin);
            if (kazanan != null) {
                this.giveReward(kazanan, metin);
                // Taşı kıran oyuncu 15 saniye boyunca (beyaz) parlar.
                this.parlat(player);
                this.duyuru("&a&l✔ TAŞ KIRILDI",
                        "&f&l" + kazanan + " &7isimli oyuncu &d&l" + MetinManager.capitalize(metin) + " Taşı&7'nı kırdı",
                        "&7ve &6&lödülü kazandı&7!");
            }
            for (Player oyuncu : Bukkit.getOnlinePlayers()) {
                oyuncu.playSound(oyuncu.getLocation(), "minecraft:block.note_block.bit", 1.0f, 1.0f);
            }
            this.removeMetin(metin);
            block.setType(Material.AIR);
        }
    }

    public void startMetin(String isim) {
        String path = "metinler." + isim;
        double maxCan = this.manager().getCan(isim);
        this.metinCanlari.put(isim, maxCan);
        this.kalanSureler.put(isim, this.manager().getSure(isim));
        this.sonVuran.remove(isim);
        if (this.bossBars.containsKey(isim)) {
            this.bossBars.get(isim).removeAll();
        }
        BossBar bossBar = this.createBossBar(isim);
        bossBar.setProgress(1.0);
        for (Player player : Bukkit.getOnlinePlayers()) {
            bossBar.addPlayer(player);
        }
        this.bossBars.put(isim, bossBar);
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.playSound(player.getLocation(), "minecraft:entity.lightning_bolt.thunder", 1.0f, 1.0f);
        }
        this.duyuru("&5&l⚔ METİN TAŞI",
                "&d&l" + MetinManager.capitalize(isim) + " Taşı &7ortaya çıktı!",
                "&7Hemen git, kır ve &6ödülü kap&7!");
        this.updateBossBar(isim, bossBar);
    }

    private BossBar createBossBar(String isim) {
        BarColor barColor;
        BarStyle barStyle;
        try {
            barColor = BarColor.valueOf(this.manager().getRenk(isim));
        }
        catch (IllegalArgumentException e) {
            barColor = BarColor.PURPLE;
        }
        try {
            barStyle = BarStyle.valueOf(this.manager().getStil(isim));
        }
        catch (IllegalArgumentException e) {
            barStyle = BarStyle.SOLID;
        }
        return Bukkit.createBossBar("", barColor, barStyle, new BarFlag[0]);
    }

    public void removeMetin(String isim) {
        BossBar bossBar = this.bossBars.remove(isim);
        if (bossBar != null) {
            bossBar.removeAll();
        }
        this.metinCanlari.remove(isim);
        this.sonVuran.remove(isim);
        this.kalanSureler.remove(isim);
    }

    /**
     * Bossbar yazısındaki placeholderları doldurur.
     * %metin% %can% %maxcan% %yuzde% %oyuncu% %sure% %son_vuran%
     */
    public String formatText(String isim, String text, double can, double maxCan, int oyuncu, int sure, String vuran) {
        int yuzde = maxCan <= 0.0 ? 0 : (int) Math.round(can / maxCan * 100.0);
        text = text.replace("%metin%", MetinManager.capitalize(isim))
                .replace("%can%", MetinManager.formatNumber(can))
                .replace("%maxcan%", MetinManager.formatNumber(maxCan))
                .replace("%yuzde%", yuzde + "%")
                .replace("%oyuncu%", String.valueOf(oyuncu))
                .replace("%sure%", MetinManager.formatTime(sure))
                .replace("%son_vuran%", vuran);
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    private void updateBossBar(String isim, BossBar bossBar) {
        double maxCan = this.manager().getCan(isim);
        double mevcutCan = this.metinCanlari.getOrDefault(isim, maxCan);
        int oyuncuSayisi = this.getNearbyPlayers(isim);
        double progress = maxCan <= 0.0 ? 0.0 : mevcutCan / maxCan;
        if (progress < 0.0) {
            progress = 0.0;
        }
        if (progress > 1.0) {
            progress = 1.0;
        }
        bossBar.setProgress(progress);
        int kalanSure = this.kalanSureler.getOrDefault(isim, 0);
        String vuran = this.sonVuran.getOrDefault(isim, "-");
        bossBar.setTitle(this.formatText(isim, this.manager().getText(isim), mevcutCan, maxCan, oyuncuSayisi, kalanSure, vuran));
    }

    /** Taşın X/Z koordinatına göre "menzil" blok içindeki (kare alan, Y önemsiz) oyuncu sayısı. */
    private int getNearbyPlayers(String isim) {
        String path = "metinler." + isim;
        String worldName = this.plugin.getConfigManager().getMetinConfig().getString(path + ".konum.world");
        if (worldName == null) {
            return 0;
        }
        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            return 0;
        }
        int x = this.plugin.getConfigManager().getMetinConfig().getInt(path + ".konum.x");
        int z = this.plugin.getConfigManager().getMetinConfig().getInt(path + ".konum.z");
        int menzil = this.manager().getMenzil(isim);
        int sayi = 0;
        for (Player player : world.getPlayers()) {
            if (Math.abs(player.getLocation().getBlockX() - x) > menzil || Math.abs(player.getLocation().getBlockZ() - z) > menzil) continue;
            ++sayi;
        }
        return sayi;
    }

    private String getMetinAtBlock(Block block) {
        if (this.plugin.getConfigManager().getMetinConfig().getConfigurationSection("metinler") == null) {
            return null;
        }
        for (String isim : this.plugin.getConfigManager().getMetinConfig().getConfigurationSection("metinler").getKeys(false)) {
            String path = "metinler." + isim;
            String world = this.plugin.getConfigManager().getMetinConfig().getString(path + ".konum.world");
            int x = this.plugin.getConfigManager().getMetinConfig().getInt(path + ".konum.x");
            int y = this.plugin.getConfigManager().getMetinConfig().getInt(path + ".konum.y");
            int z = this.plugin.getConfigManager().getMetinConfig().getInt(path + ".konum.z");
            if (world == null || !block.getWorld().getName().equals(world) || block.getX() != x || block.getY() != y || block.getZ() != z) continue;
            return isim;
        }
        return null;
    }

    public void addBossBarsToPlayer(Player player) {
        for (BossBar bossBar : this.bossBars.values()) {
            bossBar.addPlayer(player);
        }
    }

    public Map<String, BossBar> getAktifMetinler() {
        return this.bossBars;
    }

    private void giveReward(String oyuncu, String metin) {
        String path = "metinler." + metin + ".oduller";
        Player player = Bukkit.getPlayer(oyuncu);
        for (String komut : this.plugin.getConfigManager().getMetinConfig().getStringList(path + ".komutlar")) {
            String temiz = komut.startsWith("/") ? komut.substring(1) : komut;
            Bukkit.dispatchCommand((CommandSender)Bukkit.getConsoleSender(), temiz.replace("%player%", oyuncu));
        }
        if (player == null) {
            return;
        }
        for (String item : this.plugin.getConfigManager().getMetinConfig().getStringList(path + ".itemler")) {
            ItemStack stack = this.plugin.getRewardManager().parseReward(item);
            if (stack == null) continue;
            Map<Integer, ItemStack> kalan = player.getInventory().addItem(new ItemStack[]{stack});
            for (ItemStack tasan : kalan.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), tasan);
            }
        }
    }

    /** Ayarlar değişince açık bossbarları yeniden kurar (renk/stil/yazı). */
    public void reloadBossBars() {
        for (String isim : new ArrayList<String>(this.bossBars.keySet())) {
            BossBar eskiBossBar = this.bossBars.get(isim);
            if (eskiBossBar == null) continue;
            ArrayList<Player> oyuncular = new ArrayList<Player>(eskiBossBar.getPlayers());
            eskiBossBar.removeAll();
            BossBar yeniBossBar = this.createBossBar(isim);
            for (Player player : oyuncular) {
                if (!player.isOnline()) continue;
                yeniBossBar.addPlayer(player);
            }
            this.bossBars.put(isim, yeniBossBar);
            this.updateBossBar(isim, yeniBossBar);
        }
    }

    public void removeAllBossBars() {
        for (UUID id : new ArrayList<UUID>(this.parlayanlar.keySet())) {
            Player parlayan = Bukkit.getPlayer(id);
            if (parlayan != null) {
                this.parlamayiKaldir(parlayan);
            }
        }
        for (BossBar bossBar : this.bossBars.values()) {
            if (bossBar == null) continue;
            bossBar.removeAll();
        }
        this.bossBars.clear();
        this.metinCanlari.clear();
        this.kalanSureler.clear();
        this.sonVuran.clear();
    }
}
