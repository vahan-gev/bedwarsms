package org.vahangev.bedwarsms;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ShopGUI implements Listener {
    private static final Map<UUID, String> openShops = new HashMap<>();
    private static final Map<UUID, String> openGeneratorShops = new HashMap<>();
    
    public static void openShop(Player player, BedWarsGame game) {
        Inventory shop = Bukkit.createInventory(null, 54, ChatColor.GOLD + "Shop");
        
        
        int slot = 0;
        
        
        addBuyItem(shop, slot++, Material.WHITE_WOOL, 16, Material.IRON_INGOT, 4, "Wool (16x)");
        addBuyItem(shop, slot++, Material.SANDSTONE, 16, Material.IRON_INGOT, 12, "Sandstone (16x)");
        addBuyItem(shop, slot++, Material.END_STONE, 12, Material.IRON_INGOT, 24, "End Stone (12x)");
        addBuyItem(shop, slot++, Material.LADDER, 16, Material.IRON_INGOT, 4, "Ladder (16x)");
        addBuyItem(shop, slot++, Material.OAK_WOOD, 16, Material.GOLD_INGOT, 4, "Oak Wood (16x)");
        addBuyItem(shop, slot++, Material.OBSIDIAN, 4, Material.EMERALD, 4, "Obsidian (4x)");
        
        
        addBuyItem(shop, slot++, Material.IRON_SWORD, 1, Material.GOLD_INGOT, 7, "Iron Sword");
        addBuyItem(shop, slot++, Material.DIAMOND_SWORD, 1, Material.DIAMOND, 3, "Diamond Sword");
        
        
        addBuyItem(shop, slot++, Material.CHAINMAIL_BOOTS, 1, Material.IRON_INGOT, 40, "Chainmail Boots");
        addBuyItem(shop, slot++, Material.CHAINMAIL_LEGGINGS, 1, Material.IRON_INGOT, 40, "Chainmail Leggings");
        addBuyItem(shop, slot++, Material.CHAINMAIL_CHESTPLATE, 1, Material.IRON_INGOT, 40, "Chainmail Chestplate");
        addBuyItem(shop, slot++, Material.CHAINMAIL_HELMET, 1, Material.IRON_INGOT, 40, "Chainmail Helmet");
        addBuyItem(shop, slot++, Material.IRON_BOOTS, 1, Material.GOLD_INGOT, 12, "Iron Boots");
        addBuyItem(shop, slot++, Material.IRON_LEGGINGS, 1, Material.GOLD_INGOT, 12, "Iron Leggings");
        addBuyItem(shop, slot++, Material.IRON_CHESTPLATE, 1, Material.GOLD_INGOT, 12, "Iron Chestplate");
        addBuyItem(shop, slot++, Material.IRON_HELMET, 1, Material.GOLD_INGOT, 12, "Iron Helmet");
        
        
        addBuyItem(shop, slot++, Material.SHEARS, 1, Material.IRON_INGOT, 20, "Shears");
        addBuyItem(shop, slot++, Material.WOODEN_PICKAXE, 1, Material.IRON_INGOT, 10, "Wooden Pickaxe");
        addBuyItem(shop, slot++, Material.IRON_PICKAXE, 1, Material.GOLD_INGOT, 3, "Iron Pickaxe");
        addBuyItem(shop, slot++, Material.DIAMOND_PICKAXE, 1, Material.DIAMOND, 6, "Diamond Pickaxe");
        addBuyItem(shop, slot++, Material.WOODEN_AXE, 1, Material.IRON_INGOT, 10, "Wooden Axe");
        addBuyItem(shop, slot++, Material.IRON_AXE, 1, Material.GOLD_INGOT, 3, "Iron Axe");
        
        
        addBuyItem(shop, slot++, Material.BOW, 1, Material.GOLD_INGOT, 12, "Bow");
        addBuyItem(shop, slot++, Material.ARROW, 8, Material.GOLD_INGOT, 2, "Arrow (8x)");
        addBuyItem(shop, slot++, Material.ARROW, 16, Material.GOLD_INGOT, 4, "Arrow (16x)");
        
        
        addBuyItem(shop, slot++, Material.GOLDEN_APPLE, 1, Material.GOLD_INGOT, 3, "Golden Apple");
        addBuyItem(shop, slot++, Material.TNT, 1, Material.GOLD_INGOT, 4, "TNT");
        addBuyItem(shop, slot++, Material.FIRE_CHARGE, 1, Material.IRON_INGOT, 40, "Fireball");
        addBuyItem(shop, slot++, Material.ENDER_PEARL, 1, Material.EMERALD, 4, "Ender Pearl");
        addBuyItem(shop, slot++, Material.WATER_BUCKET, 1, Material.GOLD_INGOT, 3, "Water Bucket");
        addBuyItem(shop, slot++, Material.CHEST, 1, Material.DIAMOND, 2, "Chest");
        addBuyItem(shop, slot++, Material.LADDER, 4, Material.IRON_INGOT, 4, "Ladder (4x)");
        
        player.openInventory(shop);
        openShops.put(player.getUniqueId(), game.getArenaName());
    }
    
    public static void openGeneratorShop(Player player, BedWarsGame game) {
        Inventory shop = Bukkit.createInventory(null, 54, ChatColor.GOLD + "Generator Upgrades");
        
        
        String teamName = game.getPlayerTeam(player.getUniqueId());
        if (teamName == null) {
            player.sendMessage(ChatColor.RED + "You are not in a team!");
            return;
        }
        
        
        org.bukkit.Location teamSpawn = null;
        List<TeamData> teamDataList = plugin.getArenaManager().getTeamData(game.getArenaName());
        for (TeamData teamData : teamDataList) {
            if (teamData.teamName.equals(teamName)) {
                teamSpawn = teamData.spawnLocation;
                break;
            }
        }
        
        
        java.util.List<Generator> generators = game.getGenerators();
        
        
        
        
        
        Generator teamIronGen = null;
        if (teamSpawn != null) {
            double minDistance = Double.MAX_VALUE;
            for (Generator gen : generators) {
                if (gen.getType() == GeneratorType.IRON) {
                    double distance = gen.getLocation().distance(teamSpawn);
                    if (distance < minDistance) {
                        minDistance = distance;
                        teamIronGen = gen;
                    }
                }
            }
        }
        
        if (teamIronGen == null) {
            player.sendMessage(ChatColor.RED + "No iron generator found for your team!");
            return;
        }
        
        int slot = 0;
        
        
        if (!teamIronGen.spawnsDiamond()) {
            addGeneratorUpgradeItem(shop, slot++, "DIAMOND", 0, Material.DIAMOND, 2, "Add Diamond Spawning", "Your iron generator will also spawn diamonds");
        }
        
        
        if (!teamIronGen.spawnsEmerald()) {
            addGeneratorUpgradeItem(shop, slot++, "EMERALD", 0, Material.EMERALD, 2, "Add Emerald Spawning", "Your iron generator will also spawn emeralds");
        }
        
        player.openInventory(shop);
        openGeneratorShops.put(player.getUniqueId(), game.getArenaName());
    }
    
    private static void addGeneratorUpgradeItem(Inventory shop, int slot, String upgradeType, int targetLevel, 
                                               Material costType, int costAmount, String itemName, String description) {
        ItemStack item = new ItemStack(Material.BEACON, 1);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.GREEN + itemName);
        List<String> lore = new ArrayList<>();
        lore.add("");
        if (description != null) {
            lore.add(ChatColor.GRAY + description);
        }
        if (targetLevel > 0) {
            lore.add(ChatColor.GRAY + "Upgrade to level " + targetLevel);
        }
        lore.add("");
        if (costAmount > 0) {
            lore.add(ChatColor.GRAY + "Cost: " + ChatColor.YELLOW + costAmount + "x " + getMaterialName(costType));
        } else {
            lore.add(ChatColor.GRAY + "Free upgrade");
        }
        lore.add("");
        lore.add(ChatColor.YELLOW + "Click to upgrade!");
        meta.setLore(lore);
        item.setItemMeta(meta);
        shop.setItem(slot, item);
    }
    
    private static void addBuyItem(Inventory shop, int slot, Material itemType, int itemAmount, 
                                   Material costType, int costAmount, String itemName) {
        ItemStack item = new ItemStack(itemType, itemAmount);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.GREEN + itemName);
        List<String> lore = new ArrayList<>();
        lore.add("");
        lore.add(ChatColor.GRAY + "Cost: " + ChatColor.YELLOW + costAmount + "x " + getMaterialName(costType));
        lore.add("");
        lore.add(ChatColor.YELLOW + "Click to purchase!");
        
        meta.setLore(lore);
        item.setItemMeta(meta);
        shop.setItem(slot, item);
    }
    
    private static String getMaterialName(Material material) {
        String name = material.name().toLowerCase().replace("_", " ");
        String[] words = name.split(" ");
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            if (result.length() > 0) result.append(" ");
            result.append(word.substring(0, 1).toUpperCase()).append(word.substring(1));
        }
        return result.toString();
    }
    
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();
        
        
        boolean hasRegularShop = openShops.containsKey(player.getUniqueId());
        boolean hasGeneratorShop = openGeneratorShops.containsKey(player.getUniqueId());
        
        if (!hasRegularShop && !hasGeneratorShop) return;
        
        
        String arenaName = hasRegularShop ? openShops.get(player.getUniqueId()) : openGeneratorShops.get(player.getUniqueId());
        BedWarsGame game = plugin.getGameManager().getGame(arenaName);
        
        if (game == null || game.getState() != GameState.IN_PROGRESS) {
            event.setCancelled(true);
            return;
        }
        
        if (event.getCurrentItem() == null || event.getCurrentItem().getType() == Material.AIR) {
            event.setCancelled(true);
            return;
        }
        
        ItemStack clicked = event.getCurrentItem();
        
        
        if (hasGeneratorShop) {
            event.setCancelled(true);
            if (clicked != null && clicked.getItemMeta() != null && clicked.getItemMeta().hasLore()) {
                List<String> lore = clicked.getItemMeta().getLore();
                boolean canUpgrade = false;
                for (String line : lore) {
                    if (line.contains("Click to upgrade") || ChatColor.stripColor(line).contains("Click to upgrade")) {
                        canUpgrade = true;
                        break;
                    }
                }
                
                if (canUpgrade) {
                    handleGeneratorUpgrade(player, clicked, game);
                }
            }
            return;
        }
        
        
        if (clicked != null && clicked.getItemMeta() != null && clicked.getItemMeta().hasLore()) {
            List<String> lore = clicked.getItemMeta().getLore();
            
            boolean canPurchase = false;
            for (String line : lore) {
                if (line.contains("Click to purchase") || ChatColor.stripColor(line).contains("Click to purchase")) {
                    canPurchase = true;
                    break;
                }
            }
            
            if (canPurchase) {
                event.setCancelled(true);
                handlePurchase(player, clicked, game);
                return;
            }
        }
        
        event.setCancelled(true);
    }
    
    private static void handlePurchase(Player player, ItemStack item, BedWarsGame game) {
        List<String> lore = item.getItemMeta().getLore();
        if (lore == null || lore.size() < 2) {
            plugin.getLogger().warning("Item has no lore or insufficient lore lines");
            return;
        }
        
        String costLine = null;
        for (String line : lore) {
            if (line.contains("Cost:")) {
                costLine = line;
                break;
            }
        }
        
        if (costLine == null) {
            plugin.getLogger().warning("Cost line not found in item lore");
            return;
        }
        
        
        
        String cleanLine = ChatColor.stripColor(costLine);
        plugin.getLogger().fine("Parsing cost line: " + cleanLine);
        
        
        
        String[] parts = cleanLine.split(" ");
        if (parts.length < 3) {
            plugin.getLogger().warning("Cost line format incorrect: " + cleanLine);
            return;
        }
        
        
        int costAmount = 0;
        Material costType = null;
        
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].endsWith("x") || parts[i].endsWith("X")) {
                try {
                    String amountStr = parts[i].replace("x", "").replace("X", "");
                    costAmount = Integer.parseInt(amountStr);
                    
                    
                    StringBuilder materialName = new StringBuilder();
                    for (int j = i + 1; j < parts.length; j++) {
                        if (materialName.length() > 0) materialName.append("_");
                        materialName.append(parts[j]);
                    }
                    
                    String costName = materialName.toString().toUpperCase();
                    try {
                        costType = Material.valueOf(costName);
                    } catch (IllegalArgumentException e) {
                        
                        if (costName.contains("IRON")) costType = Material.IRON_INGOT;
                        else if (costName.contains("GOLD")) costType = Material.GOLD_INGOT;
                        else if (costName.contains("DIAMOND")) costType = Material.DIAMOND;
                        else if (costName.contains("EMERALD")) costType = Material.EMERALD;
                    }
                    break;
                } catch (NumberFormatException e) {
                    plugin.getLogger().warning("Failed to parse cost amount: " + parts[i]);
                    return;
                }
            }
        }
        
        if (costType == null || costAmount == 0) {
            plugin.getLogger().warning("Failed to parse cost - amount: " + costAmount + ", type: " + costType);
            player.sendMessage(ChatColor.RED + "Error parsing shop item cost!");
            return;
        }
        
        
        int playerAmount = 0;
        for (ItemStack invItem : player.getInventory().getContents()) {
            if (invItem != null && invItem.getType() == costType) {
                playerAmount += invItem.getAmount();
            }
        }
        
        if (playerAmount < costAmount) {
            player.sendMessage(ChatColor.RED + "You don't have enough resources! Need " + costAmount + " " + getMaterialName(costType));
            player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            return;
        }
        
        
        int remaining = costAmount;
        for (int i = 0; i < player.getInventory().getSize(); i++) {
            ItemStack invItem = player.getInventory().getItem(i);
            if (invItem != null && invItem.getType() == costType) {
                if (invItem.getAmount() <= remaining) {
                    remaining -= invItem.getAmount();
                    player.getInventory().setItem(i, null);
                    if (remaining <= 0) break;
                } else {
                    invItem.setAmount(invItem.getAmount() - remaining);
                    remaining = 0;
                    break;
                }
            }
        }
        
        
        Material itemType = item.getType();
        int itemAmount = item.getAmount();
        ItemStack purchased = new ItemStack(itemType, itemAmount);
        HashMap<Integer, ItemStack> leftover = player.getInventory().addItem(purchased);
        
        if (!leftover.isEmpty()) {
            
            for (ItemStack leftoverItem : leftover.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), leftoverItem);
            }
        }
        
        player.sendMessage(ChatColor.GREEN + "Purchased " + itemAmount + "x " + item.getItemMeta().getDisplayName().replace(ChatColor.GREEN.toString(), ""));
        
        player.playSound(player.getLocation(), org.bukkit.Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.5f);
        player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_VILLAGER_YES, 0.5f, 1.2f);
    }
    
    private static void handleGeneratorUpgrade(Player player, ItemStack item, BedWarsGame game) {
        List<String> lore = item.getItemMeta().getLore();
        if (lore == null || lore.size() < 2) {
            plugin.getLogger().warning("Generator upgrade item has insufficient lore");
            return;
        }
        
        
        String displayName = ChatColor.stripColor(item.getItemMeta().getDisplayName());
        String upgradeType = null;
        int targetLevel = 0;
        Material costType = null;
        int costAmount = 0;
        
        
        if (displayName.contains("Diamond")) {
            upgradeType = "DIAMOND";
            costType = Material.DIAMOND;
            costAmount = 2;
        } else if (displayName.contains("Emerald")) {
            upgradeType = "EMERALD";
            costType = Material.EMERALD;
            costAmount = 2;
        }
        
        if (upgradeType == null) {
            player.sendMessage(ChatColor.RED + "Error parsing upgrade type!");
            return;
        }
        
        
        if (costAmount > 0) {
            int playerAmount = 0;
            for (ItemStack invItem : player.getInventory().getContents()) {
                if (invItem != null && invItem.getType() == costType) {
                    playerAmount += invItem.getAmount();
                }
            }
            
            if (playerAmount < costAmount) {
                player.sendMessage(ChatColor.RED + "You don't have enough resources! Need " + costAmount + " " + getMaterialName(costType));
                player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
                return;
            }
        }
        
        
        String teamName = game.getPlayerTeam(player.getUniqueId());
        if (teamName == null) {
            player.sendMessage(ChatColor.RED + "You are not in a team!");
            return;
        }
        
        
        org.bukkit.Location teamSpawn = null;
        List<TeamData> teamDataList = plugin.getArenaManager().getTeamData(game.getArenaName());
        for (TeamData teamData : teamDataList) {
            if (teamData.teamName.equals(teamName)) {
                teamSpawn = teamData.spawnLocation;
                break;
            }
        }
        
        
        java.util.List<Generator> generators = game.getGenerators();
        Generator targetGenerator = null;
        
        
        if (teamSpawn != null) {
            double minDistance = Double.MAX_VALUE;
            for (Generator gen : generators) {
                if (gen.getType() == GeneratorType.IRON) {
                    double distance = gen.getLocation().distance(teamSpawn);
                    if (distance < minDistance) {
                        minDistance = distance;
                        targetGenerator = gen;
                    }
                }
            }
        }
        
        if (targetGenerator == null) {
            player.sendMessage(ChatColor.RED + "No iron generator found for your team!");
            player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            return;
        }
        
        
        if (upgradeType.equals("DIAMOND")) {
            
            if (targetGenerator.spawnsDiamond()) {
                player.sendMessage(ChatColor.RED + "Diamond spawning is already enabled!");
                player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
                return;
            }
            
            
            int remaining = costAmount;
            for (int i = 0; i < player.getInventory().getSize(); i++) {
                ItemStack invItem = player.getInventory().getItem(i);
                if (invItem != null && invItem.getType() == costType) {
                    if (invItem.getAmount() <= remaining) {
                        remaining -= invItem.getAmount();
                        player.getInventory().setItem(i, null);
                        if (remaining <= 0) break;
                    } else {
                        invItem.setAmount(invItem.getAmount() - remaining);
                        remaining = 0;
                        break;
                    }
                }
            }
            
            targetGenerator.enableDiamond();
            player.sendMessage(ChatColor.GREEN + "Enabled diamond spawning on your iron generator!");
            game.broadcastMessage(ChatColor.GREEN + player.getName() + " enabled diamond spawning!");
            
        } else if (upgradeType.equals("EMERALD")) {
            
            if (targetGenerator.spawnsEmerald()) {
                player.sendMessage(ChatColor.RED + "Emerald spawning is already enabled!");
                player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
                return;
            }
            
            
            int remaining = costAmount;
            for (int i = 0; i < player.getInventory().getSize(); i++) {
                ItemStack invItem = player.getInventory().getItem(i);
                if (invItem != null && invItem.getType() == costType) {
                    if (invItem.getAmount() <= remaining) {
                        remaining -= invItem.getAmount();
                        player.getInventory().setItem(i, null);
                        if (remaining <= 0) break;
                    } else {
                        invItem.setAmount(invItem.getAmount() - remaining);
                        remaining = 0;
                        break;
                    }
                }
            }
            
            targetGenerator.enableEmerald();
            player.sendMessage(ChatColor.GREEN + "Enabled emerald spawning on your iron generator!");
            game.broadcastMessage(ChatColor.GREEN + player.getName() + " enabled emerald spawning!");
        }
        
        player.playSound(player.getLocation(), org.bukkit.Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.5f);
        player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_VILLAGER_YES, 0.5f, 1.2f);
        
        
        if (openGeneratorShops.containsKey(player.getUniqueId())) {
            
            player.closeInventory();
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (player.isOnline() && game.getState() == GameState.IN_PROGRESS) {
                    openGeneratorShop(player, game);
                }
            }, 2L); 
        }
    }
    
    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (event.getPlayer() instanceof Player) {
            Player player = (Player) event.getPlayer();
            openShops.remove(player.getUniqueId());
            openGeneratorShops.remove(player.getUniqueId());
        }
    }
    
    private static BedWarsMS plugin;
    
    public ShopGUI(BedWarsMS plugin) {
        ShopGUI.plugin = plugin;
    }
}
