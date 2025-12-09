package org.vahangev.bedwarsms;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ArenaManager {
    private final BedWarsMS plugin;
    private final DatabaseManager databaseManager;
    private final Map<String, ArenaSetup> setupSessions;

    public ArenaManager(BedWarsMS plugin, DatabaseManager databaseManager) {
        this.plugin = plugin;
        this.databaseManager = databaseManager;
        this.setupSessions = new HashMap<>();
    }

    public void startSetup(Player player, String arenaName, int teamsCount, int playersPerTeam) {
        try {
            if (databaseManager.arenaExists(arenaName)) {
                player.sendMessage("Arena " + arenaName + " already exists!");
                return;
            }

            String worldName = player.getWorld().getName();
            databaseManager.createArena(arenaName, worldName, teamsCount, playersPerTeam);

            ArenaSetup setup = new ArenaSetup(arenaName, teamsCount, playersPerTeam);
            setupSessions.put(player.getUniqueId().toString(), setup);

            
            String[] teamColors = {"RED", "BLUE", "GREEN", "YELLOW", "AQUA", "WHITE", "PINK", "GRAY"};
            for (int i = 0; i < teamsCount; i++) {
                String teamName = teamColors[i];
                databaseManager.addTeam(arenaName, teamName, teamName);
            }

            player.sendMessage("Arena setup started! Use:");
            player.sendMessage("/bwa setlobby - Set lobby location");
            player.sendMessage("/bwa setspectator - Set spectator location");
            player.sendMessage("/bwa setbed <team> - Right-click a bed to set it");
            player.sendMessage("/bwa setspawn <team> - Stand where you want spawn and run this");
            player.sendMessage("/bwa setgenerator <type> - Right-click a block to set generator (IRON/DIAMOND/EMERALD)");
            player.sendMessage("/bwa finish - Finish setup");
        } catch (SQLException e) {
            player.sendMessage("Error creating arena: " + e.getMessage());
            plugin.getLogger().severe("Error creating arena: " + e.getMessage());
        }
    }

    public void setLobby(Player player) {
        ArenaSetup setup = setupSessions.get(player.getUniqueId().toString());
        if (setup == null) {
            player.sendMessage("You are not in setup mode!");
            return;
        }

        try {
            Location loc = player.getLocation();
            databaseManager.setLobbyLocation(setup.arenaName, loc);
            player.sendMessage("Lobby location set!");
        } catch (SQLException e) {
            player.sendMessage("Error setting lobby: " + e.getMessage());
        }
    }

    public void setSpectator(Player player) {
        ArenaSetup setup = setupSessions.get(player.getUniqueId().toString());
        if (setup == null) {
            player.sendMessage("You are not in setup mode!");
            return;
        }

        try {
            Location loc = player.getLocation();
            databaseManager.setSpectatorLocation(setup.arenaName, loc);
            player.sendMessage("Spectator location set!");
        } catch (SQLException e) {
            player.sendMessage("Error setting spectator location: " + e.getMessage());
        }
    }

    public void setBed(Player player, Location bedLocation, String teamName) {
        ArenaSetup setup = setupSessions.get(player.getUniqueId().toString());
        if (setup == null) {
            player.sendMessage("You are not in setup mode!");
            return;
        }

        try {
            databaseManager.setTeamBed(setup.arenaName, teamName, bedLocation);
            player.sendMessage("Bed set for team " + teamName + "!");
            setup.bedsSet++;
            
            if (setup.bedsSet >= setup.teamsCount) {
                player.sendMessage("All beds set! Now set spawns.");
            }
        } catch (SQLException e) {
            player.sendMessage("Error setting bed: " + e.getMessage());
        }
    }

    public void setSpawn(Player player, String teamName) {
        ArenaSetup setup = setupSessions.get(player.getUniqueId().toString());
        if (setup == null) {
            player.sendMessage("You are not in setup mode!");
            return;
        }

        try {
            Location loc = player.getLocation();
            databaseManager.setTeamSpawn(setup.arenaName, teamName, loc);
            player.sendMessage("Spawn set for team " + teamName + "!");
            setup.spawnsSet++;
            
            if (setup.spawnsSet >= setup.teamsCount) {
                player.sendMessage("All spawns set!");
            }
        } catch (SQLException e) {
            player.sendMessage("Error setting spawn: " + e.getMessage());
        }
    }

    public void setGenerator(Player player, Location location, GeneratorType type) {
        ArenaSetup setup = setupSessions.get(player.getUniqueId().toString());
        if (setup == null) {
            player.sendMessage("You are not in setup mode!");
            return;
        }

        try {
            databaseManager.addGenerator(setup.arenaName, type.name(), location, 1);
            player.sendMessage("Generator set: " + type.name() + " at " + location.getBlockX() + ", " + 
                             location.getBlockY() + ", " + location.getBlockZ());
        } catch (SQLException e) {
            player.sendMessage("Error setting generator: " + e.getMessage());
        }
    }

    public void setVillager(Player player, Location location, String villagerType) {
        ArenaSetup setup = setupSessions.get(player.getUniqueId().toString());
        if (setup == null) {
            player.sendMessage("You are not in setup mode!");
            return;
        }

        try {
            
            String locKey = location.getBlockX() + "," + location.getBlockY() + "," + location.getBlockZ();
            List<Location> existingVillagers = databaseManager.getVillagers(setup.arenaName);
            for (Location existingLoc : existingVillagers) {
                if (existingLoc != null) {
                    String existingKey = existingLoc.getBlockX() + "," + existingLoc.getBlockY() + "," + existingLoc.getBlockZ();
                    if (existingKey.equals(locKey)) {
                        player.sendMessage(org.bukkit.ChatColor.RED + "A villager already exists at this location!");
                        return;
                    }
                }
            }
            
            
            for (org.bukkit.entity.Entity entity : location.getWorld().getNearbyEntities(location, 2, 2, 2)) {
                if (entity instanceof org.bukkit.entity.Villager) {
                    entity.remove();
                }
            }
            
            
            String dbType = villagerType.equals("GENERATOR") ? "GENERATOR_UPGRADES" : "SHOP";
            databaseManager.addVillager(setup.arenaName, location, dbType);
            
            
            org.bukkit.entity.Villager villager = location.getWorld().spawn(location, org.bukkit.entity.Villager.class);
            villager.setAI(false);
            villager.setInvulnerable(true);
            
            
            if (villagerType.equals("GENERATOR")) {
                villager.setCustomName(org.bukkit.ChatColor.AQUA + "Generator Upgrades");
            } else {
                villager.setCustomName(org.bukkit.ChatColor.GREEN + "Shop");
            }
            
            villager.setCustomNameVisible(true);
            villager.setProfession(org.bukkit.entity.Villager.Profession.ARMORER);
            
            String typeName = villagerType.equals("GENERATOR") ? "Generator Upgrades" : "Shop";
            player.sendMessage(org.bukkit.ChatColor.GREEN + typeName + " villager set at " + location.getBlockX() + ", " + 
                             location.getBlockY() + ", " + location.getBlockZ());
        } catch (SQLException e) {
            player.sendMessage(org.bukkit.ChatColor.RED + "Error setting villager: " + e.getMessage());
        }
    }

    public void finishSetup(Player player) {
        ArenaSetup setup = setupSessions.remove(player.getUniqueId().toString());
        if (setup == null) {
            player.sendMessage("You are not in setup mode!");
            return;
        }

        
        player.sendMessage(org.bukkit.ChatColor.YELLOW + "Creating world template...");
        plugin.getWorldRestorer().createTemplateWorld(setup.arenaName);
        player.sendMessage(org.bukkit.ChatColor.GREEN + "Template world created automatically!");
        
        player.sendMessage(org.bukkit.ChatColor.GREEN + "Arena setup complete! Arena: " + setup.arenaName);
        player.sendMessage(org.bukkit.ChatColor.YELLOW + "Players can now join with /bw join " + setup.arenaName);
    }

    public List<TeamData> getTeamData(String arenaName) {
        try {
            return databaseManager.getTeams(arenaName);
        } catch (SQLException e) {
            plugin.getLogger().severe("Error getting team data: " + e.getMessage());
            return null;
        }
    }

    public ArenaData getArenaData(String arenaName) {
        try {
            return databaseManager.getArenaData(arenaName);
        } catch (SQLException e) {
            plugin.getLogger().severe("Error getting arena data: " + e.getMessage());
            return null;
        }
    }

    public List<GeneratorData> getGeneratorData(String arenaName) {
        try {
            return databaseManager.getGenerators(arenaName);
        } catch (SQLException e) {
            plugin.getLogger().severe("Error getting generator data: " + e.getMessage());
            return null;
        }
    }

    public boolean isInSetup(Player player) {
        return setupSessions.containsKey(player.getUniqueId().toString());
    }

    private static class ArenaSetup {
        String arenaName;
        int teamsCount;
        int playersPerTeam;
        int bedsSet = 0;
        int spawnsSet = 0;

        ArenaSetup(String arenaName, int teamsCount, int playersPerTeam) {
            this.arenaName = arenaName;
            this.teamsCount = teamsCount;
            this.playersPerTeam = playersPerTeam;
        }
    }
}
