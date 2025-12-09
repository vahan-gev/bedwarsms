package org.vahangev.bedwarsms;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;
import java.util.stream.Collectors;
import java.util.HashSet;
import java.util.Set;

public class BedWarsGame {
    private final BedWarsMS plugin;
    private final String arenaName;
    private final ArenaData arenaData;
    private GameState state;
    private final Map<String, List<UUID>> teams;
    private final Map<UUID, String> playerTeams;
    private final Map<String, Boolean> bedStatus; 
    private final List<Generator> generators;
    private final List<UUID> players;
    private final List<UUID> spectators;
    private final List<org.bukkit.entity.Villager> villagers;
    private final Set<String> playerPlacedBlocks; 
    private int countdown;
    private BukkitTask countdownTask;
    private BukkitTask gameTask;

    public BedWarsGame(BedWarsMS plugin, String arenaName, ArenaData arenaData, List<TeamData> teamDataList, List<GeneratorData> generatorDataList) {
        this.plugin = plugin;
        this.arenaName = arenaName;
        this.arenaData = arenaData;
        this.state = GameState.WAITING;
        this.teams = new HashMap<>();
        this.playerTeams = new HashMap<>();
        this.bedStatus = new HashMap<>();
        this.generators = new ArrayList<>();
        this.players = new ArrayList<>();
        this.spectators = new ArrayList<>();
        this.villagers = new ArrayList<>();
        this.playerPlacedBlocks = new HashSet<>();
        this.countdown = 10;

        
        for (TeamData teamData : teamDataList) {
            teams.put(teamData.teamName, new ArrayList<>());
            bedStatus.put(teamData.teamName, true);
        }

        
        for (GeneratorData genData : generatorDataList) {
            Generator generator = new Generator(genData.location, genData.type, genData.level, plugin);
            generators.add(generator);
        }
    }

    public void addPlayer(Player player) {
        if (state != GameState.WAITING && state != GameState.STARTING) {
            player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "Game has already started!");
            return;
        }

        if (players.contains(player.getUniqueId())) {
            player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "You are already in this game!");
            return;
        }

        if (players.size() >= arenaData.maxPlayers) {
            player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "Game is full!");
            return;
        }

        
        player.getActivePotionEffects().clear();
        player.getInventory().clear();
        player.setGameMode(org.bukkit.GameMode.SURVIVAL);
        player.setHealth(20.0);
        player.setFoodLevel(20);
        player.setFireTicks(0);
        player.setFallDistance(0);
        
        
        player.getInventory().setHelmet(null);
        player.getInventory().setChestplate(null);
        player.getInventory().setLeggings(null);
        player.getInventory().setBoots(null);

        players.add(player.getUniqueId());
        assignTeam(player);

        
        if (arenaData.lobbyLocation != null) {
            player.teleport(arenaData.lobbyLocation);
        }
        player.sendMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "You joined " + ChatColor.AQUA + arenaName + ChatColor.YELLOW + "" + ChatColor.BOLD + "!");
        broadcastMessage(ChatColor.GOLD + "");
        broadcastMessage(ChatColor.GOLD + "" + ChatColor.AQUA + ChatColor.BOLD + player.getName() + ChatColor.YELLOW + " joined the game! " + ChatColor.WHITE + "(" + ChatColor.GREEN + players.size() + ChatColor.WHITE + "/" + ChatColor.GREEN + arenaData.maxPlayers + ChatColor.WHITE + ")");
        broadcastMessage(ChatColor.GOLD + "");

        
        if (players.size() >= arenaData.minPlayers && state == GameState.WAITING) {
            startCountdown();
        }
    }

    private void assignTeam(Player player) {
        
        String teamName = teams.entrySet().stream()
                .min(Comparator.comparingInt(entry -> entry.getValue().size()))
                .map(Map.Entry::getKey)
                .orElse(null);

        if (teamName != null && teams.get(teamName).size() < arenaData.playersPerTeam) {
            teams.get(teamName).add(player.getUniqueId());
            playerTeams.put(player.getUniqueId(), teamName);
            player.sendMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "You joined team " + ChatColor.AQUA + "" + ChatColor.BOLD + teamName + ChatColor.YELLOW + "" + ChatColor.BOLD + "!");
        }
    }

    public void removePlayer(Player player) {
        UUID uuid = player.getUniqueId();
        players.remove(uuid);
        spectators.remove(uuid);

        String teamName = playerTeams.remove(uuid);
        if (teamName != null) {
            teams.get(teamName).remove(uuid);
        }
        
        
        if (player.isOnline()) {
            player.getInventory().clear();
            player.getActivePotionEffects().clear();
            player.getInventory().setHelmet(null);
            player.getInventory().setChestplate(null);
            player.getInventory().setLeggings(null);
            player.getInventory().setBoots(null);
            player.setGameMode(org.bukkit.GameMode.SURVIVAL);
            player.setHealth(20.0);
            player.setFoodLevel(20);
            player.setFireTicks(0);
            player.setFallDistance(0);
        }

        
        if (teamName != null && teams.get(teamName).isEmpty() && !bedStatus.get(teamName)) {
            checkWinCondition();
        }
    }

    public void startCountdown() {
        if (state != GameState.WAITING) return;

        state = GameState.STARTING;
        countdown = 10;

        countdownTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (countdown > 0) {
                    broadcastMessage(ChatColor.GOLD + "");
                    broadcastMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "Game starting in " + ChatColor.AQUA + "" + ChatColor.BOLD + countdown + ChatColor.YELLOW + "" + ChatColor.BOLD + " second" + (countdown == 1 ? "" : "s") + "!");
                    broadcastMessage(ChatColor.GOLD + "");
                    countdown--;
                } else {
                    startGame();
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }
    
    public void forceStartGame() {
        if (state == GameState.IN_PROGRESS || state == GameState.ENDING) {
            broadcastMessage(ChatColor.RED + "Game is already in progress or ending!");
            return;
        }
        
        
        if (countdownTask != null) {
            countdownTask.cancel();
            countdownTask = null;
        }
        
        
        broadcastMessage(ChatColor.GOLD + "");
        broadcastMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "Game forcefully started by admin!");
        broadcastMessage(ChatColor.GOLD + "");
        startGame();
    }
    
    public void forceEndGame() {
        if (state == GameState.ENDING) {
            broadcastMessage(ChatColor.RED + "");
            broadcastMessage(ChatColor.RED + "" + ChatColor.BOLD + "Game is already ending!");
            broadcastMessage(ChatColor.RED + "");
            return;
        }
        
        
        String winningTeam = null;
        for (Map.Entry<String, List<UUID>> entry : teams.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                
                for (UUID uuid : entry.getValue()) {
                    Player p = Bukkit.getPlayer(uuid);
                    if (p != null && p.isOnline() && !spectators.contains(uuid)) {
                        winningTeam = entry.getKey();
                        break;
                    }
                }
                if (winningTeam != null) break;
            }
        }
        
        broadcastMessage(ChatColor.RED + "");
        broadcastMessage(ChatColor.RED + "" + ChatColor.BOLD + "Game forcefully ended by admin!");
        broadcastMessage(ChatColor.RED + "");
        endGame(winningTeam);
    }

    private void startGame() {
        state = GameState.IN_PROGRESS;
        broadcastMessage(ChatColor.GOLD + "");
        broadcastMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "GAME STARTED!");
        broadcastMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "Protect your bed!");
        broadcastMessage(ChatColor.GOLD + "");

        
        List<TeamData> teamDataList = plugin.getArenaManager().getTeamData(arenaName);
        for (TeamData teamData : teamDataList) {
            List<UUID> teamPlayers = teams.get(teamData.teamName);
            if (teamData.spawnLocation != null) {
                for (UUID uuid : teamPlayers) {
                    Player player = Bukkit.getPlayer(uuid);
                    if (player != null) {
                        
                        player.getActivePotionEffects().clear();
                        player.setGameMode(org.bukkit.GameMode.SURVIVAL);
                        player.setHealth(20.0);
                        player.setFoodLevel(20);
                        player.setFireTicks(0);
                        player.setFallDistance(0);
                        player.getInventory().clear();
                        
                        player.teleport(teamData.spawnLocation);
                        player.sendMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "Protect your bed at:");
                        player.sendMessage(ChatColor.GOLD + "" + ChatColor.AQUA + teamData.bedLocation.getBlockX() + ", " + 
                                         teamData.bedLocation.getBlockY() + ", " + teamData.bedLocation.getBlockZ());
                        
                        updateScoreboardForPlayer(player);
                    }
                }
            }
        }

        
        for (Generator generator : generators) {
            generator.start();
        }

        
        spawnVillagers();

        
        gameTask = new BukkitRunnable() {
            @Override
            public void run() {
                
                updateScoreboard();
                checkWinCondition();
                
                
                if (arenaData.lobbyLocation != null && arenaData.lobbyLocation.getWorld() != null) {
                    for (org.bukkit.entity.Item item : arenaData.lobbyLocation.getWorld().getEntitiesByClass(org.bukkit.entity.Item.class)) {
                        String itemType = item.getItemStack().getType().toString();
                        if (itemType.contains("BED")) {
                            item.remove();
                        }
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L); 

        
        updateScoreboard();
    }

    public void breakBed(Location bedLocation, Player breaker) {
        
        List<TeamData> teamDataList = plugin.getArenaManager().getTeamData(arenaName);
        if (teamDataList == null) {
            plugin.getLogger().warning("Team data is null for arena: " + arenaName);
            return;
        }

        String breakerTeam = playerTeams.get(breaker.getUniqueId());
        
        for (TeamData teamData : teamDataList) {
            if (teamData.bedLocation == null) continue;

            
            boolean isBedBlock = false;
            Location bedLoc = teamData.bedLocation;
            
            
            if (bedLoc.getBlockX() == bedLocation.getBlockX() &&
                Math.abs(bedLoc.getBlockY() - bedLocation.getBlockY()) <= 1 &&
                bedLoc.getBlockZ() == bedLocation.getBlockZ()) {
                isBedBlock = true;
            }
            
            
            Location[] adjacentBlocks = {
                bedLoc.clone().add(1, 0, 0),
                bedLoc.clone().add(-1, 0, 0),
                bedLoc.clone().add(0, 0, 1),
                bedLoc.clone().add(0, 0, -1),
                bedLoc.clone().add(1, 1, 0),
                bedLoc.clone().add(-1, 1, 0),
                bedLoc.clone().add(0, 1, 1),
                bedLoc.clone().add(0, 1, -1),
                bedLoc.clone().add(1, -1, 0),
                bedLoc.clone().add(-1, -1, 0),
                bedLoc.clone().add(0, -1, 1),
                bedLoc.clone().add(0, -1, -1)
            };
            
            for (Location adjLoc : adjacentBlocks) {
                if (adjLoc.getBlockX() == bedLocation.getBlockX() &&
                    adjLoc.getBlockY() == bedLocation.getBlockY() &&
                    adjLoc.getBlockZ() == bedLocation.getBlockZ()) {
                    
                    Material adjType = adjLoc.getBlock().getType();
                    if (adjType.toString().contains("BED")) {
                        isBedBlock = true;
                        break;
                    }
                }
            }

            if (isBedBlock) {
                String teamName = teamData.teamName;
                
                
                if (teamName.equals(breakerTeam)) {
                    
                    
                    if (bedLocation.getBlock().getType() == Material.AIR || !bedLocation.getBlock().getType().toString().contains("BED")) {
                        bedLocation.getBlock().setType(Material.RED_BED);
                    }
                    
                    if (bedLoc.getBlock().getType() == Material.AIR || !bedLoc.getBlock().getType().toString().contains("BED")) {
                        bedLoc.getBlock().setType(Material.RED_BED);
                    }
                    
                    for (Location adjLoc : adjacentBlocks) {
                        Material adjType = adjLoc.getBlock().getType();
                        if (adjType == Material.AIR || !adjType.toString().contains("BED")) {
                            
                            double dist = adjLoc.distance(bedLoc);
                            if (dist <= 1.5) {
                                adjLoc.getBlock().setType(Material.RED_BED);
                            }
                        }
                    }
                    return;
                }

                
                if (!bedStatus.get(teamName)) {
                    breaker.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "This bed is already broken!");
                    return;
                }

                
                bedStatus.put(teamName, false);
                
                
                bedLocation.getBlock().setType(Material.AIR);
                
                
                for (Location adjLoc : adjacentBlocks) {
                    Material adjType = adjLoc.getBlock().getType();
                    if (adjType.toString().contains("BED")) {
                        adjLoc.getBlock().setType(Material.AIR);
                        break;
                    }
                }
                
                
                if (bedLoc.getBlock().getType().toString().contains("BED")) {
                    bedLoc.getBlock().setType(Material.AIR);
                }

                
                breaker.sendTitle(ChatColor.RED + "BED DESTROYED!", ChatColor.YELLOW + "You broke " + teamName + "'s bed!", 10, 60, 10);
                
                
                for (UUID uuid : teams.get(teamName)) {
                    Player player = Bukkit.getPlayer(uuid);
                    if (player != null && player.isOnline()) {
                        player.sendTitle(ChatColor.RED + "BED DESTROYED!", ChatColor.YELLOW + "Your bed was broken by " + breaker.getName() + "!", 10, 60, 10);
                        player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "YOUR BED WAS DESTROYED!");
                        player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "You can no longer respawn!");
                    }
                }

                broadcastMessage(ChatColor.RED + "");
                broadcastMessage(ChatColor.RED + "" + ChatColor.YELLOW + ChatColor.BOLD + teamName.toUpperCase() + " BED WAS DESTROYED!");
                broadcastMessage(ChatColor.RED + "" + ChatColor.GOLD + "Destroyed by: " + ChatColor.AQUA + "" + ChatColor.BOLD + breaker.getName());
                broadcastMessage(ChatColor.RED + "");
                
                
                plugin.giveCoins(breaker, 100);

                
                try {
                    Map<String, Integer> stats = plugin.getDatabaseManager().getPlayerStats(breaker.getUniqueId());
                    plugin.getDatabaseManager().updatePlayerStats(breaker.getUniqueId(), 
                        stats.get("wins"), stats.get("losses"), 
                        stats.get("kills"), stats.get("deaths"), 
                        stats.get("beds_broken") + 1);
                } catch (Exception e) {
                    plugin.getLogger().warning("Error updating stats: " + e.getMessage());
                }

                
                updateScoreboard();

                
                checkWinCondition();
                return;
            }
        }
        
        plugin.getLogger().warning("Bed location not found for: " + bedLocation.getBlockX() + ", " + bedLocation.getBlockY() + ", " + bedLocation.getBlockZ());
    }

    public void playerDeath(Player player) {
        String teamName = playerTeams.get(player.getUniqueId());
        if (teamName == null) return;

        
        if (!bedStatus.get(teamName)) {
            
            player.sendTitle(
                ChatColor.RED + "" + ChatColor.BOLD + "YOU DIED!",
                ChatColor.YELLOW + "Your bed was destroyed!",
                10, 40, 10
            );
            player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "Your bed was destroyed!");
            player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "You cannot respawn!");
            
            players.remove(player.getUniqueId());
            spectators.add(player.getUniqueId());
            
            if (arenaData.spectatorLocation != null) {
                player.teleport(arenaData.spectatorLocation);
            }
            player.setGameMode(org.bukkit.GameMode.SPECTATOR);
            
            
            List<UUID> teamPlayers = teams.get(teamName);
            boolean teamEliminated = true;
            for (UUID uuid : teamPlayers) {
                Player p = Bukkit.getPlayer(uuid);
                if (p != null && p.isOnline() && !spectators.contains(uuid)) {
                    teamEliminated = false;
                    break;
                }
            }

            if (teamEliminated) {
                broadcastMessage(ChatColor.RED + "");
                broadcastMessage(ChatColor.RED + "" + ChatColor.YELLOW + ChatColor.BOLD + teamName + " team has been eliminated!");
                broadcastMessage(ChatColor.RED + "");
                checkWinCondition();
            }
        } else {
            
            Player killer = player.getKiller();
            if (killer != null && killer != player) {
                player.sendTitle(
                    ChatColor.RED + "" + ChatColor.BOLD + "YOU DIED!",
                    ChatColor.YELLOW + "Killed by " + killer.getName(),
                    10, 40, 10
                );
            } else {
                player.sendTitle(
                    ChatColor.RED + "" + ChatColor.BOLD + "YOU DIED!",
                    ChatColor.YELLOW + "Respawning in 3 seconds...",
                    10, 40, 10
                );
            }
            
            
            List<TeamData> teamDataList = plugin.getArenaManager().getTeamData(arenaName);
            Location teamSpawn = null;
            for (TeamData teamData : teamDataList) {
                if (teamData.teamName.equals(teamName) && teamData.spawnLocation != null) {
                    teamSpawn = teamData.spawnLocation;
                    break;
                }
            }
            
            if (teamSpawn == null) {
                
                if (arenaData.spectatorLocation != null) {
                    teamSpawn = arenaData.spectatorLocation;
                } else {
                    plugin.getLogger().warning("No spawn location found for team " + teamName);
                    return;
                }
            }
            
            
            final Location finalTeamSpawn = teamSpawn.clone();
            final String finalTeamName = teamName;
            
            
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (player.isOnline()) {
                    player.spigot().respawn();
                }
            }, 1L);
            
            
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (player.isOnline() && isPlayerInGame(player.getUniqueId())) {
                    
                    player.setGameMode(org.bukkit.GameMode.SPECTATOR);
                    
                    
                    player.getInventory().clear();
                    player.getActivePotionEffects().clear();
                    player.setHealth(20.0);
                    player.setFoodLevel(20);
                    player.setFireTicks(0);
                    player.setFallDistance(0);
                    
                    
                    Location spectatorLocation = finalTeamSpawn.clone().add(0, 100, 0);
                    player.teleport(spectatorLocation);
                }
            }, 2L);
            
            
            final int[] countdown = {5};
            BukkitTask countdownTask = new BukkitRunnable() {
                @Override
                public void run() {
                    if (!player.isOnline() || !isPlayerInGame(player.getUniqueId())) {
                        cancel();
                        return;
                    }
                    
                    
                    if (countdown[0] > 0) {
                        
                        player.sendTitle(
                            ChatColor.RED + "" + ChatColor.BOLD + "YOU DIED!",
                            ChatColor.YELLOW + "Respawning in " + ChatColor.GOLD + countdown[0] + ChatColor.YELLOW + " second" + (countdown[0] == 1 ? "" : "s") + "...",
                            0, 40, 0
                        );
                        countdown[0]--;
                    } else {
                        
                        
                        player.setGameMode(org.bukkit.GameMode.SURVIVAL);
                        
                        
                        player.teleport(finalTeamSpawn);
                        
                        
                        player.getInventory().clear();
                        player.setHealth(20.0);
                        player.setFoodLevel(20);
                        player.setFireTicks(0);
                        player.setFallDistance(0);
                        player.getActivePotionEffects().clear();
                        
                        player.sendTitle(
                            ChatColor.GREEN + "" + ChatColor.BOLD + "RESPAWNED!",
                            ChatColor.YELLOW + "You're back in the fight!",
                            10, 40, 10
                        );
                        player.sendMessage(ChatColor.GREEN + "" + ChatColor.BOLD + "You respawned!");
                        cancel();
                    }
                }
            }.runTaskTimer(plugin, 2L, 20L); 
        }
    }

    public void playerKill(Player killer, Player victim) {
        
        plugin.giveCoins(killer, 10);

        String killerTeam = playerTeams.get(killer.getUniqueId());
        String victimTeam = playerTeams.get(victim.getUniqueId());
        
        broadcastMessage(ChatColor.GOLD + "");
        broadcastMessage(ChatColor.GOLD + "" + ChatColor.RED + ChatColor.BOLD + victim.getName() + ChatColor.YELLOW + " was killed by " + ChatColor.AQUA + "" + ChatColor.BOLD + killer.getName() + ChatColor.GOLD + "!");
        broadcastMessage(ChatColor.GOLD + "");
        
        
        try {
            Map<String, Integer> killerStats = plugin.getDatabaseManager().getPlayerStats(killer.getUniqueId());
            Map<String, Integer> victimStats = plugin.getDatabaseManager().getPlayerStats(victim.getUniqueId());
            plugin.getDatabaseManager().updatePlayerStats(killer.getUniqueId(), 
                killerStats.get("wins"), killerStats.get("losses"), 
                killerStats.get("kills") + 1, killerStats.get("deaths"), 
                killerStats.get("beds_broken"));
            plugin.getDatabaseManager().updatePlayerStats(victim.getUniqueId(), 
                victimStats.get("wins"), victimStats.get("losses"), 
                victimStats.get("kills"), victimStats.get("deaths") + 1, 
                victimStats.get("beds_broken"));
        } catch (Exception e) {
            plugin.getLogger().warning("Error updating stats: " + e.getMessage());
        }
        
        
        updateScoreboard();
    }

    private void checkWinCondition() {
        if (state != GameState.IN_PROGRESS) return;

        
        List<String> activeTeams = new ArrayList<>();
        for (Map.Entry<String, List<UUID>> entry : teams.entrySet()) {
            String teamName = entry.getKey();
            boolean bedIntact = bedStatus.get(teamName);
            boolean hasAlivePlayers = false;

            for (UUID uuid : entry.getValue()) {
                Player player = Bukkit.getPlayer(uuid);
                if (player != null && player.isOnline() && !spectators.contains(uuid)) {
                    hasAlivePlayers = true;
                    break;
                }
            }

            
            if (bedIntact || hasAlivePlayers) {
                activeTeams.add(teamName);
            }
        }

        
        if (activeTeams.size() == 1) {
            endGame(activeTeams.get(0));
        } else if (activeTeams.size() == 0) {
            
            endGame(null);
        }
    }

    private void updateScoreboard() {
        if (state != GameState.IN_PROGRESS) return;

        for (UUID uuid : players) {
            Player player = Bukkit.getPlayer(uuid);
            if (player == null || !player.isOnline()) continue;
            
            updateScoreboardForPlayer(player);
        }
    }
    
    public void updateScoreboardForPlayer(Player player) {
        UUID uuid = player.getUniqueId();
        
        
        boolean inDuel = false;
        try {
            org.bukkit.plugin.Plugin duelsPlugin = Bukkit.getPluginManager().getPlugin("GevorgyanDuels");
            if (duelsPlugin != null && duelsPlugin.isEnabled()) {
                java.lang.reflect.Method getGameManager = duelsPlugin.getClass().getMethod("getGameManager");
                Object gameManager = getGameManager.invoke(duelsPlugin);
                java.lang.reflect.Method getPlayerGame = gameManager.getClass().getMethod("getPlayerGame", Player.class);
                Object duelGame = getPlayerGame.invoke(gameManager, player);
                if (duelGame != null) {
                    inDuel = true;
                }
            }
        } catch (Exception e) {
            
        }

        if (inDuel) {
            return; 
        }

        
        
        Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();
        Objective obj = board.registerNewObjective("bedwars_" + System.currentTimeMillis(), "dummy", ChatColor.GOLD + "" + ChatColor.BOLD + "BED WARS");
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);

        int line = 15;

        
        String playerTeam = playerTeams.get(uuid);
        if (playerTeam != null) {
            boolean bedIntact = bedStatus.get(playerTeam);
            String bedStatusStr = bedIntact ? ChatColor.GREEN + "✓" : ChatColor.RED + "✗";
            obj.getScore(ChatColor.YELLOW + "Your Team: " + ChatColor.WHITE + playerTeam + " " + bedStatusStr).setScore(line--);
        }

        obj.getScore(" ").setScore(line--);

        
        obj.getScore(ChatColor.GOLD + "Team Status:").setScore(line--);
        for (Map.Entry<String, List<UUID>> entry : teams.entrySet()) {
            String teamName = entry.getKey();
            boolean bedIntact = bedStatus.get(teamName);
            int aliveCount = 0;
            for (UUID teamUuid : entry.getValue()) {
                Player p = Bukkit.getPlayer(teamUuid);
                if (p != null && p.isOnline() && !spectators.contains(teamUuid)) {
                    aliveCount++;
                }
            }
            String bedIcon = bedIntact ? ChatColor.GREEN + "✓" : ChatColor.RED + "✗";
            String teamLine = ChatColor.WHITE + teamName + ": " + bedIcon + " " + ChatColor.GRAY + "(" + aliveCount + ")";
            obj.getScore(teamLine).setScore(line--);
        }

        obj.getScore("  ").setScore(line--);

        
        try {
            Map<String, Integer> stats = plugin.getDatabaseManager().getPlayerStats(uuid);
            obj.getScore(ChatColor.AQUA + "Your Stats:").setScore(line--);
            obj.getScore(ChatColor.GRAY + "Kills: " + ChatColor.WHITE + stats.get("kills")).setScore(line--);
            obj.getScore(ChatColor.GRAY + "Deaths: " + ChatColor.WHITE + stats.get("deaths")).setScore(line--);
            obj.getScore(ChatColor.GRAY + "Beds Broken: " + ChatColor.WHITE + stats.get("beds_broken")).setScore(line--);
        } catch (Exception e) {
            
        }

        player.setScoreboard(board);
    }

    private void endGame(String winningTeam) {
        state = GameState.ENDING;
        
        if (winningTeam != null) {
            
            List<UUID> winners = teams.get(winningTeam);
            if (winners != null) {
                for (UUID uuid : winners) {
                    Player player = Bukkit.getPlayer(uuid);
                    if (player != null && player.isOnline()) {
                        
                        player.sendTitle(
                            ChatColor.GREEN + "" + ChatColor.BOLD + "VICTORY!",
                            ChatColor.YELLOW + "Your team won the game!",
                            10, 60, 10
                        );
                        
                        
                        player.playSound(player.getLocation(), org.bukkit.Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
                        
                        
                        spawnFireworks(player.getLocation().add(0, 2, 0), 5);
                        
                        plugin.giveCoins(player, 1000);
                        player.sendMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "You earned " + ChatColor.AQUA + "" + ChatColor.BOLD + "1000 coins" + ChatColor.YELLOW + "" + ChatColor.BOLD + " for winning!");
                        
                        try {
                            Map<String, Integer> stats = plugin.getDatabaseManager().getPlayerStats(uuid);
                            plugin.getDatabaseManager().updatePlayerStats(uuid, 
                                stats.get("wins") + 1, stats.get("losses"), 
                                stats.get("kills"), stats.get("deaths"), 
                                stats.get("beds_broken"));
                        } catch (Exception e) {
                            plugin.getLogger().warning("Error updating winner stats: " + e.getMessage());
                        }
                    }
                }
            }
            
            
            for (Map.Entry<String, List<UUID>> entry : teams.entrySet()) {
                if (!entry.getKey().equals(winningTeam)) {
                    for (UUID uuid : entry.getValue()) {
                        Player player = Bukkit.getPlayer(uuid);
                        if (player != null && player.isOnline()) {
                            player.sendTitle(
                                ChatColor.RED + "" + ChatColor.BOLD + "DEFEAT",
                                ChatColor.YELLOW + winningTeam + " team won!",
                                10, 60, 10
                            );
                            
                            
                            try {
                                Map<String, Integer> stats = plugin.getDatabaseManager().getPlayerStats(uuid);
                                plugin.getDatabaseManager().updatePlayerStats(uuid, 
                                    stats.get("wins"), stats.get("losses") + 1, 
                                    stats.get("kills"), stats.get("deaths"), 
                                    stats.get("beds_broken"));
                            } catch (Exception e) {
                                
                            }
                        }
                    }
                }
            }
            
            
            broadcastMessage(ChatColor.GOLD + "");
            broadcastMessage(ChatColor.GOLD + "" + ChatColor.YELLOW + ChatColor.BOLD + winningTeam.toUpperCase() + " TEAM WON THE GAME!");
            broadcastMessage(ChatColor.GOLD + "");
        } else {
            broadcastMessage(ChatColor.YELLOW + "");
            broadcastMessage(ChatColor.YELLOW + "" + ChatColor.BOLD + "Game ended!");
            broadcastMessage(ChatColor.YELLOW + "");
        }

        
        for (Generator generator : generators) {
            generator.stop();
        }

        
        for (org.bukkit.entity.Villager villager : villagers) {
            if (villager != null && !villager.isDead()) {
                villager.remove();
            }
        }
        villagers.clear();

        
        if (countdownTask != null) {
            countdownTask.cancel();
        }
        if (gameTask != null) {
            gameTask.cancel();
        }

        
        for (UUID uuid : players) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                
                player.getInventory().clear();
                player.getActivePotionEffects().clear();
                player.getInventory().setHelmet(null);
                player.getInventory().setChestplate(null);
                player.getInventory().setLeggings(null);
                player.getInventory().setBoots(null);
                player.setGameMode(org.bukkit.GameMode.SURVIVAL);
                player.setHealth(20.0);
                player.setFoodLevel(20);
                player.setFireTicks(0);
                player.setFallDistance(0);
                
                
                player.setScoreboard(Bukkit.getScoreboardManager().getNewScoreboard());
                
                restoreMainScoreboard(player);
            }
        }
        for (UUID uuid : spectators) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                
                player.getInventory().clear();
                player.getActivePotionEffects().clear();
                player.getInventory().setHelmet(null);
                player.getInventory().setChestplate(null);
                player.getInventory().setLeggings(null);
                player.getInventory().setBoots(null);
                player.setGameMode(org.bukkit.GameMode.SURVIVAL);
                player.setHealth(20.0);
                player.setFoodLevel(20);
                player.setFireTicks(0);
                player.setFallDistance(0);
                
                
                player.setScoreboard(Bukkit.getScoreboardManager().getNewScoreboard());
                
                restoreMainScoreboard(player);
            }
        }

        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            plugin.restoreArenaWorld(arenaName);
        }, 100L); 

        
        new BukkitRunnable() {
            @Override
            public void run() {
                for (UUID uuid : players) {
                    Player player = Bukkit.getPlayer(uuid);
                    if (player != null) {
                        player.teleport(Bukkit.getWorlds().get(0).getSpawnLocation());
                        player.sendMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "Returning to lobby...");
                    }
                }
                for (UUID uuid : spectators) {
                    Player player = Bukkit.getPlayer(uuid);
                    if (player != null) {
                        player.teleport(Bukkit.getWorlds().get(0).getSpawnLocation());
                    }
                }
                plugin.endGame(arenaName);
            }
        }.runTaskLater(plugin, 200L); 
    }

    private void spawnVillagers() {
        try {
            List<VillagerData> villagerDataList = plugin.getDatabaseManager().getVillagerData(arenaName);
            
            
            if (arenaData.lobbyLocation != null && arenaData.lobbyLocation.getWorld() != null) {
                for (org.bukkit.entity.Entity entity : arenaData.lobbyLocation.getWorld().getEntities()) {
                    if (entity instanceof org.bukkit.entity.Villager) {
                        Villager v = (org.bukkit.entity.Villager) entity;
                        if (v.getCustomName() != null) {
                            String customName = v.getCustomName();
                            if (customName.equals(ChatColor.GREEN + "Shop") || customName.equals(ChatColor.AQUA + "Generator Upgrades")) {
                                v.remove();
                            }
                        }
                    }
                }
            }
            
            for (VillagerData villagerData : villagerDataList) {
                Location loc = villagerData.location;
                if (loc == null || loc.getWorld() == null) continue;
                
                
                boolean villagerExists = false;
                for (org.bukkit.entity.Entity entity : loc.getWorld().getNearbyEntities(loc, 2, 2, 2)) {
                    if (entity instanceof org.bukkit.entity.Villager) {
                        Villager v = (org.bukkit.entity.Villager) entity;
                        if (v.getCustomName() != null) {
                            String customName = v.getCustomName();
                            if (customName.equals(ChatColor.GREEN + "Shop") || customName.equals(ChatColor.AQUA + "Generator Upgrades")) {
                                villagerExists = true;
                                break;
                            }
                        }
                    }
                }
                
                if (villagerExists) {
                    plugin.getLogger().fine("Villager already exists at location: " + loc.getBlockX() + ", " + loc.getBlockY() + ", " + loc.getBlockZ());
                    continue; 
                }
                
                
                org.bukkit.entity.Villager villager = loc.getWorld().spawn(loc, org.bukkit.entity.Villager.class);
                villager.setAI(false); 
                villager.setInvulnerable(true); 
                
                
                if (villagerData.type != null && villagerData.type.equals("GENERATOR_UPGRADES")) {
                    villager.setCustomName(ChatColor.AQUA + "Generator Upgrades");
                } else {
                    villager.setCustomName(ChatColor.GREEN + "Shop");
                }
                
                villager.setCustomNameVisible(true);
                villager.setProfession(org.bukkit.entity.Villager.Profession.ARMORER); 
                villager.setSilent(true); 
                
                
                org.bukkit.inventory.MerchantRecipe recipe1 = new org.bukkit.inventory.MerchantRecipe(
                    new org.bukkit.inventory.ItemStack(Material.IRON_SWORD, 1), 0
                );
                recipe1.addIngredient(new org.bukkit.inventory.ItemStack(Material.IRON_INGOT, 10));
                
                org.bukkit.inventory.MerchantRecipe recipe2 = new org.bukkit.inventory.MerchantRecipe(
                    new org.bukkit.inventory.ItemStack(Material.DIAMOND_SWORD, 1), 0
                );
                recipe2.addIngredient(new org.bukkit.inventory.ItemStack(Material.DIAMOND, 3));
                
                org.bukkit.inventory.MerchantRecipe recipe3 = new org.bukkit.inventory.MerchantRecipe(
                    new org.bukkit.inventory.ItemStack(Material.GOLDEN_APPLE, 1), 0
                );
                recipe3.addIngredient(new org.bukkit.inventory.ItemStack(Material.GOLD_INGOT, 3));
                
                org.bukkit.inventory.MerchantRecipe recipe4 = new org.bukkit.inventory.MerchantRecipe(
                    new org.bukkit.inventory.ItemStack(Material.OBSIDIAN, 4), 0
                );
                recipe4.addIngredient(new org.bukkit.inventory.ItemStack(Material.EMERALD, 4));
                
                org.bukkit.inventory.MerchantRecipe recipe5 = new org.bukkit.inventory.MerchantRecipe(
                    new org.bukkit.inventory.ItemStack(Material.WHITE_WOOL, 16), 0
                );
                recipe5.addIngredient(new org.bukkit.inventory.ItemStack(Material.IRON_INGOT, 4));
                
                java.util.List<org.bukkit.inventory.MerchantRecipe> recipes = new java.util.ArrayList<>();
                recipes.add(recipe1);
                recipes.add(recipe2);
                recipes.add(recipe3);
                recipes.add(recipe4);
                recipes.add(recipe5);
                villager.setRecipes(recipes);
                
                villagers.add(villager);
                plugin.getLogger().fine("Spawned villager at " + loc.getBlockX() + ", " + loc.getBlockY() + ", " + loc.getBlockZ());
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Error spawning villagers: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void spawnFireworks(Location location, int count) {
        for (int i = 0; i < count; i++) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                org.bukkit.entity.Firework firework = location.getWorld().spawn(location, org.bukkit.entity.Firework.class);
                org.bukkit.FireworkEffect.Builder builder = org.bukkit.FireworkEffect.builder();
                builder.with(org.bukkit.FireworkEffect.Type.BURST);
                builder.withColor(org.bukkit.Color.YELLOW, org.bukkit.Color.ORANGE, org.bukkit.Color.RED);
                builder.withFade(org.bukkit.Color.RED);
                builder.withFlicker();
                builder.withTrail();
                org.bukkit.FireworkEffect effect = builder.build();
                org.bukkit.inventory.meta.FireworkMeta meta = firework.getFireworkMeta();
                meta.addEffect(effect);
                meta.setPower(1);
                firework.setFireworkMeta(meta);
                
                
                
                
                
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    firework.detonate();
                }, 5L);
            }, i * 10L); 
        }
    }

    private void restoreMainScoreboard(Player player) {
        
        player.setScoreboard(Bukkit.getScoreboardManager().getNewScoreboard());
        
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            try {
                org.bukkit.plugin.Plugin scoreboardPlugin = Bukkit.getPluginManager().getPlugin("GevorgyanScoreboard");
                if (scoreboardPlugin != null && scoreboardPlugin.isEnabled()) {
                    java.lang.reflect.Method getScoreboardManager = scoreboardPlugin.getClass().getMethod("getScoreboardManager");
                    Object scoreboardManager = getScoreboardManager.invoke(scoreboardPlugin);
                    java.lang.reflect.Method updateScoreboard = scoreboardManager.getClass().getMethod("updateScoreboard", Player.class);
                    updateScoreboard.invoke(scoreboardManager, player);
                }
            } catch (Exception e) {
                
            }
        }, 20L); 
    }

    public void broadcastMessage(String message) {
        for (UUID uuid : players) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                player.sendMessage(message);
            }
        }
        for (UUID uuid : spectators) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                player.sendMessage(message);
            }
        }
    }

    public boolean isPlayerInGame(UUID uuid) {
        return players.contains(uuid) || spectators.contains(uuid);
    }

    public String getPlayerTeam(UUID uuid) {
        return playerTeams.get(uuid);
    }

    public String getArenaName() {
        return arenaName;
    }

    public GameState getState() {
        return state;
    }

    public List<UUID> getPlayers() {
        return new ArrayList<>(players);
    }

    public ArenaData getArenaData() {
        return arenaData;
    }
    
    public boolean isBedIntact(String teamName) {
        return bedStatus.getOrDefault(teamName, false);
    }
    
    public List<Generator> getGenerators() {
        return new ArrayList<>(generators);
    }
    
    public void addPlayerPlacedBlock(Location location) {
        if (location != null && location.getWorld() != null) {
            String key = location.getWorld().getName() + ":" + location.getBlockX() + ":" + location.getBlockY() + ":" + location.getBlockZ();
            playerPlacedBlocks.add(key);
        }
    }
    
    public boolean isPlayerPlacedBlock(Location location) {
        if (location == null || location.getWorld() == null) {
            return false;
        }
        String key = location.getWorld().getName() + ":" + location.getBlockX() + ":" + location.getBlockY() + ":" + location.getBlockZ();
        return playerPlacedBlocks.contains(key);
    }
    
    public void removePlayerPlacedBlock(Location location) {
        if (location != null && location.getWorld() != null) {
            String key = location.getWorld().getName() + ":" + location.getBlockX() + ":" + location.getBlockY() + ":" + location.getBlockZ();
            playerPlacedBlocks.remove(key);
        }
    }
}
