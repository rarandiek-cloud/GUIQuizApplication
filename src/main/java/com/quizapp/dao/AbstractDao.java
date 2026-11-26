package com.quizapp.dao;

import com.quizapp.db.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Base class for all DAOs. Holds the shared JDBC code so that each subclass
 * only needs to describe its table and how to map a row to an object.
 *
 * @param <T>  entity type
 * @param <ID> primary key type
 */
public abstract class AbstractDao<T, ID> implements Repository<T, ID> {

    private final DatabaseManager databaseManager;

    protected AbstractDao(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    /** @return the table this DAO works with */
    protected abstract String tableName();

    /** @return the primary key column of {@link #tableName()} */
    protected abstract String idColumn();

    /** Converts the current row into an entity. */
    protected abstract T mapRow(ResultSet rs) throws SQLException;

    protected Connection connection() throws SQLException {
        return databaseManager.getConnection();
    }

    @Override
    public Optional<T> findById(ID id) throws SQLException {
        return queryOne("SELECT * FROM " + tableName() + " WHERE " + idColumn() + " = ?", this::mapRow, id);
    }

    @Override
    public List<T> findAll() throws SQLException {
        return query("SELECT * FROM " + tableName() + " ORDER BY " + idColumn(), this::mapRow);
    }

    /**
     * Generic method: runs a SELECT and maps every row with the given mapper.
     */
    protected <R> List<R> query(String sql, RowMapper<R> mapper, Object... params) throws SQLException {
        try (PreparedStatement ps = connection().prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<R> rows = new ArrayList<>();
                while (rs.next()) {
                    rows.add(mapper.map(rs));
                }
                return rows;
            }
        }
    }

    /**
     * Generic method: runs a SELECT that should return at most one row.
     */
    protected <R> Optional<R> queryOne(String sql, RowMapper<R> mapper, Object... params) throws SQLException {
        List<R> rows = query(sql, mapper, params);
        return rows.isEmpty() ? Optional.empty() : Optional.of(rows.get(0));
    }

    /**
     * Runs an INSERT and returns the auto-generated key.
     */
    protected int insertAndReturnKey(String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = connection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, params);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Insert into " + tableName() + " did not return a generated key");
                }
                return keys.getInt(1);
            }
        }
    }

    protected static void bind(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }
}
