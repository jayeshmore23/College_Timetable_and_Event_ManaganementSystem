package dao;

import db.DBConnection;
import model.Timetable;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Timetable CRUD operations
 * with built-in conflict detection.
 */
public class TimetableDAO {

    /**
     * Returns all timetable entries with subject and faculty names (JOIN).
     */
    public List<Timetable> getAllEntries() {
        List<Timetable> entries = new ArrayList<>();
        String sql = "SELECT t.*, s.subject_name, f.name AS faculty_name " +
                     "FROM timetable t " +
                     "JOIN subjects s ON t.subject_id = s.id " +
                     "JOIN faculty f ON t.faculty_id = f.id " +
                     "ORDER BY FIELD(t.day_of_week, 'Monday','Tuesday','Wednesday','Thursday','Friday','Saturday'), t.time_slot";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                entries.add(extractTimetable(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return entries;
    }

    /**
     * Gets timetable entries filtered by class name.
     */
    public List<Timetable> getEntriesByClass(String className) {
        List<Timetable> entries = new ArrayList<>();
        String sql = "SELECT t.*, s.subject_name, f.name AS faculty_name " +
                     "FROM timetable t " +
                     "JOIN subjects s ON t.subject_id = s.id " +
                     "JOIN faculty f ON t.faculty_id = f.id " +
                     "WHERE t.class_name = ? " +
                     "ORDER BY FIELD(t.day_of_week, 'Monday','Tuesday','Wednesday','Thursday','Friday','Saturday'), t.time_slot";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, className);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                entries.add(extractTimetable(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return entries;
    }

    /**
     * Gets timetable entries filtered by faculty ID.
     */
    public List<Timetable> getEntriesByFaculty(int facultyId) {
        List<Timetable> entries = new ArrayList<>();
        String sql = "SELECT t.*, s.subject_name, f.name AS faculty_name " +
                     "FROM timetable t " +
                     "JOIN subjects s ON t.subject_id = s.id " +
                     "JOIN faculty f ON t.faculty_id = f.id " +
                     "WHERE t.faculty_id = ? " +
                     "ORDER BY FIELD(t.day_of_week, 'Monday','Tuesday','Wednesday','Thursday','Friday','Saturday'), t.time_slot";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, facultyId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                entries.add(extractTimetable(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return entries;
    }

    /**
     * Gets timetable entries filtered by class and day.
     */
    public List<Timetable> getEntriesByClassAndDay(String className, String day) {
        List<Timetable> entries = new ArrayList<>();
        String sql = "SELECT t.*, s.subject_name, f.name AS faculty_name " +
                     "FROM timetable t " +
                     "JOIN subjects s ON t.subject_id = s.id " +
                     "JOIN faculty f ON t.faculty_id = f.id " +
                     "WHERE t.class_name = ? AND t.day_of_week = ? " +
                     "ORDER BY t.time_slot";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, className);
            ps.setString(2, day);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                entries.add(extractTimetable(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return entries;
    }

    /**
     * Checks for faculty conflict: is this faculty already assigned at this day+time?
     * Excludes the given timetable ID (for updates).
     */
    public boolean hasFacultyConflict(int facultyId, String day, String timeSlot, int excludeId) {
        String sql = "SELECT COUNT(*) FROM timetable WHERE faculty_id = ? AND day_of_week = ? AND time_slot = ? AND id != ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, facultyId);
            ps.setString(2, day);
            ps.setString(3, timeSlot);
            ps.setInt(4, excludeId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Checks for room conflict: is this room already booked at this day+time?
     * Excludes the given timetable ID (for updates).
     */
    public boolean hasRoomConflict(String room, String day, String timeSlot, int excludeId) {
        String sql = "SELECT COUNT(*) FROM timetable WHERE room = ? AND day_of_week = ? AND time_slot = ? AND id != ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, room);
            ps.setString(2, day);
            ps.setString(3, timeSlot);
            ps.setInt(4, excludeId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Adds a new timetable entry after conflict checking.
     * Returns error message string or null on success.
     */
    public String addEntry(Timetable entry) {
        // Check faculty conflict
        if (hasFacultyConflict(entry.getFacultyId(), entry.getDayOfWeek(), entry.getTimeSlot(), 0)) {
            return "CONFLICT: This faculty is already assigned to another class at " +
                   entry.getDayOfWeek() + " " + entry.getTimeSlot();
        }
        // Check room conflict
        if (hasRoomConflict(entry.getRoom(), entry.getDayOfWeek(), entry.getTimeSlot(), 0)) {
            return "CONFLICT: Room " + entry.getRoom() + " is already booked at " +
                   entry.getDayOfWeek() + " " + entry.getTimeSlot();
        }

        String sql = "INSERT INTO timetable (class_name, subject_id, faculty_id, day_of_week, time_slot, room) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entry.getClassName());
            ps.setInt(2, entry.getSubjectId());
            ps.setInt(3, entry.getFacultyId());
            ps.setString(4, entry.getDayOfWeek());
            ps.setString(5, entry.getTimeSlot());
            ps.setString(6, entry.getRoom());
            ps.executeUpdate();
            return null; // success
        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
    }

    /**
     * Updates an existing timetable entry with conflict checking.
     * Returns error message string or null on success.
     */
    public String updateEntry(Timetable entry) {
        // Check faculty conflict (exclude self)
        if (hasFacultyConflict(entry.getFacultyId(), entry.getDayOfWeek(), entry.getTimeSlot(), entry.getId())) {
            return "CONFLICT: This faculty is already assigned to another class at " +
                   entry.getDayOfWeek() + " " + entry.getTimeSlot();
        }
        // Check room conflict (exclude self)
        if (hasRoomConflict(entry.getRoom(), entry.getDayOfWeek(), entry.getTimeSlot(), entry.getId())) {
            return "CONFLICT: Room " + entry.getRoom() + " is already booked at " +
                   entry.getDayOfWeek() + " " + entry.getTimeSlot();
        }

        String sql = "UPDATE timetable SET class_name = ?, subject_id = ?, faculty_id = ?, day_of_week = ?, time_slot = ?, room = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entry.getClassName());
            ps.setInt(2, entry.getSubjectId());
            ps.setInt(3, entry.getFacultyId());
            ps.setString(4, entry.getDayOfWeek());
            ps.setString(5, entry.getTimeSlot());
            ps.setString(6, entry.getRoom());
            ps.setInt(7, entry.getId());
            ps.executeUpdate();
            return null; // success
        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
    }

    /**
     * Deletes a timetable entry by ID.
     */
    public boolean deleteEntry(int id) {
        String sql = "DELETE FROM timetable WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Gets all distinct class names from the timetable.
     */
    public List<String> getAllClasses() {
        List<String> classes = new ArrayList<>();
        String sql = "SELECT DISTINCT class_name FROM timetable ORDER BY class_name";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                classes.add(rs.getString("class_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return classes;
    }

    private Timetable extractTimetable(ResultSet rs) throws SQLException {
        Timetable t = new Timetable();
        t.setId(rs.getInt("id"));
        t.setClassName(rs.getString("class_name"));
        t.setSubjectId(rs.getInt("subject_id"));
        t.setFacultyId(rs.getInt("faculty_id"));
        t.setDayOfWeek(rs.getString("day_of_week"));
        t.setTimeSlot(rs.getString("time_slot"));
        t.setRoom(rs.getString("room"));
        t.setSubjectName(rs.getString("subject_name"));
        t.setFacultyName(rs.getString("faculty_name"));
        return t;
    }
}
