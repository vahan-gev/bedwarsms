# Bed Wars Plugin

A full-featured Bed Wars minigame plugin for Minecraft Spigot servers.

## Features

- **Team-based gameplay** - Configurable number of teams and players per team
- **Generator system** - Iron, Diamond, and Emerald generators with upgradeable levels (can be upgraded during game)
- **Bed protection** - Break enemy beds to prevent respawning
- **Custom Shop GUI** - Hypixel-style shop interface with direct click-to-buy items
- **Generator Upgrade Shop** - Separate shop villager for upgrading generators (Iron, Diamond, Emerald)
- **Coin integration** - Rewards for kills (10 coins), bed breaks (100 coins), and wins (1000 coins)
- **Admin setup system** - Easy arena creation with interactive setup
- **Multiple arenas** - Support for multiple Bed Wars arenas
- **Game states** - Waiting, Starting (countdown), In Progress, Ending
- **World restoration** - Automatic world reset after each game
- **Real-time scoreboard** - Shows team status, bed status, and player stats (updates every tick, no conflicts with main scoreboard)
- **Visual indicators** - Title messages and broadcasts for bed breaking
- **PvP protection** - Players cannot attack each other during waiting/starting phases
- **Inventory management** - Automatic inventory clearing on join and respawn
- **Death system** - Death messages with killer information and delayed respawn (3 seconds spectator mode)
- **Victory celebration** - Simple title/subtitle messages like duels plugin, with fireworks and sounds
- **Shop sounds** - Purchase confirmation sounds when buying items
- **Development tools** - Force start/end commands for testing

## Commands

### Player Commands

- `/bedwars join <arena>` - Join a specific arena
- `/bedwars random` - Join a random available game
- `/bedwars leave` - Leave your current game
- `/bedwars` - Show help menu

**Aliases:** `/bw`

### Admin Commands

- `/bedwarsadmin create <name> <teams> <players_per_team>` - Create a new arena
- `/bedwarsadmin delete <name>` - Delete an arena
- `/bedwarsadmin setlobby` - Set the lobby location (stand where you want it)
- `/bedwarsadmin setspectator` - Set the spectator location
- `/bedwarsadmin setbed <team>` - Right-click a bed block to set it for a team
- `/bedwarsadmin setspawn <team>` - Set the spawn location for a team (stand where you want it)
- `/bedwarsadmin setgenerator <IRON|DIAMOND|EMERALD>` - Right-click a block to set a generator
- `/bedwarsadmin setvillager` - Right-click a block to place a shop villager
- `/bedwarsadmin createtemplate <arena>` - Create template world for restoration (IMPORTANT!)
- `/bedwarsadmin finish` - Finish arena setup (automatically creates template world)
- `/bedwarsadmin list` - List all arenas
- `/bedwarsadmin forcestart <arena>` - Force start game even with 1 player (dev/test)
- `/bedwarsadmin forceend <arena>` - Force end game immediately (dev/test)

**Aliases:** `/bwa`, `/bwadmin`

**Permission:** `gevorgyanbedwars.admin`

## Complete Arena Setup Guide

### Step 1: Create the Arena

1. Go to the world where you want to create the arena
2. Run: `/bwa create <arena_name> <teams> <players_per_team>`
   - Example: `/bwa create testarena 4 2` (creates arena with 4 teams, 2 players per team)
   - Available team colors: RED, BLUE, GREEN, YELLOW, AQUA, WHITE, PINK, GRAY
   - Maximum 8 teams supported

### Step 2: Set Lobby Location

1. Stand where you want players to wait before the game starts
2. Run: `/bwa setlobby`
3. Players will be teleported here when they join

### Step 3: Set Spectator Location

1. Stand where eliminated players should be teleported
2. Run: `/bwa setspectator`
3. Players whose beds are broken will be teleported here when they die

### Step 4: Set Team Beds

For each team, you need to set their bed location:

1. Run: `/bwa setbed <TEAM_NAME>`
   - Example: `/bwa setbed RED`
   - Available teams: RED, BLUE, GREEN, YELLOW, AQUA, WHITE, PINK, GRAY
2. Right-click on the bed block you want to assign to that team
   - **Important:** Right-click the actual bed block (any color bed works)
   - The system will detect both bed blocks automatically
3. Repeat for all teams

**Tips:**
- Place beds in protected areas (surrounded by blocks)
- Make sure beds are easily accessible to their team
- Beds should be far enough apart to prevent immediate rushing

### Step 5: Set Team Spawns

For each team, set where they spawn at the start of the game:

1. Stand at the location where you want the team to spawn
2. Run: `/bwa setspawn <TEAM_NAME>`
   - Example: `/bwa setspawn RED`
3. Repeat for all teams

**Tips:**
- Spawns should be near the team's bed
- Ensure equal distance between all team spawns
- Place spawns on safe platforms (no fall damage)

### Step 6: Set Generators

Set up resource generators around the map:

1. **Iron Generators** (spawn iron ingots every 1 second):
   - Run: `/bwa setgenerator IRON`
   - Right-click a block where you want the generator
   - Usually placed near each team's base
   - Repeat for multiple iron generators per team

2. **Diamond Generators** (spawn diamonds every 30 seconds at level 1):
   - Run: `/bwa setgenerator DIAMOND`
   - Right-click a block where you want the generator
   - Usually placed in the middle of the map or at strategic locations
   - Can place multiple diamond generators

3. **Emerald Generators** (spawn emeralds every 60 seconds at level 1):
   - Run: `/bwa setgenerator EMERALD`
   - Right-click a block where you want the generator
   - Usually placed at the center or hard-to-reach locations
   - Can place multiple emerald generators

**Generator Levels:**
- **Level 1:** Base speed (Diamond: 30s, Emerald: 60s)
- **Level 2:** Faster (Diamond: 20s, Emerald: 40s)
- **Level 3:** Fastest (Diamond: 10s, Emerald: 20s)

**Upgrading Generators:**
- Generators start at level 1
- During the game, players can upgrade generators using the Generator Upgrade Shop
- Right-click a "Generator Upgrades" villager (aqua colored) to open the upgrade shop
- Purchase upgrades with resources (Iron Ingots, Diamonds, or Emeralds)
- Upgrades apply instantly and affect generator spawn rates
- Upgrade messages are broadcast to your team

**Tips:**
- Place iron generators near each team base (for basic resources)
- Put diamond generators in neutral/middle areas (for mid-tier items)
- Place emerald generators at center or strategic points (for powerful items)

### Step 7: Set Villager Shops

Add shop villagers where players can buy items or upgrade generators:

1. **For Regular Shop (Item Shop):**
   - Run: `/bwa setvillager SHOP`
   - Right-click a block where you want the villager
   - Villager will spawn on top of the block with green "Shop" name
   - Contains all purchasable items: Blocks, Melee weapons, Armor, Tools, Ranged weapons, Utilities
   - Click any item to purchase if you have enough resources
   - Purchase sounds play when buying items

2. **For Generator Upgrade Shop:**
   - Run: `/bwa setvillager GENERATOR`
   - Right-click a block where you want the villager
   - Villager will spawn on top of the block with aqua "Generator Upgrades" name
   - Contains generator upgrade options:
     - Iron Generator II (4 Iron Ingots) and III (8 Iron Ingots)
     - Diamond Generator II (2 Diamonds) and III (4 Diamonds)
     - Emerald Generator II (2 Emeralds) and III (4 Emeralds)
   - Upgrades generators instantly when purchased
   - Broadcasts upgrade message to your team

3. Repeat for multiple shop locations (you can place as many of each type as you want)

**Shop Features:**
- **Simple Inventory UI** - Click any item in the shop to purchase it
- **All Items Visible** - All purchasable items in one inventory
- **Resource-based** - Players pay with Iron Ingots, Gold Ingots, Diamonds, or Emeralds
- **Automatic** - Items are automatically added to inventory or dropped if full
- **Easy to Use** - Just click the item you want - if you have enough resources, it's yours!
- **Purchase Sounds** - Plays confirmation sounds when buying items

**Tips:**
- Place regular shop villagers near team spawns for easy access
- Place generator upgrade shops at strategic locations (near generators or team bases)
- Can place villagers at middle/center for shared shops
- You choose which type of villager spawns at each location
- Villagers are invulnerable, silent, and don't move
- Players right-click villagers to open the appropriate shop GUI

**Note:** Villagers are automatically spawned at game start and removed at game end. Each villager location stores its type (SHOP or GENERATOR), so you have full control over which type spawns where.

### Step 8: Finish Setup

1. Run: `/bwa finish`
2. **Template world is automatically created!** - The plugin will create a backup copy of the world (`<world_name>_template`)
3. Your arena is now ready to use!
4. Players can now join with `/bw join <arena_name>`

**Note:** The template world is created automatically when you finish setup. This template is used to restore the world after each game. Make sure your arena is in its "clean" state (all blocks placed, beds set, etc.) before running `/bwa finish`.

## Gameplay

### How to Play

1. **Join a Game:**
   - `/bw join <arena>` - Join a specific arena
   - `/bw random` - Join a random game

2. **Wait for Players:**
   - Game starts when minimum players join
   - 10-second countdown begins
   - Players are teleported to lobby during countdown

3. **Game Start:**
   - Players are teleported to their team spawns
   - Generators start spawning resources
   - Villagers spawn at shop locations
   - Scoreboard appears showing team status

4. **Objective:**
   - Protect your team's bed
   - Break enemy team beds
   - Eliminate all enemy players

5. **Death and Respawn:**
   - When you die, you see a death message:
     - "YOU DIED!" title
     - Shows killer name if killed by a player, or "Respawning in 3 seconds..." if killed by other means
   - **Delayed Respawn:** You enter spectator mode for 3 seconds before respawning
   - As long as your bed exists, you respawn at your team spawn after 3 seconds
   - Once your bed is broken, you cannot respawn and become a spectator permanently
   - If you die after your bed is broken, you become a spectator immediately

6. **Winning:**
   - Last team standing wins
   - A team is eliminated when:
     - Their bed is broken AND
     - All team members are dead
   - Victory message shows simple title/subtitle:
     - Winners: "VICTORY!" title with "Your team won the game!" subtitle
     - Losers: "DEFEAT" title with winning team name subtitle
   - Rewards: +1000 coins for winning team

### Bed Breaking

When you break an enemy bed:
- **You get:** Title "BED DESTROYED!", +100 coins, stats updated
- **Enemy team gets:** Title "BED DESTROYED!", warning messages, can no longer respawn
- **All players see:** Chat broadcast with team name and breaker name
- **Bed disappears:** The bed is completely destroyed (no drops)

**Visual Indicators:**
- Title messages appear for 10 seconds
- Chat messages with borders
- Scoreboard updates immediately
- Bed blocks are removed completely (no item drops)

### Scoreboard

During the game, you'll see a scoreboard showing:

- **Your Team:** Your team name and bed status (✓ = intact, ✗ = broken)
- **Team Status:** All teams with:
  - Bed status icon (✓/✗)
  - Number of alive players in parentheses
- **Your Stats:**
  - Kills
  - Deaths
  - Beds Broken

**Scoreboard Features:**
- Updates every tick during gameplay (ensures it always shows)
- Automatically hides if you're in a duel (duel scoreboard takes priority)
- No conflicts with main scoreboard plugin (updates right after main scoreboard plugin)
- Automatically restored after game ends
- Uses unique objective names to prevent conflicts

The scoreboard system updates every tick and hooks into the main scoreboard plugin's update cycle to ensure it always displays during games.

### Rewards

- **Kill:** +10 coins
- **Bed Break:** +100 coins
- **Win:** +1000 coins

**Coin System:**
- Requires GevorgyanCoins plugin to be installed
- Coins are automatically added to your balance
- You'll see a message when coins are awarded
- Check your balance with `/coins` command

**Note:** If the coins plugin is not installed, rewards will not be given but the game will still function normally.

## Permissions

- `gevorgyanbedwars.play` - Allows players to join games (default: true)
- `gevorgyanbedwars.admin` - Allows admins to manage arenas (default: false)

## Dependencies

- **GevorgyanCoins** (optional) - For coin rewards
- **Spigot/Paper** 1.21+

## Tips for Arena Creation

### Map Design

1. **Team Spacing:**
   - Place team spawns far enough apart so teams don't immediately clash
   - Ensure equal distance between all teams for fairness

2. **Bed Placement:**
   - Put beds in protected areas (surrounded by blocks)
   - Make beds easily accessible to their team
   - Place beds near team spawns but not too close

3. **Generator Placement:**
   - **Iron generators:** Near each team base (for basic resources)
   - **Diamond generators:** In middle/neutral areas (for mid-tier items)
   - **Emerald generators:** At center or strategic points (for powerful items)

4. **Villager Shops:**
   - Place near team spawns for easy access
   - Can place at center for shared shops
   - Make sure shops are protected from enemy attacks

### Team Balance

- Ensure all teams have equal distance to resources
- Make sure beds are equally protected
- Test spawn locations to ensure fair gameplay
- Balance generator placement across the map

### World Template

- Create template when world is in "clean" state
- Make sure all blocks, beds, generators, and villagers are placed
- Test the template by restoring it before players join
- The template world name will be `<your_world_name>_template`

## Troubleshooting

### Arena not found
- Make sure you created the arena with `/bwa create`
- Check arena list with `/bwa list`
- Verify arena name spelling (case-sensitive)

### Can't join game
- Check if game is full (see player count in messages)
- Make sure you have `gevorgyanbedwars.play` permission
- Verify arena exists with `/bwa list`

### Beds not breaking
- Make sure the game has started (wait for countdown)
- Check that you're breaking an enemy team's bed
- Verify bed location was set correctly during setup
- Check server logs for bed detection errors

### Generators not spawning items
- Make sure the game is in progress
- Check that the generator location is valid (not blocked)
- Verify generator was set correctly during setup

### World not restoring
- **CRITICAL:** Template world is created automatically when you run `/bwa finish`
- Check that template world exists (`<world_name>_template`)
- Verify world name matches arena's world name
- Check server logs for restoration errors
- World restoration happens automatically 5 seconds after game ends
- All players are teleported out before world is restored
- The world is unloaded, deleted, copied from template, and reloaded
- Check server console for restoration progress messages
- If template doesn't exist, run `/bwa createtemplate <arena>` manually

### Scoreboard not showing
- Make sure game is in progress
- Check if you're in a duel (duel scoreboard takes priority)
- Scoreboard updates every tick during gameplay
- The system hooks into the main scoreboard plugin's update cycle to override it
- Scoreboard is automatically created and managed - no conflicts with main scoreboard
- The scoreboard system creates a new scoreboard each update (like duels plugin)
- Main scoreboard is automatically restored after game ends

### Coins not being awarded
- Make sure GevorgyanCoins plugin is installed and enabled
- Check server logs for errors (look for "Failed to give coins" messages)
- Verify coin integration is working by checking if `/coins` command works
- The plugin uses reflection to access the coins database - ensure both plugins are up to date

### Villagers not spawning
- Check that villagers were set during setup
- Verify villager locations are valid
- Check server logs for spawning errors
- Villagers alternate between "Shop" (green) and "Generator Upgrades" (aqua)
- Both villager types are spawned automatically at game start

## Database

The plugin uses SQLite database located at:
`plugins/bedwarsms/bedwars.db`

**Tables:**
- `arenas` - Arena configurations
- `teams` - Team data (beds, spawns)
- `generators` - Generator locations and types
- `villagers` - Villager shop locations
- `player_stats` - Player statistics (wins, kills, etc.)

## Complete Example Arena Setup

Here's a complete step-by-step example:

```
1. /bwa create castle 4 2
   → Creates arena "castle" with 4 teams, 2 players per team

2. Stand at lobby area → /bwa setlobby
   → Sets lobby location

3. Stand at spectator area → /bwa setspectator
   → Sets spectator location

4. /bwa setbed RED → Right-click red team's bed
   → Sets bed for RED team

5. /bwa setbed BLUE → Right-click blue team's bed
   → Sets bed for BLUE team

6. /bwa setbed GREEN → Right-click green team's bed
   → Sets bed for GREEN team

7. /bwa setbed YELLOW → Right-click yellow team's bed
   → Sets bed for YELLOW team

8. Stand at red spawn → /bwa setspawn RED
   → Sets spawn for RED team

9. Stand at blue spawn → /bwa setspawn BLUE
   → Sets spawn for BLUE team

10. Stand at green spawn → /bwa setspawn GREEN
    → Sets spawn for GREEN team

11. Stand at yellow spawn → /bwa setspawn YELLOW
    → Sets spawn for YELLOW team

12. /bwa setgenerator IRON → Right-click block (repeat for each team base)
    → Sets iron generators near each team

13. /bwa setgenerator DIAMOND → Right-click block (middle area)
    → Sets diamond generator in center

14. /bwa setgenerator EMERALD → Right-click block (center)
    → Sets emerald generator at center

15. /bwa setvillager → Right-click block (near each team spawn)
    → Places shop villagers

16. /bwa finish
    → Completes setup (template world is created automatically!)

17. Players can now join: /bw join castle

**Note:** The template world is now created automatically when you run `/bwa finish`. You no longer need to run `/bwa createtemplate` separately.
```

## Game Flow

1. **Players join** → Wait in lobby
2. **Minimum players reached** → 10-second countdown starts
3. **Game starts** → Players teleported to team spawns
4. **Generators active** → Resources spawn automatically
5. **Villagers spawn** → Shops available
6. **Players fight** → Break beds, eliminate teams
7. **Bed broken** → Team can't respawn
8. **Team eliminated** → All members dead with broken bed
9. **Last team wins** → Rewards given, world restored
10. **Players return** → Teleported back to main world

## Support

For issues or questions:
1. Check server logs for error messages
2. Verify all setup steps were completed
3. Make sure template world was created
4. Check that GevorgyanCoins plugin is installed (for rewards)

## Version History

### Version 1.0 (Latest)
- Initial release
- Team-based Bed Wars gameplay
- Generator system (Iron, Diamond, Emerald) with upgradeable levels
- Bed breaking mechanics (beds disappear completely, no drops)
- Coin integration (uses database directly via reflection)
- Admin setup system
- World restoration (proper world unloading and restoration)
- Real-time scoreboard (updates every tick, no conflicts with main scoreboard)
- Custom Hypixel-style shop GUI (direct click-to-buy)
- Generator Upgrade Shop (separate villager for upgrading generators)
- Visual bed breaking indicators
- PvP protection during waiting/starting phases
- Inventory clearing on join and respawn
- Death messages with killer information
- Delayed respawn system (3 seconds spectator mode)
- Simplified victory messages (title/subtitle like duels plugin)
- Shop purchase sounds (confirmation sounds when buying)
- Force start/end commands for development and testing
- Automatic template world creation on setup finish
- Scoreboard system hooks into main scoreboard plugin update cycle
