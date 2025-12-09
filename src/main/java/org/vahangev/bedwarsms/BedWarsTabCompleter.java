package org.vahangev.bedwarsms;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class BedWarsTabCompleter implements TabCompleter {
    private final BedWarsMS plugin;

    public BedWarsTabCompleter(BedWarsMS plugin) {
        this.plugin = plugin;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        String cmdName = command.getName().toLowerCase();
        
        boolean isOp = sender.isOp();
        
        if (cmdName.equals("bedwars") || cmdName.equals("bw") || cmdName.equals("bedwar")) {
            if (!isOp && !sender.hasPermission("gevorgyanbedwars.play")) {
                return new ArrayList<>();
            }
            
            if (args.length == 1) {
                List<String> completions = Arrays.asList("join", "random", "leave").stream()
                        .filter(s -> s.toLowerCase().startsWith(args[0].toLowerCase()))
                        .collect(Collectors.toList());
                return completions;
            } else if (args.length == 2 && args[0].equalsIgnoreCase("join")) {
                
                try {
                    return plugin.getDatabaseManager().getArenaNames().stream()
                            .filter(name -> name.toLowerCase().startsWith(args[1].toLowerCase()))
                            .collect(Collectors.toList());
                } catch (Exception e) {
                    return new ArrayList<>();
                }
            }
        } else if (cmdName.equals("bedwarsadmin") || cmdName.equals("bwa") || cmdName.equals("bwadmin")) {
            if (!isOp && !sender.hasPermission("gevorgyanbedwars.admin")) {
                return new ArrayList<>();
            }
            
            if (args.length == 1) {
                List<String> completions = Arrays.asList("create", "delete", "setlobby", "setspectator", 
                        "setbed", "setspawn", "setgenerator", "setvillager", "createtemplate", 
                        "finish", "list", "forcestart", "forceend").stream()
                        .filter(s -> s.toLowerCase().startsWith(args[0].toLowerCase()))
                        .collect(Collectors.toList());
                return completions;
            } else if (args.length == 2) {
                if (args[0].equalsIgnoreCase("delete") || args[0].equalsIgnoreCase("forcestart") 
                        || args[0].equalsIgnoreCase("forceend") || args[0].equalsIgnoreCase("createtemplate")) {
                    try {
                        return plugin.getDatabaseManager().getArenaNames().stream()
                                .filter(name -> name.toLowerCase().startsWith(args[1].toLowerCase()))
                                .collect(Collectors.toList());
                    } catch (Exception e) {
                        return new ArrayList<>();
                    }
                } else if (args[0].equalsIgnoreCase("setbed") || args[0].equalsIgnoreCase("setspawn")) {
                    return Arrays.asList("RED", "BLUE", "GREEN", "YELLOW", "AQUA", "WHITE", "GRAY", "PINK").stream()
                            .filter(s -> s.toLowerCase().startsWith(args[1].toLowerCase()))
                            .collect(Collectors.toList());
                } else if (args[0].equalsIgnoreCase("setgenerator")) {
                    return Arrays.asList("IRON", "DIAMOND", "EMERALD").stream()
                            .filter(s -> s.toLowerCase().startsWith(args[1].toLowerCase()))
                            .collect(Collectors.toList());
                } else if (args[0].equalsIgnoreCase("setvillager")) {
                    return Arrays.asList("SHOP", "GENERATOR").stream()
                            .filter(s -> s.toLowerCase().startsWith(args[1].toLowerCase()))
                            .collect(Collectors.toList());
                }
            }
        }
        
        return new ArrayList<>();
    }
}
