package com.kasa.plugin.command;

import com.kasa.plugin.KasaPlugin;
import com.kasa.plugin.gui.CrateEditGUI;
import com.kasa.plugin.manager.CrateManager;
import com.kasa.plugin.model.Crate;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class KasaCommand implements CommandExecutor, TabCompleter {

    private final KasaPlugin plugin;

    public KasaCommand(KasaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        CrateManager manager = plugin.getCrateManager();

        if (args.length == 0) {
            yardim(sender);
            return true;
        }

        String alt = args[0].toLowerCase();

        switch (alt) {
            case "oluştur", "olustur" -> {
                if (!izinKontrol(sender, "kasa.yonet")) return true;
                if (args.length < 2) {
                    sender.sendMessage(ChatColor.RED + "Kullanım: /kasa oluştur <isim>");
                    return true;
                }
                String isim = args[1];
                if (manager.varMi(isim)) {
                    sender.sendMessage(ChatColor.RED + "Bu isimde bir kasa zaten var: " + isim);
                    return true;
                }
                Crate crate = manager.olustur(isim);
                sender.sendMessage(ChatColor.GREEN + "Kasa oluşturuldu: " + ChatColor.YELLOW + crate.getIsim());
                if (sender instanceof Player player) {
                    player.openInventory(CrateEditGUI.ac(crate));
                    player.sendMessage(ChatColor.GRAY + "Envanterindeki eşyaları üst menüye sürükleyerek kasaya ekleyebilirsin.");
                }
            }

            case "sil" -> {
                if (!izinKontrol(sender, "kasa.yonet")) return true;
                if (args.length < 2) {
                    sender.sendMessage(ChatColor.RED + "Kullanım: /kasa sil <isim>");
                    return true;
                }
                boolean silindi = manager.sil(args[1]);
                sender.sendMessage(silindi
                        ? ChatColor.GREEN + "Kasa silindi: " + args[1]
                        : ChatColor.RED + "Böyle bir kasa bulunamadı: " + args[1]);
            }

            case "listele", "liste" -> {
                if (manager.hepsi().isEmpty()) {
                    sender.sendMessage(ChatColor.YELLOW + "Henüz hiç kasa oluşturulmamış.");
                    return true;
                }
                sender.sendMessage(ChatColor.GOLD + "--- Kasalar ---");
                for (Crate c : manager.hepsi()) {
                    sender.sendMessage(ChatColor.YELLOW + "- " + c.getIsim()
                            + ChatColor.GRAY + " (" + c.getIcerik().size() + " eşya, "
                            + c.getAnimasyon().getGorunenIsim() + ChatColor.GRAY + ")");
                }
            }

            case "ayarla" -> {
                if (!izinKontrol(sender, "kasa.yonet")) return true;
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(ChatColor.RED + "Bu komutu sadece oyuncular kullanabilir.");
                    return true;
                }
                if (args.length < 2) {
                    sender.sendMessage(ChatColor.RED + "Kullanım: /kasa ayarla <isim>");
                    return true;
                }
                Crate crate = manager.getir(args[1]);
                if (crate == null) {
                    sender.sendMessage(ChatColor.RED + "Böyle bir kasa bulunamadı: " + args[1]);
                    return true;
                }
                player.openInventory(CrateEditGUI.ac(crate));
            }

            case "ver" -> {
                if (!izinKontrol(sender, "kasa.yonet")) return true;
                if (args.length < 2) {
                    sender.sendMessage(ChatColor.RED + "Kullanım: /kasa ver <isim> [oyuncu]");
                    return true;
                }
                Crate crate = manager.getir(args[1]);
                if (crate == null) {
                    sender.sendMessage(ChatColor.RED + "Böyle bir kasa bulunamadı: " + args[1]);
                    return true;
                }
                Player hedef;
                if (args.length >= 3) {
                    hedef = Bukkit.getPlayer(args[2]);
                    if (hedef == null) {
                        sender.sendMessage(ChatColor.RED + "Oyuncu bulunamadı: " + args[2]);
                        return true;
                    }
                } else if (sender instanceof Player player) {
                    hedef = player;
                } else {
                    sender.sendMessage(ChatColor.RED + "Konsoldan kullanırken bir oyuncu belirtmelisin.");
                    return true;
                }
                hedef.getInventory().addItem(manager.kasaBlokEsyasi(crate));
                sender.sendMessage(ChatColor.GREEN + "Kasa bloğu verildi: " + ChatColor.YELLOW + hedef.getName());
            }

            case "anahtar" -> anahtarKomutu(sender, manager, args);

            default -> yardim(sender);
        }

        return true;
    }

    private void anahtarKomutu(CommandSender sender, CrateManager manager, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Kullanım: /kasa anahtar <ver|herkeseVer|ayarla> ...");
            return;
        }
        String altAlt = args[1].toLowerCase();

        switch (altAlt) {
            case "ver" -> {
                if (!izinKontrol(sender, "kasa.anahtarver")) return;
                if (args.length < 4) {
                    sender.sendMessage(ChatColor.RED + "Kullanım: /kasa anahtar ver <oyuncu> <kasaİsmi> [miktar]");
                    return;
                }
                Player hedef = Bukkit.getPlayer(args[2]);
                if (hedef == null) {
                    sender.sendMessage(ChatColor.RED + "Oyuncu bulunamadı: " + args[2]);
                    return;
                }
                Crate crate = manager.getir(args[3]);
                if (crate == null) {
                    sender.sendMessage(ChatColor.RED + "Böyle bir kasa bulunamadı: " + args[3]);
                    return;
                }
                int miktar = args.length >= 5 ? sayiOku(args[4], 1) : 1;
                ItemStack anahtar = manager.anahtarEsyasi(crate, miktar);
                hedef.getInventory().addItem(anahtar);
                sender.sendMessage(ChatColor.GREEN + hedef.getName() + " adlı oyuncuya " + miktar + "x "
                        + crate.getIsim() + " anahtarı verildi.");
                hedef.sendMessage(ChatColor.GOLD + miktar + "x " + crate.getIsim() + " kasası anahtarı aldın!");
            }

            case "herkesever" -> {
                if (!izinKontrol(sender, "kasa.anahtarver")) return;
                if (args.length < 3) {
                    sender.sendMessage(ChatColor.RED + "Kullanım: /kasa anahtar herkeseVer <kasaİsmi> [miktar]");
                    return;
                }
                Crate crate = manager.getir(args[2]);
                if (crate == null) {
                    sender.sendMessage(ChatColor.RED + "Böyle bir kasa bulunamadı: " + args[2]);
                    return;
                }
                int miktar = args.length >= 4 ? sayiOku(args[3], 1) : 1;
                int sayac = 0;
                for (Player p : Bukkit.getOnlinePlayers()) {
                    p.getInventory().addItem(manager.anahtarEsyasi(crate, miktar));
                    p.sendMessage(ChatColor.GOLD + miktar + "x " + crate.getIsim() + " kasası anahtarı aldın!");
                    sayac++;
                }
                sender.sendMessage(ChatColor.GREEN + sayac + " oyuncuya " + miktar + "x " + crate.getIsim() + " anahtarı verildi.");
            }

            case "ayarla" -> {
                if (!izinKontrol(sender, "kasa.yonet")) return;
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(ChatColor.RED + "Bu komutu sadece oyuncular kullanabilir.");
                    return;
                }
                if (args.length < 3) {
                    sender.sendMessage(ChatColor.RED + "Kullanım: /kasa anahtar ayarla <kasaİsmi> (elindeki eşya anahtar olur)");
                    return;
                }
                Crate crate = manager.getir(args[2]);
                if (crate == null) {
                    sender.sendMessage(ChatColor.RED + "Böyle bir kasa bulunamadı: " + args[2]);
                    return;
                }
                ItemStack elindeki = player.getInventory().getItemInMainHand();
                if (elindeki.getType().isAir()) {
                    sender.sendMessage(ChatColor.RED + "Elinde anahtar yapılacak bir eşya tutmalısın!");
                    return;
                }
                crate.setAnahtar(elindeki.clone());
                manager.kaydet();
                sender.sendMessage(ChatColor.GREEN + crate.getIsim() + " kasasının anahtarı ayarlandı: "
                        + ChatColor.YELLOW + elindeki.getType());
            }

            default -> sender.sendMessage(ChatColor.RED + "Kullanım: /kasa anahtar <ver|herkeseVer|ayarla> ...");
        }
    }

    private int sayiOku(String s, int varsayilan) {
        try {
            return Math.max(1, Integer.parseInt(s));
        } catch (NumberFormatException e) {
            return varsayilan;
        }
    }

    private boolean izinKontrol(CommandSender sender, String izin) {
        if (!sender.hasPermission(izin)) {
            sender.sendMessage(ChatColor.RED + "Bu işlem için yetkin yok.");
            return false;
        }
        return true;
    }

    private void yardim(CommandSender sender) {
        sender.sendMessage(ChatColor.GOLD + "--- Kasa Komutları ---");
        sender.sendMessage(ChatColor.YELLOW + "/kasa oluştur <isim>" + ChatColor.GRAY + " - yeni kasa oluşturur ve menüsünü açar");
        sender.sendMessage(ChatColor.YELLOW + "/kasa ayarla <isim>" + ChatColor.GRAY + " - kasa menüsünü açar");
        sender.sendMessage(ChatColor.YELLOW + "/kasa ver <isim> [oyuncu]" + ChatColor.GRAY + " - yerleştirilebilir kasa bloğu verir");
        sender.sendMessage(ChatColor.YELLOW + "/kasa sil <isim>" + ChatColor.GRAY + " - kasayı siler");
        sender.sendMessage(ChatColor.YELLOW + "/kasa listele" + ChatColor.GRAY + " - tüm kasaları listeler");
        sender.sendMessage(ChatColor.YELLOW + "/kasa anahtar ver <oyuncu> <isim> [miktar]");
        sender.sendMessage(ChatColor.YELLOW + "/kasa anahtar herkeseVer <isim> [miktar]");
        sender.sendMessage(ChatColor.YELLOW + "/kasa anahtar ayarla <isim>" + ChatColor.GRAY + " - elindeki eşyayı anahtar yapar");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        CrateManager manager = plugin.getCrateManager();
        List<String> secenekler = new ArrayList<>();

        if (args.length == 1) {
            secenekler.addAll(List.of("oluştur", "ayarla", "ver", "sil", "listele", "anahtar"));
        } else if (args.length == 2) {
            switch (args[0].toLowerCase()) {
                case "ayarla", "ver", "sil" -> secenekler.addAll(kasaIsimleri(manager));
                case "anahtar" -> secenekler.addAll(List.of("ver", "herkeseVer", "ayarla"));
            }
        } else if (args.length == 3) {
            if (args[0].equalsIgnoreCase("anahtar")) {
                if (args[1].equalsIgnoreCase("ver")) {
                    secenekler.addAll(Bukkit.getOnlinePlayers().stream().map(Player::getName).collect(Collectors.toList()));
                } else if (args[1].equalsIgnoreCase("herkeseVer") || args[1].equalsIgnoreCase("ayarla")) {
                    secenekler.addAll(kasaIsimleri(manager));
                }
            }
        } else if (args.length == 4 && args[0].equalsIgnoreCase("anahtar") && args[1].equalsIgnoreCase("ver")) {
            secenekler.addAll(kasaIsimleri(manager));
        }

        String son = args[args.length - 1].toLowerCase();
        return secenekler.stream().filter(s -> s.toLowerCase().startsWith(son)).collect(Collectors.toList());
    }

    private List<String> kasaIsimleri(CrateManager manager) {
        return manager.hepsi().stream().map(Crate::getIsim).collect(Collectors.toList());
    }
}
