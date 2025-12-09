package org.vahangev.bedwarsms;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;

public class Generator {
    private final Location location;
    private final GeneratorType type;
    private int level;
    private BukkitTask task;
    private final BedWarsMS plugin;
    
    
    private boolean spawnsGold = false;
    private boolean spawnsDiamond = false;
    private boolean spawnsEmerald = false;
    
    
    private BukkitTask ironTask;
    private BukkitTask goldTask;
    private BukkitTask diamondTask;
    private BukkitTask emeraldTask;

    public Generator(Location location, GeneratorType type, int level, BedWarsMS plugin) {
        this.location = location;
        this.type = type;
        this.level = level;
        this.plugin = plugin;
        
        
        if (type == GeneratorType.IRON) {
            this.spawnsGold = true;
        }
    }

    public void start() {
        stop(); 
        
        if (type == GeneratorType.IRON) {
            
            ironTask = new BukkitRunnable() {
                @Override
                public void run() {
                    spawnItem(Material.IRON_INGOT, 1);
                }
            }.runTaskTimer(plugin, 20L, 20L); 
            
            
            if (spawnsGold) {
                goldTask = new BukkitRunnable() {
                    @Override
                    public void run() {
                        spawnItem(Material.GOLD_INGOT, 1);
                    }
                }.runTaskTimer(plugin, 20L, 80L); 
            }
            
            
            if (spawnsDiamond) {
                diamondTask = new BukkitRunnable() {
                    @Override
                    public void run() {
                        spawnItem(Material.DIAMOND, 1);
                    }
                }.runTaskTimer(plugin, 20L, 160L); 
            }
            
            
            if (spawnsEmerald) {
                emeraldTask = new BukkitRunnable() {
                    @Override
                    public void run() {
                        spawnItem(Material.EMERALD, 1);
                    }
                }.runTaskTimer(plugin, 20L, 240L); 
            }
        } else {
            
            long delay = getDelay();
            long period = getPeriod();

            task = new BukkitRunnable() {
                @Override
                public void run() {
                    spawnItem();
                }
            }.runTaskTimer(plugin, delay, period);
        }
    }

    public void stop() {
        if (task != null && !task.isCancelled()) {
            task.cancel();
            task = null;
        }
        if (ironTask != null && !ironTask.isCancelled()) {
            ironTask.cancel();
            ironTask = null;
        }
        if (goldTask != null && !goldTask.isCancelled()) {
            goldTask.cancel();
            goldTask = null;
        }
        if (diamondTask != null && !diamondTask.isCancelled()) {
            diamondTask.cancel();
            diamondTask = null;
        }
        if (emeraldTask != null && !emeraldTask.isCancelled()) {
            emeraldTask.cancel();
            emeraldTask = null;
        }
    }

    private void spawnItem() {
        Material material = getMaterial();
        ItemStack itemStack = new ItemStack(material, getAmount());
        Item item = location.getWorld().dropItem(location.clone().add(0.5, 0.5, 0.5), itemStack);
        item.setVelocity(item.getVelocity().multiply(0));
    }
    
    private void spawnItem(Material material, int amount) {
        ItemStack itemStack = new ItemStack(material, amount);
        Item item = location.getWorld().dropItem(location.clone().add(0.5, 0.5, 0.5), itemStack);
        item.setVelocity(item.getVelocity().multiply(0));
    }

    private Material getMaterial() {
        switch (type) {
            case IRON:
                return Material.IRON_INGOT;
            case DIAMOND:
                return Material.DIAMOND;
            case EMERALD:
                return Material.EMERALD;
            default:
                return Material.IRON_INGOT;
        }
    }

    private int getAmount() {
        switch (type) {
            case IRON:
                return 1;
            case DIAMOND:
                return level;
            case EMERALD:
                return level;
            default:
                return 1;
        }
    }

    private long getDelay() {
        
        return 20L; 
    }

    private long getPeriod() {
        
        switch (type) {
            case IRON:
                
                return 20L;
            case DIAMOND:
                
                return level == 1 ? 600L : level == 2 ? 400L : 200L;
            case EMERALD:
                
                return level == 1 ? 1200L : level == 2 ? 800L : 400L;
            default:
                return 20L;
        }
    }

    public void upgrade() {
        if (level < 3) {
            level++;
            stop();
            start();
        }
    }
    
    
    public void enableGold() {
        if (type == GeneratorType.IRON && !spawnsGold) {
            spawnsGold = true;
            stop();
            start();
        }
    }
    
    
    public void enableDiamond() {
        if (type == GeneratorType.IRON && !spawnsDiamond) {
            spawnsDiamond = true;
            stop();
            start();
        }
    }
    
    
    public void enableEmerald() {
        if (type == GeneratorType.IRON && !spawnsEmerald) {
            spawnsEmerald = true;
            stop();
            start();
        }
    }
    
    public boolean spawnsGold() {
        return spawnsGold;
    }
    
    public boolean spawnsDiamond() {
        return spawnsDiamond;
    }
    
    public boolean spawnsEmerald() {
        return spawnsEmerald;
    }

    public int getLevel() {
        return level;
    }

    public GeneratorType getType() {
        return type;
    }

    public Location getLocation() {
        return location;
    }
}
