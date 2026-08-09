package com.kasa.plugin.util;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class ItemBuilder {

    private final ItemStack itemStack;
    private final ItemMeta meta;

    public ItemBuilder(Material material) {
        this.itemStack = new ItemStack(material);
        this.meta = itemStack.getItemMeta();
    }

    public ItemBuilder isim(String isim) {
        meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', isim));
        return this;
    }

    public ItemBuilder lore(String... satirlar) {
        List<String> lore = new ArrayList<>();
        for (String s : satirlar) {
            lore.add(ChatColor.translateAlternateColorCodes('&', s));
        }
        meta.setLore(lore);
        return this;
    }

    public ItemBuilder lore(List<String> satirlar) {
        List<String> lore = new ArrayList<>();
        for (String s : satirlar) {
            lore.add(ChatColor.translateAlternateColorCodes('&', s));
        }
        meta.setLore(lore);
        return this;
    }

    public ItemBuilder miktar(int miktar) {
        itemStack.setAmount(miktar);
        return this;
    }

    public ItemStack yapisi() {
        itemStack.setItemMeta(meta);
        return itemStack;
    }
}
