package org.vahangev.bedwarsms;

import org.bukkit.Location;
import org.bukkit.Material;

import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class DatabaseManager {
    private final BedWarsMS plugin;
    private Connection connection;

    public DatabaseManager(BedWarsMS plugin) {
        this.plugin = plugin;
        initializeDatabase();
    }

    private void initializeDatabase() {
        try {
            File dataFolder = plugin.getDataFolder();
            if (!dataFolder.exists()) {
                dataFolder.mkdirs();
            }

            File dbFile = new File(dataFolder, "bedwars.db");
            String url = "jdbc:sqlite:" + dbFile.getAbsolutePath();

            connection = DriverManager.getConnection(url);
            createTables();
            plugin.getLogger().info("Database initialized successfully!");
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to initialize database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void createTables() throws SQLException {
        
        String arenasTable = "CREATE TABLE IF NOT EXISTS arenas (" +
                "name TEXT PRIMARY KEY, " +
                "world_name TEXT NOT NULL, " +
                "min_players INTEGER NOT NULL, " +
                "max_players INTEGER NOT NULL, " +
                "teams_count INTEGER NOT NULL, " +
                "players_per_team INTEGER NOT NULL, " +
                "lobby_location TEXT, " +
                "spectator_location TEXT" +
                ")";

        
        String teamsTable = "CREATE TABLE IF NOT EXISTS teams (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "arena_name TEXT NOT NULL, " +
                "team_name TEXT NOT NULL, " +
                "team_color TEXT NOT NULL, " +
                "bed_location TEXT, " +
                "spawn_location TEXT, " +
                "FOREIGN KEY (arena_name) REFERENCES arenas(name) ON DELETE CASCADE" +
                ")";

        
        String generatorsTable = "CREATE TABLE IF NOT EXISTS generators (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "arena_name TEXT NOT NULL, " +
                "generator_type TEXT NOT NULL, " +
                "location TEXT NOT NULL, " +
                "level INTEGER DEFAULT 1, " +
                "FOREIGN KEY (arena_name) REFERENCES arenas(name) ON DELETE CASCADE" +
                ")";

        
        String villagersTable = "CREATE TABLE IF NOT EXISTS villagers (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "arena_name TEXT NOT NULL, " +
                "location TEXT NOT NULL, " +
                "villager_type TEXT DEFAULT 'SHOP', " +
                "FOREIGN KEY (arena_name) REFERENCES arenas(name) ON DELETE CASCADE" +
                ")";

        
        String statsTable = "CREATE TABLE IF NOT EXISTS player_stats (" +
                "player_uuid TEXT PRIMARY KEY, " +
                "wins INTEGER DEFAULT 0, " +
                "losses INTEGER DEFAULT 0, " +
                "kills INTEGER DEFAULT 0, " +
                "deaths INTEGER DEFAULT 0, " +
                "beds_broken INTEGER DEFAULT 0" +
                ")";

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(arenasTable);
            stmt.execute(teamsTable);
            stmt.execute(generatorsTable);
            stmt.execute(villagersTable);
            stmt.execute(statsTable);
        }
    }

    public void createArena(String name, String worldName, int teamsCount, int playersPerTeam) throws SQLException {
        String sql = "INSERT INTO arenas (name, world_name, min_players, max_players, teams_count, players_per_team) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, name);
            stmt.setString(2, worldName);
            stmt.setInt(3, teamsCount * playersPerTeam);
            stmt.setInt(4, teamsCount * playersPerTeam);
            stmt.setInt(5, teamsCount);
            stmt.setInt(6, playersPerTeam);
            stmt.executeUpdate();
        }
    }

    public void deleteArena(String name) throws SQLException {
        String sql = "DELETE FROM arenas WHERE name = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, name);
            stmt.executeUpdate();
        }
    }

    public boolean arenaExists(String name) throws SQLException {
        String sql = "SELECT 1 FROM arenas WHERE name = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, name);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public List<String> getArenaNames() throws SQLException {
        List<String> names = new ArrayList<>();
        String sql = "SELECT name FROM arenas";
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                names.add(rs.getString("name"));
            }
        }
        return names;
    }

    public ArenaData getArenaData(String name) throws SQLException {
        String sql = "SELECT * FROM arenas WHERE name = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, name);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    ArenaData data = new ArenaData();
                    data.name = rs.getString("name");
                    data.worldName = rs.getString("world_name");
                    data.minPlayers = rs.getInt("min_players");
                    data.maxPlayers = rs.getInt("max_players");
                    data.teamsCount = rs.getInt("teams_count");
                    data.playersPerTeam = rs.getInt("players_per_team");
                    String lobbyLoc = rs.getString("lobby_location");
                    if (lobbyLoc != null) {
                        data.lobbyLocation = LocationUtils.deserializeLocation(lobbyLoc);
                    }
                    String specLoc = rs.getString("spectator_location");
                    if (specLoc != null) {
                        data.spectatorLocation = LocationUtils.deserializeLocation(specLoc);
                    }
                    return data;
                }
            }
        }
        return null;
    }

    public void setTeamBed(String arenaName, String teamName, Location bedLocation) throws SQLException {
        String sql = "UPDATE teams SET bed_location = ? WHERE arena_name = ? AND team_name = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, LocationUtils.serializeLocation(bedLocation));
            stmt.setString(2, arenaName);
            stmt.setString(3, teamName);
            stmt.executeUpdate();
        }
    }

    public void setTeamSpawn(String arenaName, String teamName, Location spawnLocation) throws SQLException {
        String sql = "UPDATE teams SET spawn_location = ? WHERE arena_name = ? AND team_name = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, LocationUtils.serializeLocation(spawnLocation));
            stmt.setString(2, arenaName);
            stmt.setString(3, teamName);
            stmt.executeUpdate();
        }
    }

    public void addTeam(String arenaName, String teamName, String teamColor) throws SQLException {
        String sql = "INSERT INTO teams (arena_name, team_name, team_color) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, arenaName);
            stmt.setString(2, teamName);
            stmt.setString(3, teamColor);
            stmt.executeUpdate();
        }
    }

    public void addGenerator(String arenaName, String generatorType, Location location, int level) throws SQLException {
        String sql = "INSERT INTO generators (arena_name, generator_type, location, level) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, arenaName);
            stmt.setString(2, generatorType);
            stmt.setString(3, LocationUtils.serializeLocation(location));
            stmt.setInt(4, level);
            stmt.executeUpdate();
        }
    }

    public List<TeamData> getTeams(String arenaName) throws SQLException {
        List<TeamData> teams = new ArrayList<>();
        String sql = "SELECT * FROM teams WHERE arena_name = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, arenaName);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    TeamData team = new TeamData();
                    team.teamName = rs.getString("team_name");
                    team.teamColor = rs.getString("team_color");
                    String bedLoc = rs.getString("bed_location");
                    if (bedLoc != null) {
                        team.bedLocation = LocationUtils.deserializeLocation(bedLoc);
                    }
                    String spawnLoc = rs.getString("spawn_location");
                    if (spawnLoc != null) {
                        team.spawnLocation = LocationUtils.deserializeLocation(spawnLoc);
                    }
                    teams.add(team);
                }
            }
        }
        return teams;
    }

    public List<GeneratorData> getGenerators(String arenaName) throws SQLException {
        List<GeneratorData> generators = new ArrayList<>();
        String sql = "SELECT * FROM generators WHERE arena_name = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, arenaName);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    GeneratorData gen = new GeneratorData();
                    gen.type = GeneratorType.valueOf(rs.getString("generator_type"));
                    gen.location = LocationUtils.deserializeLocation(rs.getString("location"));
                    gen.level = rs.getInt("level");
                    generators.add(gen);
                }
            }
        }
        return generators;
    }

    public void updatePlayerStats(UUID uuid, int wins, int losses, int kills, int deaths, int bedsBroken) throws SQLException {
        String sql = "INSERT OR REPLACE INTO player_stats (player_uuid, wins, losses, kills, deaths, beds_broken) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, uuid.toString());
            stmt.setInt(2, wins);
            stmt.setInt(3, losses);
            stmt.setInt(4, kills);
            stmt.setInt(5, deaths);
            stmt.setInt(6, bedsBroken);
            stmt.executeUpdate();
        }
    }

    public Map<String, Integer> getPlayerStats(UUID uuid) throws SQLException {
        Map<String, Integer> stats = new HashMap<>();
        String sql = "SELECT * FROM player_stats WHERE player_uuid = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, uuid.toString());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    stats.put("wins", rs.getInt("wins"));
                    stats.put("losses", rs.getInt("losses"));
                    stats.put("kills", rs.getInt("kills"));
                    stats.put("deaths", rs.getInt("deaths"));
                    stats.put("beds_broken", rs.getInt("beds_broken"));
                } else {
                    stats.put("wins", 0);
                    stats.put("losses", 0);
                    stats.put("kills", 0);
                    stats.put("deaths", 0);
                    stats.put("beds_broken", 0);
                }
            }
        }
        return stats;
    }

    public void setLobbyLocation(String arenaName, Location location) throws SQLException {
        String sql = "UPDATE arenas SET lobby_location = ? WHERE name = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, LocationUtils.serializeLocation(location));
            stmt.setString(2, arenaName);
            stmt.executeUpdate();
        }
    }

    public void setSpectatorLocation(String arenaName, Location location) throws SQLException {
        String sql = "UPDATE arenas SET spectator_location = ? WHERE name = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, LocationUtils.serializeLocation(location));
            stmt.setString(2, arenaName);
            stmt.executeUpdate();
        }
    }

    public void addVillager(String arenaName, Location location, String villagerType) throws SQLException {
        String sql = "INSERT INTO villagers (arena_name, location, villager_type) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, arenaName);
            stmt.setString(2, LocationUtils.serializeLocation(location));
            stmt.setString(3, villagerType);
            stmt.executeUpdate();
        }
    }

    public List<Location> getVillagers(String arenaName) throws SQLException {
        List<Location> villagers = new ArrayList<>();
        String sql = "SELECT location FROM villagers WHERE arena_name = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, arenaName);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Location loc = LocationUtils.deserializeLocation(rs.getString("location"));
                    if (loc != null) {
                        villagers.add(loc);
                    }
                }
            }
        }
        return villagers;
    }
    
    public List<VillagerData> getVillagerData(String arenaName) throws SQLException {
        List<VillagerData> villagers = new ArrayList<>();
        String sql = "SELECT location, villager_type FROM villagers WHERE arena_name = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, arenaName);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Location loc = LocationUtils.deserializeLocation(rs.getString("location"));
                    String type = rs.getString("villager_type");
                    if (loc != null) {
                        VillagerData data = new VillagerData();
                        data.location = loc;
                        data.type = (type != null && type.equals("GENERATOR_UPGRADES")) ? "GENERATOR_UPGRADES" : "SHOP";
                        villagers.add(data);
                    }
                }
            }
        }
        return villagers;
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Error closing database: " + e.getMessage());
        }
    }
}
