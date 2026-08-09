package com.kasa.plugin.util;

import com.kasa.plugin.KasaPlugin;
import com.kasa.plugin.model.AnimationType;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.scheduler.BukkitRunnable;

public class AnimationRunner {

    public static void oynat(KasaPlugin plugin, Location loc, AnimationType tip, Runnable bittiginde) {
        int sure = plugin.getConfig().getInt("animasyon-suresi", 30);
        Location merkez = loc.clone().add(0.5, 0.5, 0.5);

        loc.getWorld().playSound(loc, baslangicSesi(tip), 1f, 1f);

        new BukkitRunnable() {
            int gecenTick = 0;

            @Override
            public void run() {
                if (gecenTick >= sure) {
                    // Bitiş efekti
                    bitisEfekti(merkez, tip);
                    bittiginde.run();
                    cancel();
                    return;
                }

                switch (tip) {
                    case ALEV -> {
                        merkez.getWorld().spawnParticle(Particle.FLAME, merkez, 6, 0.35, 0.4, 0.35, 0.01);
                        merkez.getWorld().spawnParticle(Particle.LARGE_SMOKE, merkez, 2, 0.3, 0.2, 0.3, 0.01);
                        if (gecenTick % 5 == 0) {
                            merkez.getWorld().playSound(merkez, Sound.BLOCK_FIRE_AMBIENT, 0.6f, 1f);
                        }
                    }
                    case YILDIZ -> {
                        double aci = (gecenTick % 40) * (Math.PI * 2 / 40.0);
                        double x = Math.cos(aci) * 0.8;
                        double z = Math.sin(aci) * 0.8;
                        merkez.getWorld().spawnParticle(Particle.END_ROD, merkez.clone().add(x, 0.5, z), 2, 0, 0, 0, 0);
                        merkez.getWorld().spawnParticle(Particle.FIREWORK, merkez, 3, 0.4, 0.4, 0.4, 0.02);
                    }
                    case PATLAMA -> {
                        if (gecenTick % 8 == 0) {
                            merkez.getWorld().spawnParticle(Particle.EXPLOSION, merkez, 1, 0.2, 0.2, 0.2, 0);
                        }
                        merkez.getWorld().spawnParticle(Particle.SMOKE, merkez, 4, 0.4, 0.3, 0.4, 0.01);
                    }
                    case NORMAL -> {
                        merkez.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, merkez, 3, 0.4, 0.4, 0.4, 0);
                    }
                }
                gecenTick++;
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private static Sound baslangicSesi(AnimationType tip) {
        return switch (tip) {
            case ALEV -> Sound.ITEM_FIRECHARGE_USE;
            case YILDIZ -> Sound.ENTITY_PLAYER_LEVELUP;
            case PATLAMA -> Sound.ENTITY_GENERIC_EXPLODE;
            case NORMAL -> Sound.BLOCK_CHEST_OPEN;
        };
    }

    private static void bitisEfekti(Location merkez, AnimationType tip) {
        merkez.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, merkez, 40, 0.5, 0.5, 0.5, 0.3);
        merkez.getWorld().playSound(merkez, Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1f);
        if (tip == AnimationType.PATLAMA) {
            merkez.getWorld().spawnParticle(Particle.EXPLOSION_EMITTER, merkez, 1);
        }
    }
}
