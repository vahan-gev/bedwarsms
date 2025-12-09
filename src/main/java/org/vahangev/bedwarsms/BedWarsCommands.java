package org.vahangev.bedwarsms;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class BedWarsCommands implements CommandExecutor {
    private final BedWarsMS plugin;

    public BedWarsCommands(BedWarsMS plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("bedwars") || command.getName().equalsIgnoreCase("bw")) {
            if (!(sender instanceof Player)) {
                sender.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "This command can only be used by players!");
                return true;
            }

            Player player = (Player) sender;

            if (args.length == 0) {
                player.sendMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "BED WARS");
                player.sendMessage("");
                player.sendMessage(ChatColor.AQUA + "  /bw " + ChatColor.YELLOW + "join " + ChatColor.GRAY + "<arena>" + ChatColor.WHITE + " - Join a specific arena");
                player.sendMessage(ChatColor.AQUA + "  /bw " + ChatColor.YELLOW + "random" + ChatColor.WHITE + " - Join a random game");
                player.sendMessage(ChatColor.AQUA + "  /bw " + ChatColor.YELLOW + "leave" + ChatColor.WHITE + " - Leave current game");
                return true;
            }

            if (args[0].equalsIgnoreCase("join")) {
                if (args.length < 2) {
                    player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "Usage: /bw join <arena>");
                    return true;
                }

                String arenaName = args[1];
                plugin.getGameManager().joinGame(player, arenaName);
                return true;
            }

            if (args[0].equalsIgnoreCase("random")) {
                plugin.getGameManager().joinRandomGame(player);
                return true;
            }

            if (args[0].equalsIgnoreCase("leave")) {
                BedWarsGame game = plugin.getGameManager().getPlayerGame(player);
                if (game == null) {
                    player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "You are not in a game!");
                    return true;
                }
                
                
                plugin.getGameManager().removePlayer(player);
                
                
                player.setScoreboard(Bukkit.getScoreboardManager().getNewScoreboard());
                
                
                
                org.bukkit.World defaultWorld = Bukkit.getServer().getWorlds().get(0);
                if (defaultWorld != null) {
                    player.teleport(defaultWorld.getSpawnLocation());
                }
                
                player.sendMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "You left the game!");
                return true;
            }

            return false;
        }

        if (command.getName().equalsIgnoreCase("bedwarsadmin") || command.getName().equalsIgnoreCase("bwa")) {
            
            if (!(sender instanceof org.bukkit.command.ConsoleCommandSender) && !sender.isOp() && !sender.hasPermission("gevorgyanbedwars.admin")) {
                sender.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "You don't have permission!");
                return true;
            }

            if (!(sender instanceof Player)) {
                sender.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "This command can only be used by players!");
                return true;
            }

            Player player = (Player) sender;

            if (args.length == 0) {
                player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "BED WARS ADMIN");
                player.sendMessage("");
                player.sendMessage(ChatColor.AQUA + "  /bwa " + ChatColor.YELLOW + "create " + ChatColor.GRAY + "<name> <teams> <players_per_team>" + ChatColor.WHITE + " - Create arena");
                player.sendMessage(ChatColor.AQUA + "  /bwa " + ChatColor.YELLOW + "delete " + ChatColor.GRAY + "<name>" + ChatColor.WHITE + " - Delete arena");
                player.sendMessage(ChatColor.AQUA + "  /bwa " + ChatColor.YELLOW + "setlobby" + ChatColor.WHITE + " - Set lobby location");
                player.sendMessage(ChatColor.AQUA + "  /bwa " + ChatColor.YELLOW + "setspectator" + ChatColor.WHITE + " - Set spectator location");
                player.sendMessage(ChatColor.AQUA + "  /bwa " + ChatColor.YELLOW + "setbed " + ChatColor.GRAY + "<team>" + ChatColor.WHITE + " - Right-click a bed");
                player.sendMessage(ChatColor.AQUA + "  /bwa " + ChatColor.YELLOW + "setspawn " + ChatColor.GRAY + "<team>" + ChatColor.WHITE + " - Set team spawn");
                player.sendMessage(ChatColor.AQUA + "  /bwa " + ChatColor.YELLOW + "setgenerator " + ChatColor.GRAY + "<type>" + ChatColor.WHITE + " - Right-click block (IRON/DIAMOND/EMERALD)");
                player.sendMessage(ChatColor.AQUA + "  /bwa " + ChatColor.YELLOW + "setvillager " + ChatColor.GRAY + "<SHOP|GENERATOR>" + ChatColor.WHITE + " - Right-click block to place villager");
                player.sendMessage(ChatColor.AQUA + "  /bwa " + ChatColor.YELLOW + "createtemplate " + ChatColor.GRAY + "<arena>" + ChatColor.WHITE + " - Create template for world restoration");
                player.sendMessage(ChatColor.AQUA + "  /bwa " + ChatColor.YELLOW + "finish" + ChatColor.WHITE + " - Finish setup");
                player.sendMessage(ChatColor.AQUA + "  /bwa " + ChatColor.YELLOW + "list" + ChatColor.WHITE + " - List all arenas");
                player.sendMessage(ChatColor.GRAY + "  /bwa " + ChatColor.YELLOW + "forcestart " + ChatColor.GRAY + "<arena>" + ChatColor.WHITE + " - Force start game (dev/test)");
                player.sendMessage(ChatColor.GRAY + "  /bwa " + ChatColor.YELLOW + "forceend " + ChatColor.GRAY + "<arena>" + ChatColor.WHITE + " - Force end game (dev/test)");
                return true;
            }

            if (args[0].equalsIgnoreCase("create")) {
                if (args.length < 4) {
                    player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "Usage: /bwa create <name> <teams> <players_per_team>");
                    return true;
                }

                String arenaName = args[1];
                int teams = Integer.parseInt(args[2]);
                int playersPerTeam = Integer.parseInt(args[3]);

                plugin.getArenaManager().startSetup(player, arenaName, teams, playersPerTeam);
                return true;
            }

            if (args[0].equalsIgnoreCase("delete")) {
                if (args.length < 2) {
                    player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "Usage: /bwa delete <name>");
                    return true;
                }

                String arenaName = args[1];
                try {
                    plugin.getDatabaseManager().deleteArena(arenaName);
                    player.sendMessage(ChatColor.GREEN + "" + ChatColor.BOLD + "Arena " + ChatColor.WHITE + arenaName + ChatColor.YELLOW + "" + ChatColor.BOLD + " deleted!");
                } catch (Exception e) {
                    player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "Error: " + e.getMessage());
                }
                return true;
            }

            if (args[0].equalsIgnoreCase("setlobby")) {
                plugin.getArenaManager().setLobby(player);
                return true;
            }

            if (args[0].equalsIgnoreCase("setspectator")) {
                plugin.getArenaManager().setSpectator(player);
                return true;
            }

            if (args[0].equalsIgnoreCase("setbed")) {
                if (args.length < 2) {
                    player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "Usage: /bwa setbed <team>");
                    player.sendMessage(ChatColor.YELLOW + "" + ChatColor.ITALIC + "Then right-click a bed block");
                    return true;
                }

                String teamName = args[1].toUpperCase();
                plugin.getBedWarsListener().setWaitingForBedClick(player, teamName);
                player.sendMessage(ChatColor.GOLD + "" + ChatColor.YELLOW + "Right-click a bed block to set it for team " + ChatColor.AQUA + "" + ChatColor.BOLD + teamName);
                return true;
            }

            if (args[0].equalsIgnoreCase("setspawn")) {
                if (args.length < 2) {
                    player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "Usage: /bwa setspawn <team>");
                    return true;
                }

                String teamName = args[1].toUpperCase();
                plugin.getArenaManager().setSpawn(player, teamName);
                return true;
            }

            if (args[0].equalsIgnoreCase("setgenerator")) {
                if (args.length < 2) {
                    player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "Usage: /bwa setgenerator <IRON|DIAMOND|EMERALD>");
                    player.sendMessage(ChatColor.YELLOW + "" + ChatColor.ITALIC + "Then right-click a block");
                    return true;
                }

                try {
                    GeneratorType type = GeneratorType.valueOf(args[1].toUpperCase());
                    plugin.getBedWarsListener().setWaitingForGeneratorClick(player, type);
                    player.sendMessage(ChatColor.GOLD + "" + ChatColor.YELLOW + "Right-click a block to set " + ChatColor.AQUA + "" + ChatColor.BOLD + type.name() + ChatColor.YELLOW + " generator");
                } catch (IllegalArgumentException e) {
                    player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "Invalid generator type! Use: " + ChatColor.YELLOW + "IRON, DIAMOND, or EMERALD");
                }
                return true;
            }

            if (args[0].equalsIgnoreCase("setvillager")) {
                if (args.length < 2) {
                    player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "Usage: /bwa setvillager <SHOP|GENERATOR>");
                    player.sendMessage(ChatColor.AQUA + "  " + ChatColor.YELLOW + "SHOP" + ChatColor.WHITE + " - Regular item shop");
                    player.sendMessage(ChatColor.AQUA + "  " + ChatColor.YELLOW + "GENERATOR" + ChatColor.WHITE + " - Generator upgrade shop");
                    player.sendMessage(ChatColor.YELLOW + "" + ChatColor.ITALIC + "Then right-click a block to place the villager");
                    return true;
                }
                
                String villagerType = args[1].toUpperCase();
                if (!villagerType.equals("SHOP") && !villagerType.equals("GENERATOR")) {
                    player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "Invalid villager type! Use: " + ChatColor.YELLOW + "SHOP or GENERATOR");
                    return true;
                }
                
                plugin.getBedWarsListener().setWaitingForVillagerClick(player, villagerType);
                player.sendMessage(ChatColor.GOLD + "" + ChatColor.YELLOW + "Right-click a block to place a " + ChatColor.AQUA + "" + ChatColor.BOLD + villagerType + ChatColor.YELLOW + " villager");
                return true;
            }

            if (args[0].equalsIgnoreCase("createtemplate")) {
                if (args.length < 2) {
                    player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "Usage: /bwa createtemplate <arena>");
                    return true;
                }
                String arenaName = args[1];
                plugin.getWorldRestorer().createTemplateWorld(arenaName);
                player.sendMessage(ChatColor.GREEN + "" + ChatColor.BOLD + "Template world created for " + ChatColor.WHITE + arenaName + ChatColor.GREEN + "!");
                return true;
            }

            if (args[0].equalsIgnoreCase("finish")) {
                plugin.getArenaManager().finishSetup(player);
                return true;
            }

            if (args[0].equalsIgnoreCase("list")) {
                try {
                    java.util.List<String> arenas = plugin.getDatabaseManager().getArenaNames();
                    player.sendMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "    " + ChatColor.YELLOW + "" + ChatColor.BOLD + "ARENAS" + ChatColor.GOLD + "" + ChatColor.BOLD + "    ");
                    if (arenas.isEmpty()) {
                        player.sendMessage(ChatColor.GRAY + "" + ChatColor.ITALIC + "  No arenas found");
                    } else {
                        for (String arena : arenas) {
                            player.sendMessage(ChatColor.AQUA + "  • " + ChatColor.YELLOW + arena);
                        }
                    }
                } catch (Exception e) {
                    player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "Error: " + e.getMessage());
                }
                return true;
            }

            if (args[0].equalsIgnoreCase("forcestart")) {
                if (args.length < 2) {
                    player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "Usage: /bwa forcestart <arena>");
                    player.sendMessage(ChatColor.GRAY + "" + ChatColor.ITALIC + "Forcefully starts the game even with 1 player (dev/test)");
                    return true;
                }
                
                String arenaName = args[1];
                BedWarsGame game = plugin.getGameManager().getGame(arenaName);
                if (game == null) {
                    player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "Game " + ChatColor.YELLOW + arenaName + ChatColor.WHITE + " not found!");
                    player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "Make sure at least one player has joined.");
                    return true;
                }
                
                plugin.getGameManager().forceStartGame(arenaName);
                player.sendMessage(ChatColor.GREEN + "" + ChatColor.BOLD + "Game " + ChatColor.WHITE + arenaName + ChatColor.YELLOW + "" + ChatColor.BOLD + " forcefully started!");
                return true;
            }

            if (args[0].equalsIgnoreCase("forceend")) {
                if (args.length < 2) {
                    player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "Usage: /bwa forceend <arena>");
                    player.sendMessage(ChatColor.GRAY + "" + ChatColor.ITALIC + "Forcefully ends the game (dev/test)");
                    return true;
                }
                
                String arenaName = args[1];
                BedWarsGame game = plugin.getGameManager().getGame(arenaName);
                if (game == null) {
                    player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "Game " + ChatColor.YELLOW + arenaName + ChatColor.WHITE + " not found!");
                    return true;
                }
                
                plugin.getGameManager().forceEndGame(arenaName);
                player.sendMessage(ChatColor.GREEN + "" + ChatColor.BOLD + "Game " + ChatColor.WHITE + arenaName + ChatColor.YELLOW + "" + ChatColor.BOLD + " forcefully ended!");
                return true;
            }

            return false;
        }

        return false;
    }
}
