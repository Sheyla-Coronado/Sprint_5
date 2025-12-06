package Game;

import java.sql.*;

public class Database {

    private static final String URL = "jdbc:postgresql://localhost:5432/SOSGama_Database";
    private static final String USER = "postgres";
    private static final String PASSWORD = "database101";
    
    private Connection conn;

    public Database() throws SQLException {
        conn = DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public int createNewGame(int boardSize, String gameMode) throws SQLException {
        String sql = "INSERT INTO sos_games(board_size, game_mode) VALUES (?, ?) RETURNING game_id";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, boardSize);
            stmt.setString(2, gameMode);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt("game_id");
        }
        return -1;
    }

    public void updateGameResult(int gameId, String winner, int blueScore, int redScore) throws SQLException {
        String sql = "UPDATE sos_games SET winner = ?, blue_score = ?, red_score = ? WHERE game_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, winner);
            stmt.setInt(2, blueScore);
            stmt.setInt(3, redScore);
            stmt.setInt(4, gameId);
            stmt.executeUpdate();
        }
    }
    
    public int saveGame(int boardSize, String gameMode, String winner) throws SQLException {
        String insertGame = "INSERT INTO sos_games (board_size, game_mode, winner) VALUES (?, ?, ?) RETURNING game_id";
        try (PreparedStatement stmt = conn.prepareStatement(insertGame)) {
            stmt.setInt(1, boardSize);
            stmt.setString(2, gameMode);
            stmt.setString(3, winner);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("game_id");
            }
        }
        return -1;
    }

    public void saveMove(int gameId, int moveNumber, int row, int col, char letter, String playerColor) throws SQLException {
        String insertMove = "INSERT INTO sos_game_moves (game_id, move_number, row, col, letter, player_color) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(insertMove)) {
            stmt.setInt(1, gameId);
            stmt.setInt(2, moveNumber);
            stmt.setInt(3, row);
            stmt.setInt(4, col);
            stmt.setString(5, String.valueOf(letter));
            stmt.setString(6, playerColor);
            stmt.executeUpdate();
        }
    }

    public int getLatestGameId() throws SQLException {
        String query = "SELECT game_id FROM sos_games ORDER BY date_played DESC LIMIT 1";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) {
                return rs.getInt("game_id");
            }
        }
        return -1;
    }
    
    public boolean hasMoves(int gameId) throws SQLException {
        String query = "SELECT COUNT(*) FROM sos_game_moves WHERE game_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, gameId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }
        return false;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public void close() throws SQLException {
        if (conn != null) conn.close();
    }
}