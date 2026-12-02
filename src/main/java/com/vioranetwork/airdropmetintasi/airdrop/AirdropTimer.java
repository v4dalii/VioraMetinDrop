package com.vioranetwork.airdropmetintasi.airdrop;

import com.vioranetwork.airdropmetintasi.AirDropMetinTasi;
import java.util.ArrayList;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

public class AirdropTimer {
    /** Sandık açıldıktan sonra kendini imha etme süresi (config'de yoksa 5 dakika). */
    public static final int DEFAULT_IMHA_SANIYE = 300;

    private final AirDropMetinTasi plugin;

    public AirdropTimer(AirDropMetinTasi plugin) {
        this.plugin = plugin;
    }

    public void baslat() {
        new BukkitRunnable(){

            public void run() {
                for (ActiveAirdrop airdrop : new ArrayList<ActiveAirdrop>(AirdropTimer.this.plugin.getAirdropSpawner().getAktifAirdroplar().values())) {
                    if (airdrop.isAcildi()) {
                        AirdropTimer.this.imhaTick(airdrop);
                        continue;
                    }
                    int kalan = airdrop.getKalanSure();
                    if (kalan > 0) {
                        airdrop.setKalanSure(kalan - 1);
                        if (airdrop.getHologram() == null) continue;
                        airdrop.getHologram().guncelleSure(kalan - 1);
                        continue;
                    }
                    int imha = Math.max(1, AirdropTimer.this.plugin.getConfig().getInt("airdrop.imha-suresi-saniye", DEFAULT_IMHA_SANIYE));
                    airdrop.setAcildi(true);
                    airdrop.setImhaKalan(imha);
                    if (airdrop.getHologram() != null) {
                        airdrop.getHologram().acildi(imha);
                    }
                    if (airdrop.getInventory() == null) continue;
                    AirdropTimer.this.plugin.getRewardManager().odulleriYukle(airdrop.getIsim(), airdrop.getInventory());
                }
            }
        }.runTaskTimer((Plugin)this.plugin, 20L, 20L);
    }

    private void imhaTick(ActiveAirdrop airdrop) {
        int kalan = airdrop.getImhaKalan() - 1;
        if (kalan <= 0) {
            this.plugin.getAirdropSpawner().kaldir(airdrop);
            return;
        }
        airdrop.setImhaKalan(kalan);
        if (airdrop.getHologram() != null) {
            airdrop.getHologram().guncelleImha(kalan);
        }
    }
}
