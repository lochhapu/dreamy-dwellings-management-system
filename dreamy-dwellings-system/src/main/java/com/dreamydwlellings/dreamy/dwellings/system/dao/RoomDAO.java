    package com.dreamydwlellings.dreamy.dwellings.system.dao;

    import com.dreamydwlellings.dreamy.dwellings.system.database.DatabaseConnection;
    import com.dreamydwlellings.dreamy.dwellings.system.model.Room;
    import java.sql.*;
    import java.util.ArrayList;
    import java.util.List;
    import java.util.logging.Level;
    import java.util.logging.Logger;

    /**
     * Data Access Object for Room operations
     */
    public class RoomDAO {

        private static final Logger logger = Logger.getLogger(RoomDAO.class.getName());

        /**
         * Get all rooms from database
         * @return List of all rooms
         */
        public List<Room> getAllRooms() {
            List<Room> rooms = new ArrayList<>();
            String query = "SELECT * FROM rooms ORDER BY room_number";

            try (Connection conn = DatabaseConnection.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(query)) {

                while (rs.next()) {
                    Room room = extractRoomFromResultSet(rs);
                    rooms.add(room);
                }
                logger.log(Level.INFO, "Retrieved {0} rooms from database", rooms.size());

            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Error retrieving rooms", e);
            }

            return rooms;
        }

        /**
         * Get room by ID
         * @param roomId Room ID
         * @return Room object or null if not found
         */
        public Room getRoomById(int roomId) {
            String query = "SELECT * FROM rooms WHERE room_id = ?";

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(query)) {

                pstmt.setInt(1, roomId);

                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        return extractRoomFromResultSet(rs);
                    }
                }

            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Error retrieving room by ID", e);
            }

            return null;
        }

        /**
         * Search rooms by room number
         * @param searchTerm Search term
         * @return List of matching rooms
         */
        public List<Room> searchRooms(String searchTerm) {
            List<Room> rooms = new ArrayList<>();
            String query = "SELECT * FROM rooms WHERE room_number LIKE ? OR room_type LIKE ? ORDER BY room_number";

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(query)) {

                String searchPattern = "%" + searchTerm + "%";
                pstmt.setString(1, searchPattern);
                pstmt.setString(2, searchPattern);

                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        Room room = extractRoomFromResultSet(rs);
                        rooms.add(room);
                    }
                }

                logger.log(Level.INFO, "Found {0} rooms matching search term", rooms.size());

            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Error searching rooms", e);
            }

            return rooms;
        }

        /**
         * Add a new room to database
         * @param room Room object to add
         * @return true if successful
         */
        public boolean addRoom(Room room) {
            String query = "INSERT INTO rooms (room_number, room_type, price, status, floor_number, capacity) VALUES (?, ?, ?, ?, ?, ?)";

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(query)) {

                pstmt.setString(1, room.getRoomNumber());
                pstmt.setString(2, room.getRoomType());
                pstmt.setDouble(3, room.getPrice());
                pstmt.setString(4, room.getStatus());
                pstmt.setInt(5, room.getFloorNumber());
                pstmt.setInt(6, room.getCapacity());

                int rowsAffected = pstmt.executeUpdate();

                if (rowsAffected > 0) {
                    logger.log(Level.INFO, "Room added successfully: {0}", room.getRoomNumber());
                    return true;
                }

            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Error adding room", e);
            }

            return false;
        }

        /**
         * Update existing room in database
         * @param room Room object with updated data
         * @return true if successful
         */
        public boolean updateRoom(Room room) {
            String query = "UPDATE rooms SET room_number = ?, room_type = ?, price = ?, status = ?, floor_number = ?, capacity = ? WHERE room_id = ?";

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(query)) {

                pstmt.setString(1, room.getRoomNumber());
                pstmt.setString(2, room.getRoomType());
                pstmt.setDouble(3, room.getPrice());
                pstmt.setString(4, room.getStatus());
                pstmt.setInt(5, room.getFloorNumber());
                pstmt.setInt(6, room.getCapacity());
                pstmt.setInt(7, room.getRoomId());

                int rowsAffected = pstmt.executeUpdate();

                if (rowsAffected > 0) {
                    logger.log(Level.INFO, "Room updated successfully: {0}", room.getRoomNumber());
                    return true;
                }

            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Error updating room", e);
            }

            return false;
        }

        /**
         * Delete room from database
         * @param roomId Room ID to delete
         * @return true if successful
         */
        public boolean deleteRoom(int roomId) {
            String query = "DELETE FROM rooms WHERE room_id = ?";

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(query)) {

                pstmt.setInt(1, roomId);

                int rowsAffected = pstmt.executeUpdate();

                if (rowsAffected > 0) {
                    logger.log(Level.INFO, "Room deleted successfully, ID: {0}", roomId);
                    return true;
                }

            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Error deleting room", e);
            }

            return false;
        }

        /**
         * Check if room number already exists
         * @param roomNumber Room number to check
         * @param excludeRoomId Room ID to exclude from check (for updates)
         * @return true if room number exists
         */
        public boolean roomNumberExists(String roomNumber, int excludeRoomId) {
            String query = "SELECT COUNT(*) FROM rooms WHERE room_number = ? AND room_id != ?";

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(query)) {

                pstmt.setString(1, roomNumber);
                pstmt.setInt(2, excludeRoomId);

                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt(1) > 0;
                    }
                }

            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Error checking room number existence", e);
            }

            return false;
        }

        /**
         * Extract Room object from ResultSet
         * @param rs ResultSet
         * @return Room object
         * @throws SQLException if error occurs
         */
        private Room extractRoomFromResultSet(ResultSet rs) throws SQLException {
            return new Room(
                rs.getInt("room_id"),
                rs.getString("room_number"),
                rs.getString("room_type"),
                rs.getDouble("price"),
                rs.getString("status"),
                rs.getInt("floor_number"),
                rs.getInt("capacity")
            );
        }
    }