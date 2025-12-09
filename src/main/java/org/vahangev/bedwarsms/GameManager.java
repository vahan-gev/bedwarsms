package org.vahangev.bedwarsms;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.sql.SQLException;
import java.util.*;

public class GameManager {
    private final BedWarsMS plugin;
    private final Map<String, BedWarsGame> activeGames;
    private final Map<UUID, String> playerGames;

    public GameManager(BedWarsMS plugin) {
        this.plugin = plugin;
        this.activeGames = new HashMap<>();
        this.playerGames = new HashMap<>();
    }

    public void startGame(String arenaName) {
        if (activeGames.containsKey(arenaName)) {
            plugin.getLogger().warning("Game " + arenaName + " is already running!");
            return;
        }

        ArenaData arenaData = plugin.getArenaManager().getArenaData(arenaName);
        if (arenaData == null) {
            plugin.getLogger().warning("Arena " + arenaName + " not found!");
            return;
        }

        List<TeamData> teamDataList = plugin.getArenaManager().getTeamData(arenaName);
        List<GeneratorData> generatorDataList = plugin.getArenaManager().getGeneratorData(arenaName);

        BedWarsGame game = new BedWarsGame(plugin, arenaName, arenaData, teamDataList, generatorDataList);
        activeGames.put(arenaName, game);
    }

    public void joinGame(Player player, String arenaName) {
        BedWarsGame game = activeGames.get(arenaName);
        if (game == null) {
            
            startGame(arenaName);
            game = activeGames.get(arenaName);
        }

        if (game != null) {
            game.addPlayer(player);
            playerGames.put(player.getUniqueId(), arenaName);
        }
    }

    public void joinRandomGame(Player player) {
        List<String> availableArenas = new ArrayList<>();
        try {
            availableArenas = plugin.getDatabaseManager().getArenaNames();
        } catch (SQLException e) {
            plugin.getLogger().severe("Error getting arena names: " + e.getMessage());
        }

        if (availableArenas.isEmpty()) {
            player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "No arenas available!");
            return;
        }

        
        for (String arenaName : availableArenas) {
            BedWarsGame game = activeGames.get(arenaName);
            if (game == null || game.getState() == GameState.WAITING || game.getState() == GameState.STARTING) {
                if (game == null) {
                    startGame(arenaName);
                    game = activeGames.get(arenaName);
                }
                if (game != null && game.getPlayers().size() < game.getArenaData().maxPlayers) {
                    joinGame(player, arenaName);
                    return;
                }
            }
        }

        
        String arenaName = availableArenas.get(0);
        joinGame(player, arenaName);
    }

    public void removePlayer(Player player) {
        String arenaName = playerGames.remove(player.getUniqueId());
        if (arenaName != null) {
            BedWarsGame game = activeGames.get(arenaName);
            if (game != null) {
                game.removePlayer(player);
            }
        }
    }

    public void endGame(String arenaName) {
        BedWarsGame game = activeGames.remove(arenaName);
        if (game != null) {
            
            for (UUID uuid : game.getPlayers()) {
                playerGames.remove(uuid);
            }
        }
    }

    public BedWarsGame getGame(String arenaName) {
        return activeGames.get(arenaName);
    }

    public BedWarsGame getPlayerGame(Player player) {
        String arenaName = playerGames.get(player.getUniqueId());
        return arenaName != null ? activeGames.get(arenaName) : null;
    }

    public boolean isPlayerInGame(Player player) {
        return playerGames.containsKey(player.getUniqueId());
    }
    
    public void forceStartGame(String arenaName) {
        BedWarsGame game = activeGames.get(arenaName);
        if (game == null) {
            plugin.getLogger().warning("Game " + arenaName + " not found!");
            return;
        }
        game.forceStartGame();
    }
    
    public void forceEndGame(String arenaName) {
        BedWarsGame game = activeGames.get(arenaName);
        if (game == null) {
            plugin.getLogger().warning("Game " + arenaName + " not found!");
            return;
        }
        game.forceEndGame();
    }
}
