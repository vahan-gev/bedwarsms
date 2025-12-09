package org.vahangev.bedwarsms;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.UUID;

public class BedWarsMS extends JavaPlugin {
    private DatabaseManager databaseManager;
    private ArenaManager arenaManager;
    private GameManager gameManager;
    private BedWarsListener listener;
    private WorldRestorer worldRestorer;
    private ShopGUI shopGUI;

    @Override
    public void onEnable() {
        databaseManager = new DatabaseManager(this);
        arenaManager = new ArenaManager(this, databaseManager);
        gameManager = new GameManager(this);
        listener = new BedWarsListener(this);
        worldRestorer = new WorldRestorer(this);
        shopGUI = new ShopGUI(this);

        BedWarsCommands commandExecutor = new BedWarsCommands(this);
        BedWarsTabCompleter tabCompleter = new BedWarsTabCompleter(this);
        getCommand("bedwars").setExecutor(commandExecutor);
        getCommand("bedwars").setTabCompleter(tabCompleter);
        getCommand("bedwarsadmin").setExecutor(commandExecutor);
        getCommand("bedwarsadmin").setTabCompleter(tabCompleter);
        getServer().getPluginManager().registerEvents(listener, this);
        getServer().getPluginManager().registerEvents(shopGUI, this);
        
        
        hookScoreboardPlugin();

        getLogger().info("BedWarsMS plugin enabled!");
    }

    @Override
    public void onDisable() {
        if (databaseManager != null) {
            databaseManager.close();
        }
        getLogger().info("BedWarsMS plugin disabled!");
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public ArenaManager getArenaManager() {
        return arenaManager;
    }

    public GameManager getGameManager() {
        return gameManager;
    }

    public BedWarsListener getBedWarsListener() {
        return listener;
    }

    public void giveCoins(Player player, int amount) {
        try {
            
            org.bukkit.plugin.Plugin coinsPlugin = Bukkit.getPluginManager().getPlugin("GevorgyanCoins");
            if (coinsPlugin != null && coinsPlugin.isEnabled()) {
                
                java.lang.reflect.Method getDatabase = coinsPlugin.getClass().getMethod("getDatabase");
                Object database = getDatabase.invoke(coinsPlugin);
                
                
                java.lang.reflect.Method addCoins = database.getClass().getMethod("addCoins", UUID.class, int.class);
                boolean success = (Boolean) addCoins.invoke(database, player.getUniqueId(), amount);
                
                if (success) {
                    player.sendMessage("§6+" + amount + " coins!");
                } else {
                    getLogger().warning("Failed to add coins to " + player.getName());
                }
            } else {
                
                getLogger().fine("GevorgyanCoins plugin not found - coins not awarded");
            }
        } catch (Exception e) {
            getLogger().warning("Failed to give coins: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void endGame(String arenaName) {
        gameManager.endGame(arenaName);
    }

    public WorldRestorer getWorldRestorer() {
        return worldRestorer;
    }

    public void restoreArenaWorld(String arenaName) {
        worldRestorer.restoreArenaWorld(arenaName);
    }
    
    
    public BedWarsGame getGame(Player player) {
        return gameManager.getPlayerGame(player);
    }
    
    private void hookScoreboardPlugin() {
        
        
        getServer().getScheduler().runTaskTimer(this, () -> {
            
            
            for (org.bukkit.entity.Player player : Bukkit.getOnlinePlayers()) {
                BedWarsGame game = gameManager.getPlayerGame(player);
                if (game != null && game.getState() == GameState.IN_PROGRESS) {
                    
                    game.updateScoreboardForPlayer(player);
                }
            }
        }, 21L, 20L); 
    }
}
