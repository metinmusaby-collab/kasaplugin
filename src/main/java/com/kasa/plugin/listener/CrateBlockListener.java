package com.kasa.plugin.listener;

import com.kasa.plugin.KasaPlugin;
import com.kasa.plugin.manager.CrateManager;
import com.kasa.plugin.model.Crate;
import com.kasa.plugin.model.CrateItem;
import com.kasa.plugin.util.AnimationRunner;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Random;

public class CrateBlockListener implements Listener {

    private final KasaPlugin plugin;
    private final Random random = new Random();

    public CrateBlockListener(KasaPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent e) {
        CrateManager manager = plugin.getCrateManager();
        String kasaAdi = manager.blokHangiKasa(e.getItemInHand());
        if (kasaAdi == null) return;

        if (!manager.varMi(kasaAdi)) {
            e.setCancelled(true);
            e.getPlayer().sendMessage(ChatColor.RED + "Bu kasa türü artık mevcut değil: " + kasaAdi);
            return;
        }

        manager.kasaKaydet(e.getBlock().getLocation(), kasaAdi);
        e.getPlayer().sendMessage(ChatColor.GREEN + "Kasa yerleştirildi: " + ChatColor.YELLOW + kasaAdi);
    }

    @EventHandler
    public void onBreak(BlockBreakEvent e) {
        CrateManager manager = plugin.getCrateManager();
        String kasaAdi = manager.kasaAdiniAl(e.getBlock().getLocation());
        if (kasaAdi == null) return;

        if (!e.getPlayer().hasPermission("kasa.yonet")) {
            e.setCancelled(true);
            e.getPlayer().sendMessage(ChatColor.RED + "Bu kasayı kırma yetkin yok.");
            return;
        }

        Crate crate = manager.getir(kasaAdi);
        manager.kasaKaldir(e.getBlock().getLocation());

        e.setDropItems(false);
        if (crate != null) {
            e.getBlock().getWorld().dropItemNaturally(e.getBlock().getLocation(), manager.kasaBlokEsyasi(crate));
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (e.getHand() != EquipmentSlot.HAND) return;
        if (e.getClickedBlock() == null) return;

        CrateManager manager = plugin.getCrateManager();
        Location loc = e.getClickedBlock().getLocation();
        String kasaAdi = manager.kasaAdiniAl(loc);
        if (kasaAdi == null) return;

        e.setCancelled(true); // normal sandık açılışını engelle

        Crate crate = manager.getir(kasaAdi);
        Player player = e.getPlayer();

        if (!player.hasPermission("kasa.ac")) {
            player.sendMessage(ChatColor.RED + "Kasa açma yetkin yok.");
            return;
        }

        if (crate == null) {
            player.sendMessage(ChatColor.RED + "Bu kasa artık tanımlı değil.");
            return;
        }

        if (crate.getIcerik().isEmpty()) {
            player.sendMessage(ChatColor.RED + "Bu kasanın içi henüz boş, bir yetkili /kasa ayarla " + kasaAdi + " ile doldurmalı.");
            return;
        }

        ItemStack elindeki = player.getInventory().getItemInMainHand();
        String anahtarKasasi = manager.anahtarHangiKasa(elindeki);

        boolean dogruAnahtar = kasaAdi.equals(anahtarKasasi);
        if (!dogruAnahtar) {
            player.sendMessage(ChatColor.RED + "Bu kasayı açmak için doğru anahtara ihtiyacın var!");
            player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_VILLAGER_NO, 1f, 1f);
            return;
        }

        // Anahtarı tüket
        elindeki.setAmount(elindeki.getAmount() - 1);
        player.sendMessage(ChatColor.GOLD + "Kasa açılıyor...");

        AnimationRunner.oynat(plugin, loc, crate.getAnimasyon(), () -> odulVer(player, crate));
    }

    private void odulVer(Player player, Crate crate) {
        List<CrateItem> icerik = crate.getIcerik();
        double toplamSans = crate.toplamSans();
        if (toplamSans <= 0) return;

        double secilen = random.nextDouble() * toplamSans;
        double biriken = 0;
        CrateItem kazanilan = icerik.get(icerik.size() - 1);

        for (CrateItem ci : icerik) {
            biriken += ci.getSans();
            if (secilen <= biriken) {
                kazanilan = ci;
                break;
            }
        }

        ItemStack odul = kazanilan.getItemStack().clone();

        boolean envanterEklensin = plugin.getConfig().getBoolean("odul-envantere-eklensin", true);
        if (envanterEklensin) {
            var kalan = player.getInventory().addItem(odul);
            kalan.values().forEach(item -> player.getWorld().dropItemNaturally(player.getLocation(), item));
        } else {
            player.getWorld().dropItemNaturally(player.getLocation(), odul);
        }

        String odulAdi = odul.hasItemMeta() && odul.getItemMeta().hasDisplayName()
                ? odul.getItemMeta().getDisplayName()
                : odul.getType().name();

        player.sendMessage(ChatColor.GREEN + "Tebrikler! Kazandığın ödül: " + ChatColor.GOLD + odulAdi
                + " x" + odul.getAmount());
    }
}
