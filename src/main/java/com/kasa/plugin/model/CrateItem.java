package com.kasa.plugin.model;

import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

/**
 * Kasa içinde çıkabilecek bir eşya ve çıkma yüzdesi (şansı).
 */
public class CrateItem implements ConfigurationSerializable {

    private ItemStack itemStack;
    private double sans; // 0.1 - 100 arası yüzde

    public CrateItem(ItemStack itemStack, double sans) {
        this.itemStack = itemStack;
        this.sans = sans;
    }

    public ItemStack getItemStack() {
        return itemStack;
    }

    public void setItemStack(ItemStack itemStack) {
        this.itemStack = itemStack;
    }

    public double getSans() {
        return sans;
    }

    public void setSans(double sans) {
        this.sans = sans;
    }

    /** Şansı 5 birim artırır, 100'ü geçerse 5'e döner. */
    public void sansArtir() {
        sans += 5;
        if (sans > 100) {
            sans = 5;
        }
    }

    @Override
    public Map<String, Object> serialize() {
        Map<String, Object> map = new HashMap<>();
        map.put("item", itemStack);
        map.put("sans", sans);
        return map;
    }

    public static CrateItem deserialize(Map<String, Object> map) {
        ItemStack item = (ItemStack) map.get("item");
        double sans = map.get("sans") instanceof Number ? ((Number) map.get("sans")).doubleValue() : 50.0;
        return new CrateItem(item, sans);
    }
}
