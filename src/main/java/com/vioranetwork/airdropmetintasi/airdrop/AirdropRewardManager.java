package com.vioranetwork.airdropmetintasi.airdrop;

import com.vioranetwork.airdropmetintasi.AirDropMetinTasi;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class AirdropRewardManager {
    private final AirDropMetinTasi plugin;

    public AirdropRewardManager(AirDropMetinTasi plugin) {
        this.plugin = plugin;
    }

    /** Tam eşya (isim, enchant, lore, NBT, miktar) kaydı için önek. */
    private static final String FULL_PREFIX = "b64:";

    /**
     * Ödül satırını eşyaya çevirir. Desteklenen biçimler:
     * "b64:...": tam eşya (isim/enchant/lore dahil),
     * "MATERIAL:miktar" ve "itemsadder:namespace:id:miktar": eski biçimler.
     * Geçersizse null döner.
     */
    public ItemStack parseReward(String odul) {
        try {
            if (odul.startsWith(FULL_PREFIX)) {
                byte[] data = Base64.getDecoder().decode(odul.substring(FULL_PREFIX.length()).trim());
                return ItemStack.deserializeBytes(data);
            }
            int son = odul.lastIndexOf(':');
            if (son <= 0) {
                return null;
            }
            String itemAdi = odul.substring(0, son);
            int miktar = Integer.parseInt(odul.substring(son + 1).trim());
            if (miktar < 1) {
                return null;
            }
            if (itemAdi.startsWith("itemsadder:")) {
                return ItemsAdderHook.getItem(itemAdi.substring("itemsadder:".length()), miktar);
            }
            Material material = Material.valueOf(itemAdi.trim().toUpperCase());
            return new ItemStack(material, miktar);
        }
        catch (Throwable e) {
            return null;
        }
    }

    /**
     * Eşyayı config'e yazılacak ödül satırına çevirir.
     * Eşyanın ismi, enchantları, lore'u ve diğer özellikleri korunur.
     * Hiç özelliği olmayan düz eşyalar (ve değiştirilmemiş ItemsAdder eşyaları)
     * eski, elle düzenlenebilir biçimde yazılır.
     */
    public String serializeReward(ItemStack item) {
        if (Bukkit.getPluginManager().getPlugin("ItemsAdder") != null) {
            String id = ItemsAdderHook.getNamespacedId(item);
            if (id != null) {
                ItemStack orijinal = ItemsAdderHook.getItem(id, item.getAmount());
                if (orijinal != null && orijinal.isSimilar(item)) {
                    return "itemsadder:" + id + ":" + item.getAmount();
                }
                return this.serializeFull(item);
            }
        }
        if (!item.hasItemMeta()) {
            return item.getType().name() + ":" + item.getAmount();
        }
        return this.serializeFull(item);
    }

    private String serializeFull(ItemStack item) {
        return FULL_PREFIX + Base64.getEncoder().encodeToString(item.serializeAsBytes());
    }

    /** Config'de kayıtlı ödülleri eşya olarak döndürür. */
    public List<ItemStack> getRewards(String isim) {
        List<ItemStack> sonuc = new ArrayList<ItemStack>();
        List<String> oduller = this.plugin.getAirdropManager().getAirdropConfig().getStringList("airdroplar." + isim + ".oduller");
        for (String odul : oduller) {
            ItemStack item = this.parseReward(odul);
            if (item == null) continue;
            sonuc.add(item);
        }
        return sonuc;
    }

    public void odulleriYukle(String isim, Inventory inventory) {
        List<Integer> bosSlotlar = new ArrayList<Integer>();
        for (int i = 0; i < inventory.getSize(); ++i) {
            if (inventory.getItem(i) != null) continue;
            bosSlotlar.add(i);
        }
        Collections.shuffle(bosSlotlar);
        int sira = 0;
        for (ItemStack item : this.getRewards(isim)) {
            if (sira >= bosSlotlar.size()) {
                break;
            }
            inventory.setItem(bosSlotlar.get(sira++), item);
        }
    }
}
