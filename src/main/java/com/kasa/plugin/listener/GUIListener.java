package com.kasa.plugin.listener;

import com.kasa.plugin.KasaPlugin;
import com.kasa.plugin.gui.CrateEditGUI;
import com.kasa.plugin.gui.GUIHolder;
import com.kasa.plugin.model.Crate;
import com.kasa.plugin.util.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;

public class GUIListener implements Listener {

    private final KasaPlugin plugin;

    public GUIListener(KasaPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getView().getTopInventory().getHolder() instanceof GUIHolder holder)) return;

        Inventory top = e.getView().getTopInventory();
        int rawSlot = e.getRawSlot();
        boolean topClicked = rawSlot >= 0 && rawSlot < top.getSize();

        if (!topClicked) {
            // Oyuncunun kendi envanteri: normal davranışa izin ver, sadece içeriği tazele
            Bukkit.getScheduler().runTask(plugin, () -> normalizeIcerik(top));
            return;
        }

        Crate crate = plugin.getCrateManager().getir(holder.getKasaAdi());
        Player player = (Player) e.getWhoClicked();

        if (crate == null) {
            e.setCancelled(true);
            player.sendMessage(ChatColor.RED + "Bu kasa artık mevcut değil, menü kapatılıyor.");
            player.closeInventory();
            return;
        }

        // Kontrol çubuğu
        if (rawSlot >= GUIHolder.ICERIK_SATIRI_SAYISI * 9) {
            e.setCancelled(true);
            switch (rawSlot) {
                case GUIHolder.SLOT_ANAHTAR_AYARLA -> {
                    ItemStack elindeki = player.getInventory().getItemInMainHand();
                    if (elindeki == null || elindeki.getType() == Material.AIR) {
                        player.sendMessage(ChatColor.RED + "Elinde anahtar yapılacak bir eşya tutmalısın!");
                    } else {
                        crate.setAnahtar(elindeki.clone());
                        player.sendMessage(ChatColor.GREEN + "Anahtar eşyası ayarlandı: " + ChatColor.YELLOW + elindeki.getType());
                    }
                }
                case GUIHolder.SLOT_ANIMASYON -> {
                    crate.setAnimasyon(crate.getAnimasyon().sonraki());
                    top.setItem(rawSlot, new ItemBuilder(Material.BLAZE_POWDER)
                            .isim("&6&lAnimasyon: &e" + crate.getAnimasyon().getGorunenIsim())
                            .lore("&7" + crate.getAnimasyon().getAciklama(), "", "&eDeğiştirmek için tıkla")
                            .yapisi());
                    player.sendMessage(ChatColor.GREEN + "Animasyon değiştirildi: " + crate.getAnimasyon().getGorunenIsim());
                }
                case GUIHolder.SLOT_KAYDET_KAPAT -> {
                    CrateEditGUI.icerigiKaydet(top, crate);
                    plugin.getCrateManager().kaydet();
                    player.sendMessage(ChatColor.GREEN + "Kasa kaydedildi: " + ChatColor.YELLOW + crate.getIsim());
                    player.closeInventory();
                }
                default -> {
                    // cam panel vs, hiçbir şey yapma
                }
            }
            return;
        }

        // İçerik alanı (0 - 44)
        ItemStack tiklanan = e.getCurrentItem();
        if (tiklanan != null && tiklanan.getType() != Material.AIR) {
            e.setCancelled(true);
            if (e.isRightClick()) {
                top.setItem(rawSlot, null);
                ItemStack orijinal = CrateEditGUI.orijinaleDondur(tiklanan);
                HashMap<Integer, ItemStack> kalan = player.getInventory().addItem(orijinal);
                for (ItemStack k : kalan.values()) {
                    player.getWorld().dropItemNaturally(player.getLocation(), k);
                }
                player.sendMessage(ChatColor.YELLOW + "Eşya kasadan çıkarıldı.");
            } else if (e.isLeftClick()) {
                top.setItem(rawSlot, CrateEditGUI.sansArtir(tiklanan));
            }
            return;
        }

        // Boş içerik slotuna bırakma: varsayılan davranışa izin ver, sonraki tick'te normalize et
        Bukkit.getScheduler().runTask(plugin, () -> normalizeIcerik(top));
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        if (!(e.getView().getTopInventory().getHolder() instanceof GUIHolder)) return;

        int topSize = e.getView().getTopInventory().getSize();
        boolean kontrolCubuguIcindeMi = e.getRawSlots().stream()
                .anyMatch(slot -> slot < topSize && slot >= GUIHolder.ICERIK_SATIRI_SAYISI * 9);

        if (kontrolCubuguIcindeMi) {
            e.setCancelled(true);
            return;
        }

        Bukkit.getScheduler().runTask(plugin, () -> normalizeIcerik(e.getView().getTopInventory()));
    }

    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        if (!(e.getInventory().getHolder() instanceof GUIHolder holder)) return;
        Crate crate = plugin.getCrateManager().getir(holder.getKasaAdi());
        if (crate == null) return;

        CrateEditGUI.icerigiKaydet(e.getInventory(), crate);
        plugin.getCrateManager().kaydet();

        if (e.getPlayer() instanceof Player player) {
            player.sendMessage(ChatColor.GRAY + "Kasa güncellendi: " + ChatColor.GOLD + crate.getIsim()
                    + ChatColor.GRAY + " (Toplam şans: " + String.format("%.1f", crate.toplamSans()) + "%)");
        }
    }

    /** İçerik slotlarındaki, henüz şans etiketi taşımayan eşyalara varsayılan %50 etiketini ekler. */
    private void normalizeIcerik(Inventory top) {
        if (!(top.getHolder() instanceof GUIHolder)) return;
        for (int i = 0; i < GUIHolder.ICERIK_SATIRI_SAYISI * 9; i++) {
            ItemStack item = top.getItem(i);
            if (item == null || item.getType() == Material.AIR) continue;
            boolean etiketliMi = item.hasItemMeta() && item.getItemMeta().hasLore()
                    && item.getItemMeta().getLore().stream()
                        .anyMatch(l -> ChatColor.stripColor(l).startsWith("Çıkma Şansı:"));
            if (!etiketliMi) {
                top.setItem(i, CrateEditGUI.sansUygula(item, 50.0));
            }
        }
    }
}
