package com.technova.helpdesk.dao;

import com.technova.helpdesk.model.FAQ;
import com.technova.helpdesk.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * JDBC implementation of {@link FAQDAO}.
 */
public class FAQDAOImpl implements FAQDAO {

    private static final Logger LOGGER = Logger.getLogger(FAQDAOImpl.class.getName());

    private static final String SQL_SELECT_BY_ID =
            "SELECT id, question, answer, category, language, created_at, updated_at FROM faq WHERE id = ?";

    private static final String SQL_SELECT_ALL =
            "SELECT id, question, answer, category, language, created_at, updated_at FROM faq ORDER BY id ASC";

    private static final String SQL_SELECT_BY_CATEGORY =
            "SELECT id, question, answer, category, language, created_at, updated_at FROM faq WHERE category = ? ORDER BY id ASC";

    private static final String SQL_SELECT_BY_LANGUAGE =
            "SELECT id, question, answer, category, language, created_at, updated_at FROM faq WHERE language = ? ORDER BY id ASC";

    private static final String SQL_INSERT =
            "INSERT INTO faq (question, answer, category, language, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE faq SET question = ?, answer = ?, category = ?, language = ?, updated_at = ? WHERE id = ?";

    private static final String SQL_DELETE =
            "DELETE FROM faq WHERE id = ?";

    @Override
    public FAQ findById(Long id) {
        if (id == null) {
            return null;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_ID)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToFAQ(rs);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding FAQ by id: " + id, e);
        }
        return null;
    }

    @Override
    public List<FAQ> findAll() {
        List<FAQ> faqList = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                faqList.add(mapRowToFAQ(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving all FAQs", e);
        }
        return faqList;
    }

    @Override
    public List<FAQ> findByCategory(String category) {
        List<FAQ> faqList = new ArrayList<>();
        if (category == null || category.trim().isEmpty()) {
            return faqList;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_CATEGORY)) {

            ps.setString(1, category.trim());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    faqList.add(mapRowToFAQ(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding FAQs by category: " + category, e);
        }
        return faqList;
    }

    @Override
    public List<FAQ> findByLanguage(String language) {
        List<FAQ> faqList = new ArrayList<>();
        if (language == null || language.trim().isEmpty()) {
            return faqList;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_LANGUAGE)) {

            ps.setString(1, language.trim());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    faqList.add(mapRowToFAQ(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding FAQs by language: " + language, e);
        }
        return faqList;
    }

    @Override
    public boolean save(FAQ faq) {
        if (faq == null) {
            return false;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, faq.getQuestion());
            ps.setString(2, faq.getAnswer());
            ps.setString(3, faq.getCategory() != null ? faq.getCategory() : "GENERAL");
            ps.setString(4, faq.getLanguage() != null ? faq.getLanguage() : "en");

            LocalDateTime createdAt = faq.getCreatedAt() != null ? faq.getCreatedAt() : LocalDateTime.now();
            LocalDateTime updatedAt = faq.getUpdatedAt() != null ? faq.getUpdatedAt() : createdAt;
            ps.setTimestamp(5, Timestamp.valueOf(createdAt));
            ps.setTimestamp(6, Timestamp.valueOf(updatedAt));

            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        faq.setId(generatedKeys.getLong(1));
                    }
                }
                faq.setCreatedAt(createdAt);
                faq.setUpdatedAt(updatedAt);
                return true;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saving FAQ: " + faq.getQuestion(), e);
        }
        return false;
    }

    @Override
    public boolean update(FAQ faq) {
        if (faq == null || faq.getId() == null) {
            return false;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {

            ps.setString(1, faq.getQuestion());
            ps.setString(2, faq.getAnswer());
            ps.setString(3, faq.getCategory());
            ps.setString(4, faq.getLanguage());

            LocalDateTime updatedAt = LocalDateTime.now();
            ps.setTimestamp(5, Timestamp.valueOf(updatedAt));

            ps.setLong(6, faq.getId());

            boolean success = ps.executeUpdate() > 0;
            if (success) {
                faq.setUpdatedAt(updatedAt);
            }
            return success;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating FAQ ID: " + faq.getId(), e);
        }
        return false;
    }

    @Override
    public boolean delete(Long id) {
        if (id == null) {
            return false;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {

            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error deleting FAQ ID: " + id, e);
        }
        return false;
    }

    private FAQ mapRowToFAQ(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String question = rs.getString("question");
        String answer = rs.getString("answer");
        String category = rs.getString("category");
        String language = rs.getString("language");

        Timestamp createdTs = rs.getTimestamp("created_at");
        LocalDateTime createdAt = createdTs != null ? createdTs.toLocalDateTime() : null;

        Timestamp updatedTs = rs.getTimestamp("updated_at");
        LocalDateTime updatedAt = updatedTs != null ? updatedTs.toLocalDateTime() : null;

        return new FAQ(id, question, answer, category, language, createdAt, updatedAt);
    }
}
