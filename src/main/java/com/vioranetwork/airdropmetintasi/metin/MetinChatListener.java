package com.vioranetwork.airdropmetintasi.metin;

import com.vioranetwork.airdropmetintasi.AirDropMetinTasi;
import com.vioranetwork.airdropmetintasi.airdrop.GuiUtil;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

/** Metin GUI'lerinden "sohbete yaz" ile girilen değerleri işler. */
public class MetinChatListener implements Listener {
    private final AirDropMetinTasi plugin;

    public MetinChatListener(AirDropMetinTasi plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        final Player player = event.getPlayer();
        final MetinChatSession.Pending pending = MetinChatSession.pending.get(player.getUniqueId());
        if (pending == null) {
            return;
        }
        event.setCancelled(true);
        final String mesaj = event.getMessage().trim();
        this.plugin.getServer().getScheduler().runTask(this.plugin, () -> this.handle(player, pending, mesaj));
    }

    private void reopen(Player player, MetinChatSession.Pending p) {
        switch (p.type) {
            case YENI:
                MetinGUI.open(player);
                break;
            case TEXT:
                MetinBossBarGUI.open(player, p.isim);
                break;
            case KOMUT:
                MetinKomutGUI.open(player, p.isim);
                break;
            default:
                MetinAyarGUI.open(player, p.isim);
                break;
        }
    }

    private void handle(Player player, MetinChatSession.Pending p, String mesaj) {
        MetinManager m = this.plugin.getMetinManager();
        String isim = p.isim;

        if (mesaj.equalsIgnoreCase("iptal")) {
            MetinChatSession.pending.remove(player.getUniqueId());
            player.sendMessage(GuiUtil.c("&8» &c✖ &cİşlem iptal edildi."));
            this.reopen(player, p);
            return;
        }

        switch (p.type) {
            case YENI: {
                String ad = mesaj.toLowerCase();
                if (!ad.matches("[\\p{L}\\p{N}_-]+")) {
                    GuiUtil.error(player);
                    player.sendMessage(GuiUtil.c("&8» &c✖ &cİsim sadece harf, rakam, _ ve - içerebilir (boşluk ve nokta yok). Tekrar yaz:"));
                    return;
                }
                if (m.exists(ad)) {
                    GuiUtil.error(player);
                    player.sendMessage(GuiUtil.c("&8» &c✖ &cBu isimde metin taşı zaten var. Başka bir isim yaz:"));
                    return;
                }
                MetinChatSession.pending.remove(player.getUniqueId());
                m.create(ad, player.getLocation());
                GuiUtil.success(player);
                player.sendMessage(GuiUtil.c("&8» &a✔ &aMetin taşı oluşturuldu: &e" + MetinManager.capitalize(ad) + " &7(konum: bulunduğun yer)"));
                MetinDetayGUI.open(player, ad);
                return;
            }
            case CAN: {
                Integer sayi = this.parse(mesaj, 1, 100000000);
                if (sayi == null) {
                    this.invalid(player, "1 ile 100.000.000 arasında bir sayı yaz:");
                    return;
                }
                m.set(isim, "can", sayi);
                break;
            }
            case SURE: {
                Integer sayi = this.parse(mesaj, 10, 86400);
                if (sayi == null) {
                    this.invalid(player, "10 ile 86400 arasında saniye yaz:");
                    return;
                }
                m.set(isim, "sure", sayi);
                break;
            }
            case MENZIL: {
                Integer sayi = this.parse(mesaj, 1, 64);
                if (sayi == null) {
                    this.invalid(player, "1 ile 64 arasında bir sayı yaz:");
                    return;
                }
                m.set(isim, "menzil", sayi);
                break;
            }
            case HASAR:
            case KRITIK: {
                Double sayi = this.parseDouble(mesaj, 0.1, 1000000.0);
                if (sayi == null) {
                    this.invalid(player, "0,1 ile 1.000.000 arasında bir sayı yaz (örn: 5 veya 7.5):");
                    return;
                }
                m.set(isim, p.type == MetinChatSession.Type.HASAR ? "hasar" : "kritik-hasar", sayi);
                break;
            }
            case BLOK: {
                Material material = Material.matchMaterial(mesaj.toUpperCase());
                if (material == null || !material.isBlock() || material.isAir()) {
                    this.invalid(player, "Geçerli bir blok adı yaz (örn: EMERALD_BLOCK):");
                    return;
                }
                m.set(isim, "blok", material.name());
                break;
            }
            case TEXT: {
                if (mesaj.length() > 200) {
                    this.invalid(player, "Yazı en fazla 200 karakter olabilir:");
                    return;
                }
                m.set(isim, "bossbar.text", mesaj);
                this.plugin.getMetinListener().reloadBossBars();
                break;
            }
            case KOMUT: {
                String komut = mesaj.startsWith("/") ? mesaj.substring(1) : mesaj;
                if (komut.isEmpty()) {
                    this.invalid(player, "Komut boş olamaz:");
                    return;
                }
                List<String> komutlar = m.getKomutlar(isim);
                if (komutlar.size() >= MetinKomutGUI.MAX_KOMUT) {
                    this.invalid(player, "Komut sınırına ulaşıldı.");
                    return;
                }
                komutlar.add(komut);
                m.setKomutlar(isim, komutlar);
                break;
            }
            default:
                break;
        }
        MetinChatSession.pending.remove(player.getUniqueId());
        GuiUtil.success(player);
        player.sendMessage(GuiUtil.c("&8» &a✔ &aAyar kaydedildi."));
        this.reopen(player, p);
    }

    private Integer parse(String text, int min, int max) {
        try {
            int sayi = Integer.parseInt(text.replace(".", "").replace(",", "").trim());
            if (sayi < min || sayi > max) {
                return null;
            }
            return sayi;
        }
        catch (NumberFormatException e) {
            return null;
        }
    }

    /** Ondalık sayı okur; "7,5" ve "7.5" ikisi de kabul edilir. */
    private Double parseDouble(String text, double min, double max) {
        try {
            double sayi = Double.parseDouble(text.replace(",", ".").trim());
            if (Double.isNaN(sayi) || sayi < min || sayi > max) {
                return null;
            }
            return sayi;
        }
        catch (NumberFormatException e) {
            return null;
        }
    }

    private void invalid(Player player, String mesaj) {
        GuiUtil.error(player);
        player.sendMessage(GuiUtil.c("&8» &c✖ &c" + mesaj + " &7(İptal için: &fiptal&7)"));
    }
}
