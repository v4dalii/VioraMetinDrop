package com.vioranetwork.airdropmetintasi.metin;

import com.vioranetwork.airdropmetintasi.AirDropMetinTasi;
import com.vioranetwork.airdropmetintasi.airdrop.GuiUtil;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

/** Tüm metin taşı GUI'lerinin tıklama mantığı. */
public class MetinGuiListener implements Listener {
    private final AirDropMetinTasi plugin;

    public MetinGuiListener(AirDropMetinTasi plugin) {
        this.plugin = plugin;
    }

    private MetinManager manager() {
        return this.plugin.getMetinManager();
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof MetinGuiHolder) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof MetinGuiHolder)) {
            return;
        }
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        Player player = (Player) event.getWhoClicked();
        MetinGuiHolder holder = (MetinGuiHolder) event.getInventory().getHolder();
        if (!player.isOp()) {
            player.closeInventory();
            return;
        }
        Inventory clicked = event.getClickedInventory();
        if (clicked == null) {
            return;
        }
        boolean ust = clicked.equals(event.getInventory());
        int slot = event.getRawSlot();

        switch (holder.getType()) {
            case MENU:
                if (ust) this.handleMenu(player, slot);
                break;
            case YONETIM:
                if (ust) this.handleList(player, holder, slot, true);
                break;
            case SIL:
                if (ust) this.handleList(player, holder, slot, false);
                break;
            case SIL_ONAY:
                if (ust) this.handleSilOnay(player, holder, slot);
                break;
            case DETAY:
                if (ust) this.handleDetay(player, holder, slot);
                break;
            case AYAR:
                if (ust) this.handleAyar(player, holder, slot);
                break;
            case BOSSBAR:
                if (ust) this.handleBossBar(player, holder, slot, event.getClick());
                break;
            case ODUL:
                this.handleOdul(player, holder, event, ust, slot);
                break;
            case KOMUT:
                if (ust) this.handleKomut(player, holder, slot);
                break;
            case KILIC:
                if (ust) this.handleKilic(player, holder, slot);
                break;
            default:
                break;
        }
    }

    private void later(Runnable runnable) {
        this.plugin.getServer().getScheduler().runTask(this.plugin, runnable);
    }

    private boolean exists(ItemStack item) {
        return item != null && item.getType() != Material.AIR;
    }

    private void prompt(Player player, MetinChatSession.Type type, String isim, String mesaj) {
        GuiUtil.click(player);
        player.closeInventory();
        MetinChatSession.pending.put(player.getUniqueId(), new MetinChatSession.Pending(type, isim));
        player.sendMessage(GuiUtil.c((mesaj.startsWith("&5") ? mesaj : "&8» &e➤ " + mesaj) + " &7(İptal için: &fiptal&7)"));
    }

    private void handleMenu(final Player player, int slot) {
        if (slot == MetinGUI.SLOT_YENI) {
            this.prompt(player, MetinChatSession.Type.YENI, null, "&5&lVioraNetwork &8┃ &aYeni metin taşının ismini yaz. &7(Taş bulunduğun konuma kaydedilir)");
        } else if (slot == MetinGUI.SLOT_YONET) {
            GuiUtil.click(player);
            this.later(() -> MetinListGUI.openYonetim(player, 1));
        } else if (slot == MetinGUI.SLOT_SIL) {
            GuiUtil.click(player);
            this.later(() -> MetinListGUI.openSil(player, 1));
        } else if (slot == MetinGUI.SLOT_KAPAT) {
            GuiUtil.click(player);
            player.closeInventory();
        }
    }

    private void handleList(final Player player, MetinGuiHolder holder, int slot, final boolean yonetim) {
        final int sayfa = holder.getPage();
        if (slot == MetinListGUI.SLOT_GERI && sayfa > 1) {
            GuiUtil.click(player);
            this.later(() -> { if (yonetim) MetinListGUI.openYonetim(player, sayfa - 1); else MetinListGUI.openSil(player, sayfa - 1); });
            return;
        }
        if (slot == MetinListGUI.SLOT_ILERI) {
            GuiUtil.click(player);
            this.later(() -> { if (yonetim) MetinListGUI.openYonetim(player, sayfa + 1); else MetinListGUI.openSil(player, sayfa + 1); });
            return;
        }
        if (slot == MetinListGUI.SLOT_MENU) {
            GuiUtil.click(player);
            this.later(() -> MetinGUI.open(player));
            return;
        }
        for (int i = 0; i < GuiUtil.LIST_SLOTS.length; ++i) {
            if (GuiUtil.LIST_SLOTS[i] != slot) continue;
            if (i >= holder.getEntries().size()) return;
            final String isim = holder.getEntries().get(i);
            GuiUtil.click(player);
            this.later(() -> { if (yonetim) MetinDetayGUI.open(player, isim); else MetinSilOnayGUI.open(player, isim); });
            return;
        }
    }

    private void handleSilOnay(final Player player, MetinGuiHolder holder, int slot) {
        String isim = holder.getIsim();
        if (slot == MetinSilOnayGUI.SLOT_IPTAL) {
            GuiUtil.click(player);
            this.later(() -> MetinListGUI.openSil(player, 1));
            return;
        }
        if (slot != MetinSilOnayGUI.SLOT_ONAY) {
            return;
        }
        if (this.manager().delete(isim)) {
            GuiUtil.success(player);
            player.sendMessage(GuiUtil.c("&8» &c✖ &cMetin taşı silindi: &e" + MetinManager.capitalize(isim)));
        } else {
            GuiUtil.error(player);
            player.sendMessage(GuiUtil.c("&8» &c✖ &cMetin taşı bulunamadı: &e" + isim));
        }
        this.later(() -> MetinListGUI.openSil(player, 1));
    }

    private void handleDetay(final Player player, MetinGuiHolder holder, int slot) {
        final String isim = holder.getIsim();
        if (slot == MetinDetayGUI.SLOT_BASLAT) {
            GuiUtil.click(player);
            player.closeInventory();
            player.performCommand("metintasi baslat " + isim);
        } else if (slot == MetinDetayGUI.SLOT_KONUM) {
            GuiUtil.click(player);
            player.closeInventory();
            player.performCommand("metintasi konum " + isim);
        } else if (slot == MetinDetayGUI.SLOT_AYAR) {
            GuiUtil.click(player);
            this.later(() -> MetinAyarGUI.open(player, isim));
        } else if (slot == MetinDetayGUI.SLOT_BOSSBAR) {
            GuiUtil.click(player);
            this.later(() -> MetinBossBarGUI.open(player, isim));
        } else if (slot == MetinDetayGUI.SLOT_ESYA) {
            GuiUtil.click(player);
            this.later(() -> MetinOdulGUI.open(player, isim));
        } else if (slot == MetinDetayGUI.SLOT_KOMUT) {
            GuiUtil.click(player);
            this.later(() -> MetinKomutGUI.open(player, isim));
        } else if (slot == MetinDetayGUI.SLOT_KALDIR) {
            GuiUtil.click(player);
            player.closeInventory();
            player.performCommand("metintasi kaldir " + isim);
        } else if (slot == MetinDetayGUI.SLOT_GERI) {
            GuiUtil.click(player);
            this.later(() -> MetinListGUI.openYonetim(player, 1));
        } else if (slot == MetinDetayGUI.SLOT_KAPAT) {
            GuiUtil.click(player);
            player.closeInventory();
        }
    }

    private void handleAyar(final Player player, MetinGuiHolder holder, int slot) {
        final String isim = holder.getIsim();
        if (slot == MetinAyarGUI.SLOT_CAN) {
            this.prompt(player, MetinChatSession.Type.CAN, isim, "&eYeni can değerini yaz:");
        } else if (slot == MetinAyarGUI.SLOT_BLOK) {
            this.prompt(player, MetinChatSession.Type.BLOK, isim, "&eBlok adını yaz &7(örn: EMERALD_BLOCK):");
        } else if (slot == MetinAyarGUI.SLOT_SURE) {
            this.prompt(player, MetinChatSession.Type.SURE, isim, "&eKırılmazsa kaldırılma süresini saniye olarak yaz:");
        } else if (slot == MetinAyarGUI.SLOT_MENZIL) {
            this.prompt(player, MetinChatSession.Type.MENZIL, isim, "&eOyuncu sayma menzilini blok olarak yaz:");
        } else if (slot == MetinAyarGUI.SLOT_HASAR) {
            this.prompt(player, MetinChatSession.Type.HASAR, isim, "&eNormal vuruş hasarını yaz &7(örn: 5 veya 7.5):");
        } else if (slot == MetinAyarGUI.SLOT_KRITIK) {
            this.prompt(player, MetinChatSession.Type.KRITIK, isim, "&eKritik vuruş hasarını yaz &7(örn: 10):");
        } else if (slot == MetinAyarGUI.SLOT_KILIC) {
            GuiUtil.click(player);
            this.later(() -> MetinKilicGUI.open(player, isim));
        } else if (slot == MetinAyarGUI.SLOT_GERI) {
            GuiUtil.click(player);
            this.later(() -> MetinDetayGUI.open(player, isim));
        }
    }

    private void handleKilic(final Player player, MetinGuiHolder holder, int slot) {
        final String isim = holder.getIsim();
        if (slot == MetinKilicGUI.SLOT_GERI) {
            GuiUtil.click(player);
            this.later(() -> MetinAyarGUI.open(player, isim));
            return;
        }
        for (int i = 0; i < MetinKilicGUI.SLOTS.length; ++i) {
            if (MetinKilicGUI.SLOTS[i] != slot) continue;
            Material kilic = MetinManager.KILICLAR[i];
            java.util.Set<Material> secili = this.manager().getKiliclar(isim);
            if (secili.contains(kilic)) {
                if (secili.size() <= 1) {
                    GuiUtil.error(player);
                    player.sendMessage(GuiUtil.c("&8» &c✖ &cEn az bir kılıç türü seçili kalmalı."));
                    return;
                }
                secili.remove(kilic);
            } else {
                secili.add(kilic);
            }
            this.manager().setKiliclar(isim, secili);
            GuiUtil.click(player);
            this.later(() -> MetinKilicGUI.open(player, isim));
            return;
        }
    }

    private void handleBossBar(final Player player, MetinGuiHolder holder, int slot, ClickType click) {
        final String isim = holder.getIsim();
        if (slot == MetinBossBarGUI.SLOT_RENK) {
            String yeni = this.cycle(MetinManager.COLORS, this.manager().getRenk(isim), click);
            this.manager().set(isim, "bossbar.renk", yeni);
            this.plugin.getMetinListener().reloadBossBars();
            GuiUtil.click(player);
            this.later(() -> MetinBossBarGUI.open(player, isim));
        } else if (slot == MetinBossBarGUI.SLOT_STIL) {
            String yeni = this.cycle(MetinManager.STYLES, this.manager().getStil(isim), click);
            this.manager().set(isim, "bossbar.stil", yeni);
            this.plugin.getMetinListener().reloadBossBars();
            GuiUtil.click(player);
            this.later(() -> MetinBossBarGUI.open(player, isim));
        } else if (slot == MetinBossBarGUI.SLOT_TEXT) {
            this.prompt(player, MetinChatSession.Type.TEXT, isim, "&eYeni bossbar yazısını yaz &7(renk için &, placeholderlar menüde):");
        } else if (slot == MetinBossBarGUI.SLOT_SIFIRLA) {
            this.manager().set(isim, "bossbar.text", MetinManager.DEFAULT_TEXT);
            this.plugin.getMetinListener().reloadBossBars();
            GuiUtil.success(player);
            this.later(() -> MetinBossBarGUI.open(player, isim));
        } else if (slot == MetinBossBarGUI.SLOT_GERI) {
            GuiUtil.click(player);
            this.later(() -> MetinDetayGUI.open(player, isim));
        }
    }

    /** Sol tık: sonraki, sağ tık: önceki değer. */
    private String cycle(String[] values, String current, ClickType click) {
        int index = 0;
        for (int i = 0; i < values.length; ++i) {
            if (values[i].equals(current)) {
                index = i;
                break;
            }
        }
        boolean geri = click == ClickType.RIGHT || click == ClickType.SHIFT_RIGHT;
        index = (index + (geri ? values.length - 1 : 1)) % values.length;
        return values[index];
    }

    private void handleKomut(final Player player, MetinGuiHolder holder, int slot) {
        final String isim = holder.getIsim();
        if (slot == MetinKomutGUI.SLOT_GERI) {
            GuiUtil.click(player);
            this.later(() -> MetinDetayGUI.open(player, isim));
            return;
        }
        if (slot == MetinKomutGUI.SLOT_EKLE) {
            if (this.manager().getKomutlar(isim).size() >= MetinKomutGUI.MAX_KOMUT) {
                GuiUtil.error(player);
                player.sendMessage(GuiUtil.c("&8» &c✖ &cEn fazla " + MetinKomutGUI.MAX_KOMUT + " komut eklenebilir."));
                return;
            }
            this.prompt(player, MetinChatSession.Type.KOMUT, isim, "&eÇalışacak komutu yaz &7(/ olmadan, oyuncu için %player%):");
            return;
        }
        for (int i = 0; i < GuiUtil.LIST_SLOTS.length; ++i) {
            if (GuiUtil.LIST_SLOTS[i] != slot) continue;
            if (i >= holder.getEntries().size()) return;
            List<String> komutlar = this.manager().getKomutlar(isim);
            if (i < komutlar.size()) {
                komutlar.remove(i);
                this.manager().setKomutlar(isim, komutlar);
                GuiUtil.success(player);
            }
            this.later(() -> MetinKomutGUI.open(player, isim));
            return;
        }
    }

    private void handleOdul(final Player player, MetinGuiHolder holder, InventoryClickEvent event, boolean ust, int slot) {
        final String isim = holder.getIsim();
        Inventory inv = event.getInventory();

        if (!ust) {
            ItemStack kaynak = event.getCurrentItem();
            if (!this.exists(kaynak)) {
                return;
            }
            ItemStack kopya = kaynak.clone();
            if (event.getClick() == ClickType.RIGHT || event.getClick() == ClickType.SHIFT_RIGHT) {
                kopya.setAmount(1);
            }
            for (int i = 0; i < MetinOdulGUI.REWARD_SLOTS; ++i) {
                if (this.exists(inv.getItem(i))) continue;
                inv.setItem(i, kopya);
                GuiUtil.click(player);
                return;
            }
            GuiUtil.error(player);
            player.sendMessage(GuiUtil.c("&8» &c✖ &cÖdül alanı dolu! &7(En fazla " + MetinOdulGUI.REWARD_SLOTS + " eşya)"));
            return;
        }

        if (slot >= 0 && slot < MetinOdulGUI.REWARD_SLOTS) {
            ItemStack item = inv.getItem(slot);
            if (!this.exists(item)) {
                return;
            }
            ClickType click = event.getClick();
            if (click == ClickType.SHIFT_RIGHT) {
                item.setAmount(Math.min(item.getMaxStackSize(), item.getAmount() + 1));
                inv.setItem(slot, item);
            } else if (click == ClickType.RIGHT) {
                if (item.getAmount() <= 1) {
                    inv.setItem(slot, null);
                } else {
                    item.setAmount(item.getAmount() - 1);
                    inv.setItem(slot, item);
                }
            } else {
                inv.setItem(slot, null);
            }
            GuiUtil.click(player);
            return;
        }

        if (slot == MetinOdulGUI.SLOT_TEMIZLE) {
            for (int i = 0; i < MetinOdulGUI.REWARD_SLOTS; ++i) {
                inv.setItem(i, null);
            }
            GuiUtil.click(player);
        } else if (slot == MetinOdulGUI.SLOT_IPTAL) {
            GuiUtil.click(player);
            this.later(() -> MetinDetayGUI.open(player, isim));
        } else if (slot == MetinOdulGUI.SLOT_KAYDET) {
            List<String> oduller = new ArrayList<String>();
            for (int i = 0; i < MetinOdulGUI.REWARD_SLOTS; ++i) {
                ItemStack item = inv.getItem(i);
                if (!this.exists(item)) continue;
                oduller.add(this.plugin.getRewardManager().serializeReward(item));
            }
            this.manager().setItemler(isim, oduller);
            GuiUtil.success(player);
            player.sendMessage(GuiUtil.c("&8» &a✔ &aMetin taşı ödülleri kaydedildi: &e" + MetinManager.capitalize(isim) + " &7(" + oduller.size() + " eşya)"));
            this.later(() -> MetinDetayGUI.open(player, isim));
        }
    }
}
