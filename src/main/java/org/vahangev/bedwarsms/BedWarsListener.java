package org.vahangev.bedwarsms;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class BedWarsListener implements Listener {
    private final BedWarsMS plugin;
    private final Map<UUID, String> waitingForBedClick;
    private final Map<UUID, GeneratorType> waitingForGeneratorClick;
    private final Map<UUID, String> waitingForVillagerClick; 

    public BedWarsListener(BedWarsMS plugin) {
        this.plugin = plugin;
        this.waitingForBedClick = new HashMap<>();
        this.waitingForGeneratorClick = new HashMap<>();
        this.waitingForVillagerClick = new HashMap<>();
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        BedWarsGame game = plugin.getGameManager().getPlayerGame(player);
        if (game != null) {
            
            player.getActivePotionEffects().clear();
            player.setGameMode(org.bukkit.GameMode.SURVIVAL);
        }
        plugin.getGameManager().removePlayer(player);
    }
    
    
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerJoin(org.bukkit.event.player.PlayerJoinEvent event) {
        
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            Player player = event.getPlayer();
            BedWarsGame game = plugin.getGameManager().getPlayerGame(player);
            if (game != null && game.getState() == GameState.IN_PROGRESS) {
                
                game.updateScoreboardForPlayer(player);
            }
        }, 5L);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onEntityDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        
        Player player = (Player) event.getEntity();
        BedWarsGame game = plugin.getGameManager().getPlayerGame(player);
        
        if (game != null) {
            
            if (game.getState() == GameState.WAITING || game.getState() == GameState.STARTING) {
                event.setCancelled(true);
                return;
            }
            
            
            if (game.getState() == GameState.ENDING && event.getCause() == EntityDamageEvent.DamageCause.ENTITY_EXPLOSION) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        
        Player player = (Player) event.getEntity();
        BedWarsGame game = plugin.getGameManager().getPlayerGame(player);
        
        if (game != null) {
            
            if (game.getState() == GameState.WAITING || game.getState() == GameState.STARTING) {
                event.setCancelled(true);
                if (event.getDamager() instanceof Player) {
                    ((Player) event.getDamager()).sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "You cannot attack players before the game starts!");
                }
                return;
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        BedWarsGame game = plugin.getGameManager().getPlayerGame(player);
        
        if (game != null && game.getState() == GameState.IN_PROGRESS) {
            Player killer = player.getKiller();
            if (killer != null && killer != player) {
                game.playerKill(killer, player);
            }
            
            
            event.setKeepInventory(false);
            event.getDrops().clear();
            
            
            
            game.playerDeath(player);
        }
    }
    
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        BedWarsGame game = plugin.getGameManager().getPlayerGame(player);
        
        
        
        if (game != null && game.getState() == GameState.IN_PROGRESS) {
            String teamName = game.getPlayerTeam(player.getUniqueId());
            if (teamName != null) {
                
                boolean bedBroken = !game.isBedIntact(teamName);
                if (!bedBroken) {
                    
                    List<TeamData> teamDataList = plugin.getArenaManager().getTeamData(game.getArenaName());
                    for (TeamData teamData : teamDataList) {
                        if (teamData.teamName.equals(teamName) && teamData.spawnLocation != null) {
                            event.setRespawnLocation(teamData.spawnLocation);
                            return;
                        }
                    }
                } else {
                    
                    if (game.getArenaData().spectatorLocation != null) {
                        event.setRespawnLocation(game.getArenaData().spectatorLocation);
                    }
                }
            }
        }
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();
        BedWarsGame game = plugin.getGameManager().getPlayerGame(player);

        
        
        String blockType = block.getType().toString();
        if (blockType.contains("BED")) {
            if (game != null && game.getState() == GameState.IN_PROGRESS) {
                
                event.setDropItems(false);
                
                
                String playerTeam = game.getPlayerTeam(player.getUniqueId());
                if (playerTeam != null) {
                    List<TeamData> teamDataList = plugin.getArenaManager().getTeamData(game.getArenaName());
                    if (teamDataList != null) {
                        for (TeamData teamData : teamDataList) {
                            if (teamData.teamName.equals(playerTeam) && teamData.bedLocation != null) {
                                Location bedLoc = teamData.bedLocation;
                                
                                if ((bedLoc.getBlockX() == block.getX() && bedLoc.getBlockY() == block.getY() && bedLoc.getBlockZ() == block.getZ()) ||
                                    (Math.abs(bedLoc.getBlockX() - block.getX()) <= 1 && bedLoc.getBlockY() == block.getY() && Math.abs(bedLoc.getBlockZ() - block.getZ()) <= 1)) {
                                    event.setCancelled(true);
                                    player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "You cannot break your own bed!");
                                    return;
                                }
                            }
                        }
                    }
                }
                
                
                Location bedLoc = block.getLocation();
                String breakerTeam = game.getPlayerTeam(player.getUniqueId());
                if (breakerTeam != null) {
                    List<TeamData> teamDataList = plugin.getArenaManager().getTeamData(game.getArenaName());
                    if (teamDataList != null) {
                        for (TeamData teamData : teamDataList) {
                            if (teamData.teamName.equals(breakerTeam) && teamData.bedLocation != null) {
                                Location teamBedLoc = teamData.bedLocation;
                                
                                if ((teamBedLoc.getBlockX() == block.getX() && teamBedLoc.getBlockY() == block.getY() && teamBedLoc.getBlockZ() == block.getZ()) ||
                                    (Math.abs(teamBedLoc.getBlockX() - block.getX()) <= 1 && teamBedLoc.getBlockY() == block.getY() && Math.abs(teamBedLoc.getBlockZ() - block.getZ()) <= 1)) {
                                    event.setCancelled(true);
                                    player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "You cannot break your own bed!");
                                    return;
                                }
                            }
                        }
                    }
                }
                
                
                event.setCancelled(true);
                
                
                game.breakBed(bedLoc, player);
            } else if (game == null || game.getState() != GameState.IN_PROGRESS) {
                event.setCancelled(true);
                event.setDropItems(false);
                player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "You can only break beds during the game!");
            }
        }

        
        if (game != null && game.getState() == GameState.IN_PROGRESS) {
            
            if (!game.isPlayerPlacedBlock(block.getLocation())) {
                
                event.setCancelled(true);
                return;
            }
            
            game.removePlayerPlacedBlock(block.getLocation());
        } else if (game != null) {
            
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onBlockDropItem(org.bukkit.event.block.BlockDropItemEvent event) {
        
        if (event.getBlockState().getType().toString().contains("BED")) {
            BedWarsGame game = plugin.getGameManager().getPlayerGame(event.getPlayer());
            if (game != null && game.getState() == GameState.IN_PROGRESS) {
                
                event.getItems().removeIf(item -> {
                    String itemType = item.getItemStack().getType().toString();
                    return itemType.contains("BED");
                });
            }
        }
    }
    
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onEntityPickupItem(org.bukkit.event.entity.EntityPickupItemEvent event) {
        
        if (event.getEntity() instanceof Player) {
            Player player = (Player) event.getEntity();
            BedWarsGame game = plugin.getGameManager().getPlayerGame(player);
            if (game != null && game.getState() == GameState.IN_PROGRESS) {
                String itemType = event.getItem().getItemStack().getType().toString();
                if (itemType.contains("BED")) {
                    event.setCancelled(true);
                    
                    event.getItem().remove();
                }
            }
        }
    }
    
    @EventHandler(priority = EventPriority.HIGHEST)
    @SuppressWarnings("deprecation")
    public void onPlayerPickupItem(org.bukkit.event.player.PlayerPickupItemEvent event) {
        
        Player player = event.getPlayer();
        BedWarsGame game = plugin.getGameManager().getPlayerGame(player);
        if (game != null && game.getState() == GameState.IN_PROGRESS) {
            String itemType = event.getItem().getItemStack().getType().toString();
            if (itemType.contains("BED")) {
                event.setCancelled(true);
                
                event.getItem().remove();
            }
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        BedWarsGame game = plugin.getGameManager().getPlayerGame(player);

        if (game != null) {
            if (game.getState() != GameState.IN_PROGRESS) {
                event.setCancelled(true);
                return;
            }
            
            game.addPlayerPlacedBlock(event.getBlockPlaced().getLocation());
        }
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        
        
        if (waitingForBedClick.containsKey(player.getUniqueId())) {
            if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
                Block block = event.getClickedBlock();
                if (block != null && (block.getType().toString().contains("BED"))) {
                    String teamName = waitingForBedClick.remove(player.getUniqueId());
                    plugin.getArenaManager().setBed(player, block.getLocation(), teamName);
                    event.setCancelled(true);
                }
            }
            return;
        }

        
        if (waitingForGeneratorClick.containsKey(player.getUniqueId())) {
            if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
                Block block = event.getClickedBlock();
                if (block != null) {
                    GeneratorType type = waitingForGeneratorClick.remove(player.getUniqueId());
                    plugin.getArenaManager().setGenerator(player, block.getLocation(), type);
                    event.setCancelled(true);
                }
            }
            return;
        }

        
        if (waitingForVillagerClick.containsKey(player.getUniqueId())) {
            if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
                Block block = event.getClickedBlock();
                if (block != null) {
                    String villagerType = waitingForVillagerClick.remove(player.getUniqueId());
                    plugin.getArenaManager().setVillager(player, block.getLocation().add(0, 1, 0), villagerType); 
                    event.setCancelled(true);
                }
            }
            return;
        }
    }

    @EventHandler
    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        BedWarsGame game = plugin.getGameManager().getPlayerGame(player);
        
        
        if (event.getRightClicked() instanceof Villager && game != null && game.getState() == GameState.IN_PROGRESS) {
            Villager villager = (Villager) event.getRightClicked();
            
            if (villager.getCustomName() != null) {
                String customName = villager.getCustomName();
                if (customName.equals(ChatColor.GREEN + "Shop")) {
                    event.setCancelled(true);
                    
                    ShopGUI.openShop(player, game);
                } else if (customName.equals(ChatColor.AQUA + "Generator Upgrades")) {
                    event.setCancelled(true);
                    
                    ShopGUI.openGeneratorShop(player, game);
                }
            }
        }
    }

    public void setWaitingForBedClick(Player player, String teamName) {
        waitingForBedClick.put(player.getUniqueId(), teamName);
    }

    public void setWaitingForGeneratorClick(Player player, GeneratorType type) {
        waitingForGeneratorClick.put(player.getUniqueId(), type);
    }

    public void setWaitingForVillagerClick(Player player, String villagerType) {
        waitingForVillagerClick.put(player.getUniqueId(), villagerType);
    }
}
