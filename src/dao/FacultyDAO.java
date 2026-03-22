package dao;

import db.DBConnection;
import model.Faculty;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Faculty CRUD operations
 * and faculty-subject assignment management.
 */
public class FacultyDAO {

    /**
     * Returns all faculty members.
     */
    public List<Faculty> getAllFaculty() {
        List<Faculty> facultyList = new ArrayList<>();
        String sql = "SELECT * FROM faculty ORDER BY name";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                facultyList.add(extractFaculty(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return facultyList;
    }

    /**
     * Gets a faculty member by ID.
     */
    public Faculty getFacultyById(int id) {
        String sql = "SELECT * FROM faculty WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return extractFaculty(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Adds a new faculty member.
     */
    public boolean addFaculty(Faculty faculty) {
        String sql = "INSERT INTO faculty (name, department, email, phone) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, faculty.getName());
            ps.setString(2, faculty.getDepartment());
            ps.setString(3, faculty.getEmail());
            ps.setString(4, faculty.getPhone());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) {
                    faculty.setId(keys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Updates an existing faculty member.
     */
    public boolean updateFaculty(Faculty faculty) {
        String sql = "UPDATE faculty SET name = ?, department = ?, email = ?, phone = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, faculty.getName());
            ps.setString(2, faculty.getDepartment());
            ps.setString(3, faculty.getEmail());
            ps.setString(4, faculty.getPhone());
            ps.setInt(5, faculty.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Deletes a faculty member by ID.
     */
    public boolean deleteFaculty(int id) {
        String sql = "DELETE FROM faculty WHERE id = ?";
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
     * Assigns a subject to a faculty member.
     */
    public boolean assignSubject(int facultyId, int subjectId) {
        String sql = "INSERT IGNORE INTO faculty_subjects (faculty_id, subject_id) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, facultyId);
            ps.setInt(2, subjectId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Removes a subject assignment from a faculty member.
     */
    public boolean removeSubjectAssignment(int facultyId, int subjectId) {
        String sql = "DELETE FROM faculty_subjects WHERE faculty_id = ? AND subject_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, facultyId);
            ps.setInt(2, subjectId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Gets assigned subject IDs for a faculty member.
     */
    public List<Integer> getAssignedSubjectIds(int facultyId) {
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT subject_id FROM faculty_subjects WHERE faculty_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, facultyId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ids.add(rs.getInt("subject_id"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ids;
    }

    private Faculty extractFaculty(ResultSet rs) throws SQLException {
        Faculty f = new Faculty();
        f.setId(rs.getInt("id"));
        f.setName(rs.getString("name"));
        f.setDepartment(rs.getString("department"));
        f.setEmail(rs.getString("email"));
        f.setPhone(rs.getString("phone"));
        return f;
    }
}
