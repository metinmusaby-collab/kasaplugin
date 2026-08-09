package com.kasa.plugin;

import com.kasa.plugin.command.KasaCommand;
import com.kasa.plugin.listener.CrateBlockListener;
import com.kasa.plugin.listener.GUIListener;
import com.kasa.plugin.manager.CrateManager;
import com.kasa.plugin.model.CrateItem;
import org.bukkit.configuration.serialization.ConfigurationSerialization;
import org.bukkit.plugin.java.JavaPlugin;

public final class KasaPlugin extends JavaPlugin {

    private CrateManager crateManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        ConfigurationSerialization.registerClass(CrateItem.class, "CrateItem");

        this.crateManager = new CrateManager(this);

        getServer().getPluginManager().registerEvents(new GUIListener(this), this);
        getServer().getPluginManager().registerEvents(new CrateBlockListener(this), this);

        KasaCommand kasaCommand = new KasaCommand(this);
        getCommand("kasa").setExecutor(kasaCommand);
        getCommand("kasa").setTabCompleter(kasaCommand);

        getLogger().info("KasaPlugin aktif edildi! " + crateManager.hepsi().size() + " kasa yüklendi.");
    }

    @Override
    public void onDisable() {
        if (crateManager != null) {
            crateManager.kaydet();
        }
        getLogger().info("KasaPlugin devre dışı bırakıldı.");
    }

    public CrateManager getCrateManager() {
        return crateManager;
    }
}
