package org.vahangev.bedwarsms;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Villager;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class WorldRestorer {
    private final BedWarsMS plugin;

    public WorldRestorer(BedWarsMS plugin) {
        this.plugin = plugin;
    }

    public void restoreArenaWorld(String arenaName) {
        try {
            ArenaData arenaData = plugin.getArenaManager().getArenaData(arenaName);
            if (arenaData == null) {
                plugin.getLogger().warning("Cannot restore world: Arena data not found for " + arenaName);
                return;
            }

            String worldName = arenaData.worldName;
            World world = Bukkit.getWorld(worldName);
            
            
            String templateWorldName = worldName + "_template";
            File templateWorldFolder = new File(Bukkit.getWorldContainer(), templateWorldName);
            
            if (!templateWorldFolder.exists()) {
                plugin.getLogger().warning("Template world " + templateWorldName + " does not exist! Cannot restore.");
                plugin.getLogger().warning("Please create a template first with /bwa createtemplate " + arenaName);
                return;
            }

            
            if (world != null) {
                for (org.bukkit.entity.Player player : world.getPlayers()) {
                    player.teleport(Bukkit.getWorlds().get(0).getSpawnLocation());
                }
                
                
                if (!Bukkit.unloadWorld(world, false)) {
                    plugin.getLogger().warning("Failed to unload world " + worldName + "! Trying to continue anyway...");
                }
            }

            
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                try {
                    
                    File worldFolder = new File(Bukkit.getWorldContainer(), worldName);
                    if (worldFolder.exists()) {
                        plugin.getLogger().info("Deleting old world folder: " + worldName);
                        deleteDirectory(worldFolder.toPath());
                    }

                    
                    plugin.getLogger().info("Copying template world " + templateWorldName + " to " + worldName);
                    copyDirectory(templateWorldFolder.toPath(), worldFolder.toPath());

                    
                    plugin.getLogger().info("Loading restored world: " + worldName);
                    WorldCreator creator = new WorldCreator(worldName);
                    World restoredWorld = Bukkit.createWorld(creator);
                    
                    if (restoredWorld != null) {
                        plugin.getLogger().info("World " + worldName + " restored successfully!");
                    } else {
                        plugin.getLogger().severe("Failed to restore world " + worldName);
                    }
                } catch (Exception e) {
                    plugin.getLogger().severe("Error restoring world: " + e.getMessage());
                    e.printStackTrace();
                }
            }, 60L); 

        } catch (Exception e) {
            plugin.getLogger().severe("Error in restoreArenaWorld: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void createTemplateWorld(String arenaName) {
        try {
            ArenaData arenaData = plugin.getArenaManager().getArenaData(arenaName);
            if (arenaData == null) {
                plugin.getLogger().warning("Cannot create template: Arena data not found for " + arenaName);
                return;
            }

            String worldName = arenaData.worldName;
            World world = Bukkit.getWorld(worldName);
            
            if (world == null) {
                plugin.getLogger().warning("World " + worldName + " not loaded!");
                return;
            }

            String templateWorldName = worldName + "_template";
            File templateWorldFolder = new File(Bukkit.getWorldContainer(), templateWorldName);
            File worldFolder = new File(Bukkit.getWorldContainer(), worldName);

            
            if (templateWorldFolder.exists()) {
                deleteDirectory(templateWorldFolder.toPath());
            }

            
            copyDirectory(worldFolder.toPath(), templateWorldFolder.toPath());
            
            plugin.getLogger().info("Template world created: " + templateWorldName);
        } catch (Exception e) {
            plugin.getLogger().severe("Error creating template world: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void deleteDirectory(Path path) throws IOException {
        if (Files.exists(path)) {
            Files.walk(path)
                    .sorted((a, b) -> b.compareTo(a))
                    .forEach(p -> {
                        try {
                            Files.delete(p);
                        } catch (IOException e) {
                            plugin.getLogger().warning("Failed to delete: " + p + " - " + e.getMessage());
                        }
                    });
        }
    }

    private void copyDirectory(Path source, Path target) throws IOException {
        Files.walk(source).forEach(sourcePath -> {
            try {
                Path targetPath = target.resolve(source.relativize(sourcePath));
                if (Files.isDirectory(sourcePath)) {
                    Files.createDirectories(targetPath);
                } else {
                    Files.copy(sourcePath, targetPath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                }
            } catch (IOException e) {
                plugin.getLogger().warning("Failed to copy: " + sourcePath + " - " + e.getMessage());
            }
        });
    }
}
