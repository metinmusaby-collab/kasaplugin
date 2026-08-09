package com.kasa.plugin.gui;

import com.kasa.plugin.model.Crate;
import com.kasa.plugin.model.CrateItem;
import com.kasa.plugin.util.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class CrateEditGUI {

    public static Inventory ac(Crate crate) {
        GUIHolder holder = new GUIHolder(crate.getIsim());
        Inventory inv = Bukkit.createInventory(holder, GUIHolder.SATIR_SAYISI * 9,
                ChatColor.DARK_GRAY + "Kasa Düzenle: " + ChatColor.GOLD + crate.getIsim());
        holder.setInventory(inv);

        // Mevcut içerik slotlara yerleştirilir
        int slot = 0;
        for (CrateItem ci : crate.getIcerik()) {
            if (slot >= GUIHolder.ICERIK_SATIRI_SAYISI * 9) break;
            inv.setItem(slot, esyaGorunumu(ci));
            slot++;
        }

        // Kontrol çubuğu (alt satır)
        for (int i = GUIHolder.ICERIK_SATIRI_SAYISI * 9; i < GUIHolder.SATIR_SAYISI * 9; i++) {
            inv.setItem(i, camPaneli());
        }

        inv.setItem(GUIHolder.SLOT_ANAHTAR_AYARLA, new ItemBuilder(Material.TRIPWIRE_HOOK)
                .isim("&6&lAnahtarı Ayarla")
                .lore("&7Elindeki eşyayı bu kasanın", "&7anahtarı olarak ayarlar.",
                        "&8(Elinde eşya yoksa varsayılan", "&8anahtar kullanılır)")
                .yapisi());

        inv.setItem(GUIHolder.SLOT_ANIMASYON, new ItemBuilder(Material.BLAZE_POWDER)
                .isim("&6&lAnimasyon: &e" + crate.getAnimasyon().getGorunenIsim())
                .lore("&7" + crate.getAnimasyon().getAciklama(), "", "&eDeğiştirmek için tıkla")
                .yapisi());

        inv.setItem(GUIHolder.SLOT_BILGI, new ItemBuilder(Material.BOOK)
                .isim("&b&lNasıl Kullanılır?")
                .lore(
                        "&7Kendi envanterindeki eşyaları",
                        "&7üst kısımdaki boş slotlara sürükle,",
                        "&7otomatik olarak kasa ödülü olur.",
                        "",
                        "&eSol tık &7-> şansı %5 artırır",
                        "&eSağ tık &7-> eşyayı kasadan çıkarır",
                        "",
                        "&aToplam şans: &f" + String.format("%.1f", crate.toplamSans()) + "%"
                )
                .yapisi());

        inv.setItem(GUIHolder.SLOT_KAYDET_KAPAT, new ItemBuilder(Material.LIME_DYE)
                .isim("&a&lKaydet ve Kapat")
                .yapisi());

        return inv;
    }

    public static ItemStack esyaGorunumu(CrateItem ci) {
        ItemStack gosterim = ci.getItemStack().clone();
        org.bukkit.inventory.meta.ItemMeta meta = gosterim.getItemMeta();
        List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
        lore.add(ChatColor.GRAY + "---------------");
        lore.add(ChatColor.YELLOW + "Çıkma Şansı: " + ChatColor.GOLD + String.format("%.1f", ci.getSans()) + "%");
        meta.setLore(lore);
        gosterim.setItemMeta(meta);
        return gosterim;
    }

    private static ItemStack camPaneli() {
        return new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).isim(" ").yapisi();
    }

    /** Slottaki eşyanın "Çıkma Şansı" lore'unu okuyup 5 artırır (100'ü geçerse 5'e döner), günceller. */
    public static ItemStack sansArtir(ItemStack item) {
        double sans = sansOku(item);
        sans += 5;
        if (sans > 100) sans = 5;
        return sansUygula(item, sans);
    }

    public static double sansOku(ItemStack item) {
        if (item.hasItemMeta() && item.getItemMeta().hasLore()) {
            for (String satir : item.getItemMeta().getLore()) {
                String temiz = ChatColor.stripColor(satir);
                if (temiz.startsWith("Çıkma Şansı:")) {
                    try {
                        return Double.parseDouble(temiz.replace("Çıkma Şansı:", "").replace("%", "").trim());
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }
        return 50.0;
    }

    public static ItemStack sansUygula(ItemStack item, double sans) {
        ItemStack kopya = temizle(item);
        org.bukkit.inventory.meta.ItemMeta meta = kopya.getItemMeta();
        List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
        lore.add(ChatColor.GRAY + "---------------");
        lore.add(ChatColor.YELLOW + "Çıkma Şansı: " + ChatColor.GOLD + String.format("%.1f", sans) + "%");
        meta.setLore(lore);
        kopya.setItemMeta(meta);
        return kopya;
    }

    /** Menüde gösterilen eşyadan bizim eklediğimiz lore satırlarını temizleyip orijinal haline döndürür. */
    public static ItemStack orijinaleDondur(ItemStack item) {
        return temizle(item);
    }

    /** Menüdeki içerik slotlarını okuyup Crate nesnesine, CrateItem şansları korunarak kaydeder. */
    public static void icerigiKaydet(Inventory inv, Crate crate) {
        List<CrateItem> yeniIcerik = new ArrayList<>();
        for (int i = 0; i < GUIHolder.ICERIK_SATIRI_SAYISI * 9; i++) {
            ItemStack item = inv.getItem(i);
            if (item == null || item.getType() == Material.AIR) continue;

            double mevcutSans = 50.0;
            // Eğer bu slottaki eşya daha önce şans lore'u taşıyorsa oradan oku
            if (item.hasItemMeta() && item.getItemMeta().hasLore()) {
                for (String satir : item.getItemMeta().getLore()) {
                    String temiz = ChatColor.stripColor(satir);
                    if (temiz.startsWith("Çıkma Şansı:")) {
                        try {
                            String sayi = temiz.replace("Çıkma Şansı:", "").replace("%", "").trim();
                            mevcutSans = Double.parseDouble(sayi);
                        } catch (NumberFormatException ignored) {
                        }
                    }
                }
            }

            ItemStack temizEsya = temizle(item);
            yeniIcerik.add(new CrateItem(temizEsya, mevcutSans));
        }
        crate.setIcerik(yeniIcerik);
    }

    /** Eşyadan bizim eklediğimiz "Çıkma Şansı" lore satırını temizler, orijinal eşyayı döndürür. */
    private static ItemStack temizle(ItemStack item) {
        ItemStack kopya = item.clone();
        if (kopya.hasItemMeta() && kopya.getItemMeta().hasLore()) {
            org.bukkit.inventory.meta.ItemMeta meta = kopya.getItemMeta();
            List<String> yeniLore = new ArrayList<>();
            for (String satir : meta.getLore()) {
                String temiz = ChatColor.stripColor(satir);
                if (temiz.startsWith("Çıkma Şansı:") || temiz.equals("---------------")) continue;
                yeniLore.add(satir);
            }
            meta.setLore(yeniLore.isEmpty() ? null : yeniLore);
            kopya.setItemMeta(meta);
        }
        return kopya;
    }
}
