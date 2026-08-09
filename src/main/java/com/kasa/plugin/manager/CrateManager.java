package com.kasa.plugin.manager;

import com.kasa.plugin.KasaPlugin;
import com.kasa.plugin.model.AnimationType;
import com.kasa.plugin.model.Crate;
import com.kasa.plugin.model.CrateItem;
import com.kasa.plugin.util.ItemBuilder;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class CrateManager {

    private final KasaPlugin plugin;
    private final Map<String, Crate> kasalar = new HashMap<>();
    // Dünyaya yerleştirilmiş fiziksel kasa blokları: konum -> kasa adı
    private final Map<String, String> dunyaKasalari = new HashMap<>();

    private final NamespacedKey kasaAdiKey;
    private final NamespacedKey kasaBlokKey;
    private final NamespacedKey anahtarKey;

    private File dataFile;
    private YamlConfiguration data;

    public CrateManager(KasaPlugin plugin) {
        this.plugin = plugin;
        this.kasaAdiKey = new NamespacedKey(plugin, "kasa_adi");
        this.kasaBlokKey = new NamespacedKey(plugin, "kasa_blok");
        this.anahtarKey = new NamespacedKey(plugin, "kasa_anahtar");
        yukle();
    }

    // ---------------- Kasa Tanımları ----------------

    public Crate olustur(String isim) {
        Crate crate = new Crate(isim.toLowerCase(Locale.ROOT));
        kasalar.put(crate.getIsim(), crate);
        kaydet();
        return crate;
    }

    public boolean sil(String isim) {
        boolean removed = kasalar.remove(isim.toLowerCase(Locale.ROOT)) != null;
        if (removed) kaydet();
        return removed;
    }

    public Crate getir(String isim) {
        return kasalar.get(isim.toLowerCase(Locale.ROOT));
    }

    public Collection<Crate> hepsi() {
        return kasalar.values();
    }

    public boolean varMi(String isim) {
        return kasalar.containsKey(isim.toLowerCase(Locale.ROOT));
    }

    // ---------------- Anahtar / Blok Eşyaları ----------------

    public NamespacedKey getKasaBlokKey() {
        return kasaBlokKey;
    }

    public NamespacedKey getAnahtarKey() {
        return anahtarKey;
    }

    /** Yerleştirilebilir kasa bloğu eşyası üretir (chest görünümlü, etiketli). */
    public ItemStack kasaBlokEsyasi(Crate crate) {
        ItemStack item = new ItemBuilder(Material.CHEST)
                .isim("§6§lKasa: §e" + crate.getIsim())
                .lore("§7Yere koyarak bir §e" + crate.getIsim() + " §7kasası oluşturur.",
                        "§7Animasyon: " + crate.getAnimasyon().getGorunenIsim())
                .yapisi();
        ItemMeta meta = item.getItemMeta();
        meta.getPersistentDataContainer().set(kasaBlokKey, PersistentDataType.STRING, crate.getIsim());
        item.setItemMeta(meta);
        return item;
    }

    /** Bir kasanın anahtarından, adet belirtilerek oyuncuya verilecek kopyasını üretir. */
    public ItemStack anahtarEsyasi(Crate crate, int miktar) {
        ItemStack anahtar = crate.getAnahtar().clone();
        ItemMeta meta = anahtar.getItemMeta();
        if (meta.getDisplayName() == null || meta.getDisplayName().isEmpty()) {
            meta.setDisplayName(ChatColor.GOLD + "" + ChatColor.BOLD + crate.getIsim() + " Anahtarı");
        }
        List<String> lore = meta.getLore() != null ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
        lore.add(ChatColor.GRAY + "Bu anahtar " + ChatColor.YELLOW + crate.getIsim() + ChatColor.GRAY + " kasasını açar.");
        meta.setLore(lore);
        meta.getPersistentDataContainer().set(anahtarKey, PersistentDataType.STRING, crate.getIsim());
        anahtar.setItemMeta(meta);
        anahtar.setAmount(miktar);
        return anahtar;
    }

    /** Verilen eşyanın hangi kasanın anahtarı olduğunu döndürür (değilse null). */
    public String anahtarHangiKasa(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) return null;
        ItemMeta meta = item.getItemMeta();
        return meta.getPersistentDataContainer().get(anahtarKey, PersistentDataType.STRING);
    }

    /** Kasa bloğu eşyasının hangi kasaya ait olduğunu döndürür (değilse null). */
    public String blokHangiKasa(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) return null;
        ItemMeta meta = item.getItemMeta();
        return meta.getPersistentDataContainer().get(kasaBlokKey, PersistentDataType.STRING);
    }

    // ---------------- Dünyadaki Fiziksel Kasalar ----------------

    public void kasaKaydet(Location loc, String kasaAdi) {
        dunyaKasalari.put(lokasyonAnahtari(loc), kasaAdi.toLowerCase(Locale.ROOT));
        kaydet();
    }

    public void kasaKaldir(Location loc) {
        dunyaKasalari.remove(lokasyonAnahtari(loc));
        kaydet();
    }

    public String kasaAdiniAl(Location loc) {
        return dunyaKasalari.get(lokasyonAnahtari(loc));
    }

    private String lokasyonAnahtari(Location loc) {
        return loc.getWorld().getName() + ";" + loc.getBlockX() + ";" + loc.getBlockY() + ";" + loc.getBlockZ();
    }

    // ---------------- Kayıt / Yükleme ----------------

    public void yukle() {
        dataFile = new File(plugin.getDataFolder(), "crates.yml");
        if (!dataFile.exists()) {
            plugin.getDataFolder().mkdirs();
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().warning("crates.yml oluşturulamadı: " + e.getMessage());
            }
        }
        data = YamlConfiguration.loadConfiguration(dataFile);

        kasalar.clear();
        ConfigurationSection kasalarBolumu = data.getConfigurationSection("kasalar");
        if (kasalarBolumu != null) {
            for (String isim : kasalarBolumu.getKeys(false)) {
                ConfigurationSection sec = kasalarBolumu.getConfigurationSection(isim);
                Crate crate = new Crate(isim);

                if (sec.contains("anahtar")) {
                    crate.setAnahtar(sec.getItemStack("anahtar"));
                }
                if (sec.contains("animasyon")) {
                    try {
                        crate.setAnimasyon(AnimationType.valueOf(sec.getString("animasyon")));
                    } catch (IllegalArgumentException ignored) {
                    }
                }
                List<CrateItem> icerik = new ArrayList<>();
                if (sec.contains("icerik")) {
                    List<?> liste = sec.getList("icerik");
                    if (liste != null) {
                        for (Object o : liste) {
                            if (o instanceof CrateItem) {
                                icerik.add((CrateItem) o);
                            } else if (o instanceof Map) {
                                icerik.add(CrateItem.deserialize((Map<String, Object>) o));
                            }
                        }
                    }
                }
                crate.setIcerik(icerik);
                kasalar.put(isim, crate);
            }
        }

        dunyaKasalari.clear();
        ConfigurationSection dunyaBolumu = data.getConfigurationSection("dunya-kasalari");
        if (dunyaBolumu != null) {
            for (String key : dunyaBolumu.getKeys(false)) {
                dunyaKasalari.put(key, dunyaBolumu.getString(key));
            }
        }
    }

    public void kaydet() {
        if (data == null) data = new YamlConfiguration();

        // Temizle
        data.set("kasalar", null);
        for (Crate crate : kasalar.values()) {
            String yol = "kasalar." + crate.getIsim();
            data.set(yol + ".anahtar", crate.getAnahtar());
            data.set(yol + ".animasyon", crate.getAnimasyon().name());
            data.set(yol + ".icerik", crate.getIcerik());
        }

        data.set("dunya-kasalari", null);
        for (Map.Entry<String, String> entry : dunyaKasalari.entrySet()) {
            data.set("dunya-kasalari." + entry.getKey(), entry.getValue());
        }

        try {
            data.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().warning("crates.yml kaydedilemedi: " + e.getMessage());
        }
    }
}
