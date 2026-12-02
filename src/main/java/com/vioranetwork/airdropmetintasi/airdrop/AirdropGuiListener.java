package com.vioranetwork.airdropmetintasi.airdrop;

import com.vioranetwork.airdropmetintasi.AirDropMetinTasi;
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

/**
 * Tüm airdrop GUI'lerinin tıklama mantığı. Ekranlar başlığa göre değil
 * {@link AirdropGuiHolder} ile tanınır.
 */
public class AirdropGuiListener implements Listener {
    private final AirDropMetinTasi plugin;

    public AirdropGuiListener(AirDropMetinTasi plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof AirdropGuiHolder) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof AirdropGuiHolder)) {
            return;
        }
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        final Player player = (Player) event.getWhoClicked();
        AirdropGuiHolder holder = (AirdropGuiHolder) event.getInventory().getHolder();
        if (!player.isOp()) {
            player.closeInventory();
            return;
        }
        Inventory clicked = event.getClickedInventory();
        if (clicked == null) {
            return;
        }
        boolean ustEnvanter = clicked.equals(event.getInventory());
        int slot = event.getRawSlot();

        switch (holder.getType()) {
            case MENU:
                if (ustEnvanter) this.handleMenu(player, slot);
                break;
            case YONETIM:
                if (ustEnvanter) this.handleList(player, holder, slot, true);
                break;
            case SIL:
                if (ustEnvanter) this.handleList(player, holder, slot, false);
                break;
            case SIL_ONAY:
                if (ustEnvanter) this.handleSilOnay(player, holder, slot);
                break;
            case DETAY:
                if (ustEnvanter) this.handleDetay(player, holder, slot);
                break;
            case ODUL:
                this.handleOdul(player, holder, event, ustEnvanter, slot);
                break;
            default:
                break;
        }
    }

    /** Yeni bir envanter açmayı bir tick sonraya erteler (tıklama olayı içinde açmak sorun çıkarabilir). */
    private void later(Runnable runnable) {
        this.plugin.getServer().getScheduler().runTask(this.plugin, runnable);
    }

    private boolean exists(ItemStack item) {
        return item != null && item.getType() != Material.AIR;
    }

    private void handleMenu(final Player player, int slot) {
        if (slot == AirdropGUI.SLOT_YENI) {
            GuiUtil.click(player);
            player.closeInventory();
            player.sendMessage(GuiUtil.c("&5&lVioraNetwork &8┃ &aYeni airdrop ismini sohbete yaz. &7(İptal için: &fiptal&7)"));
            AirdropCreateSession.waiting.add(player.getUniqueId());
        } else if (slot == AirdropGUI.SLOT_YONET) {
            GuiUtil.click(player);
            this.later(() -> AirdropYonetimGUI.open(player));
        } else if (slot == AirdropGUI.SLOT_SIL) {
            GuiUtil.click(player);
            this.later(() -> AirdropSilGUI.open(player));
        } else if (slot == AirdropGUI.SLOT_KAPAT) {
            GuiUtil.click(player);
            player.closeInventory();
        }
    }

    /** Yönetim ve Sil listeleri aynı yerleşimi kullanır. */
    private void handleList(final Player player, AirdropGuiHolder holder, int slot, final boolean yonetim) {
        final int sayfa = holder.getPage();
        if (slot == 45 && sayfa > 1) {
            GuiUtil.click(player);
            this.later(() -> { if (yonetim) AirdropYonetimGUI.open(player, sayfa - 1); else AirdropSilGUI.open(player, sayfa - 1); });
            return;
        }
        if (slot == 53) {
            GuiUtil.click(player);
            this.later(() -> { if (yonetim) AirdropYonetimGUI.open(player, sayfa + 1); else AirdropSilGUI.open(player, sayfa + 1); });
            return;
        }
        if (slot == 49) {
            GuiUtil.click(player);
            this.later(() -> AirdropGUI.open(player));
            return;
        }
        for (int i = 0; i < GuiUtil.LIST_SLOTS.length; ++i) {
            if (GuiUtil.LIST_SLOTS[i] != slot) continue;
            if (i >= holder.getEntries().size()) return;
            final String isim = holder.getEntries().get(i);
            GuiUtil.click(player);
            this.later(() -> { if (yonetim) AirdropDetayGUI.open(player, isim); else AirdropSilOnayGUI.open(player, isim); });
            return;
        }
    }

    private void handleSilOnay(final Player player, AirdropGuiHolder holder, int slot) {
        final String isim = holder.getIsim();
        if (slot == AirdropSilOnayGUI.SLOT_IPTAL) {
            GuiUtil.click(player);
            this.later(() -> AirdropSilGUI.open(player));
            return;
        }
        if (slot != AirdropSilOnayGUI.SLOT_ONAY) {
            return;
        }
        ActiveAirdrop aktif = this.plugin.getAirdropSpawner().getAktifAirdroplar().get(isim);
        if (aktif != null) {
            if (aktif.getLocation().getBlock().getType() == Material.CHEST) {
                aktif.getLocation().getBlock().setType(Material.AIR);
            }
            if (aktif.getHologram() != null) {
                aktif.getHologram().sil();
            }
            this.plugin.getAirdropSpawner().getAktifAirdroplar().remove(isim);
        }
        if (this.plugin.getAirdropManager().delete(isim)) {
            GuiUtil.success(player);
            player.sendMessage(GuiUtil.c("&8» &c✖ &cAirdrop silindi: &e" + isim));
        } else {
            GuiUtil.error(player);
            player.sendMessage(GuiUtil.c("&8» &c✖ &cAirdrop bulunamadı: &e" + isim));
        }
        this.later(() -> AirdropSilGUI.open(player));
    }

    private void handleDetay(final Player player, AirdropGuiHolder holder, int slot) {
        final String isim = holder.getIsim();
        if (slot == AirdropDetayGUI.SLOT_BASLAT) {
            GuiUtil.click(player);
            player.closeInventory();
            player.performCommand("airdrop başlat " + isim);
        } else if (slot == AirdropDetayGUI.SLOT_KONUM) {
            GuiUtil.click(player);
            player.closeInventory();
            player.performCommand("airdrop belirle " + isim);
        } else if (slot == AirdropDetayGUI.SLOT_ODUL) {
            GuiUtil.click(player);
            this.later(() -> AirdropOdulGUI.open(player, isim));
        } else if (slot == AirdropDetayGUI.SLOT_SURE) {
            GuiUtil.click(player);
            player.closeInventory();
            AirdropSureSession.waiting.put(player.getUniqueId(), isim);
            player.sendMessage(GuiUtil.c("&8» &e➤ &eYeni süreyi saniye olarak yaz:"));
        } else if (slot == AirdropDetayGUI.SLOT_GERI) {
            GuiUtil.click(player);
            this.later(() -> AirdropYonetimGUI.open(player));
        } else if (slot == AirdropDetayGUI.SLOT_KAPAT) {
            GuiUtil.click(player);
            player.closeInventory();
        } else if (slot == AirdropDetayGUI.SLOT_KALDIR) {
            GuiUtil.click(player);
            player.closeInventory();
            player.performCommand("airdrop kaldir " + isim);
        }
    }

    private void handleOdul(final Player player, AirdropGuiHolder holder, InventoryClickEvent event, boolean ustEnvanter, int slot) {
        final String isim = holder.getIsim();
        Inventory inv = event.getInventory();

        // Oyuncunun kendi envanterinden eşya kopyalayıp ödül alanına ekle
        if (!ustEnvanter) {
            ItemStack kaynak = event.getCurrentItem();
            if (!this.exists(kaynak)) {
                return;
            }
            ItemStack kopya = kaynak.clone();
            if (event.getClick() == ClickType.RIGHT || event.getClick() == ClickType.SHIFT_RIGHT) {
                kopya.setAmount(1);
            }
            for (int i = 0; i < AirdropOdulGUI.REWARD_SLOTS; ++i) {
                if (this.exists(inv.getItem(i))) continue;
                inv.setItem(i, kopya);
                GuiUtil.click(player);
                return;
            }
            GuiUtil.error(player);
            player.sendMessage(GuiUtil.c("&8» &c✖ &cÖdül alanı dolu! &7(En fazla " + AirdropOdulGUI.REWARD_SLOTS + " eşya)"));
            return;
        }

        // Ödül alanı
        if (slot >= 0 && slot < AirdropOdulGUI.REWARD_SLOTS) {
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

        if (slot == AirdropOdulGUI.SLOT_TEMIZLE) {
            for (int i = 0; i < AirdropOdulGUI.REWARD_SLOTS; ++i) {
                inv.setItem(i, null);
            }
            GuiUtil.click(player);
            return;
        }
        if (slot == AirdropOdulGUI.SLOT_IPTAL) {
            GuiUtil.click(player);
            this.later(() -> AirdropDetayGUI.open(player, isim));
            return;
        }
        if (slot == AirdropOdulGUI.SLOT_KAYDET) {
            List<String> oduller = new ArrayList<String>();
            for (int i = 0; i < AirdropOdulGUI.REWARD_SLOTS; ++i) {
                ItemStack item = inv.getItem(i);
                if (!this.exists(item)) continue;
                oduller.add(this.plugin.getRewardManager().serializeReward(item));
            }
            this.plugin.getAirdropManager().saveRewards(isim, oduller);
            GuiUtil.success(player);
            player.sendMessage(GuiUtil.c("&8» &a✔ &aAirdrop ödülleri kaydedildi: &e" + isim + " &7(" + oduller.size() + " eşya)"));
            this.later(() -> AirdropDetayGUI.open(player, isim));
        }
    }
}
