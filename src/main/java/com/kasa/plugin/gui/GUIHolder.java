package com.kasa.plugin.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

/**
 * Kasa düzenleme menüsünün hangi kasaya ait olduğunu ve
 * kontrol slotlarının nerede olduğunu tutan işaretleyici.
 */
public class GUIHolder implements InventoryHolder {

    public static final int SATIR_SAYISI = 6; // 54 slot
    public static final int ICERIK_SATIRI_SAYISI = 5; // 0-44 arası içerik, 45-53 kontrol çubuğu

    public static final int SLOT_ANAHTAR_AYARLA = 45;
    public static final int SLOT_ANIMASYON = 47;
    public static final int SLOT_BILGI = 49;
    public static final int SLOT_KAYDET_KAPAT = 53;

    private final String kasaAdi;
    private Inventory inventory;

    public GUIHolder(String kasaAdi) {
        this.kasaAdi = kasaAdi;
    }

    public String getKasaAdi() {
        return kasaAdi;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
