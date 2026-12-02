package com.vioranetwork.airdropmetintasi.airdrop;

import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;

public class AirdropHologram {
    private final ArmorStand baslik;
    private final ArmorStand sure;
    private final ArmorStand imha;

    public AirdropHologram(Location location) {
        Location ust = location.clone().add(0.5, 1.55, 0.5);
        this.baslik = this.olustur(ust);
        this.baslik.setCustomName("§d§lAirDrop Etkinliği");
        this.sure = this.olustur(ust.clone().add(0.0, -0.35, 0.0));
        this.imha = this.olustur(ust.clone().add(0.0, -0.70, 0.0));
        this.imha.setCustomNameVisible(false);
    }

    private ArmorStand olustur(Location konum) {
        ArmorStand stand = (ArmorStand) konum.getWorld().spawn(konum, ArmorStand.class);
        stand.setInvisible(true);
        stand.setCustomNameVisible(true);
        stand.setGravity(false);
        stand.setMarker(true);
        return stand;
    }

    public void guncelleSure(int saniye) {
        this.sure.setCustomName("§fAçılmasına Kalan Süre: §e" + String.format("%02d:%02d", saniye / 60, saniye % 60));
    }

    /** Sandık açıldığında: lootlanabilir yazısı + imha geri sayımı. */
    public void acildi(int imhaSaniye) {
        this.sure.setCustomName("§aSandık Açıldı ve Lootlanabilir");
        this.imha.setCustomNameVisible(true);
        this.guncelleImha(imhaSaniye);
    }

    public void guncelleImha(int saniye) {
        this.imha.setCustomName("§cKendini İmha Etmesine: §e" + String.format("%d:%02d", saniye / 60, saniye % 60));
    }

    public void sil() {
        this.baslik.remove();
        this.sure.remove();
        this.imha.remove();
    }
}
