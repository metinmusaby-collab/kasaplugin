package com.kasa.plugin.model;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Bir kasa "türünü" temsil eder (örn: "elmas", "efsanevi").
 * Aynı türden dünyada birden fazla fiziksel kasa bloğu olabilir.
 */
public class Crate {

    private final String isim;
    private List<CrateItem> icerik = new ArrayList<>();
    private ItemStack anahtar;
    private AnimationType animasyon = AnimationType.ALEV;

    public Crate(String isim) {
        this.isim = isim;
        // Varsayılan anahtar: isimlendirilmiş "Tripwire Hook" (klasik crate key görünümü)
        ItemStack varsayilanAnahtar = new ItemStack(Material.TRIPWIRE_HOOK);
        this.anahtar = varsayilanAnahtar;
    }

    public String getIsim() {
        return isim;
    }

    public List<CrateItem> getIcerik() {
        return icerik;
    }

    public void setIcerik(List<CrateItem> icerik) {
        this.icerik = icerik;
    }

    public ItemStack getAnahtar() {
        return anahtar;
    }

    public void setAnahtar(ItemStack anahtar) {
        this.anahtar = anahtar;
    }

    public AnimationType getAnimasyon() {
        return animasyon;
    }

    public void setAnimasyon(AnimationType animasyon) {
        this.animasyon = animasyon;
    }

    public double toplamSans() {
        double toplam = 0;
        for (CrateItem ci : icerik) {
            toplam += ci.getSans();
        }
        return toplam;
    }
}
