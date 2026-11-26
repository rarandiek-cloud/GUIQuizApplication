package com.quizapp.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Generic data-access interface implemented by every DAO.
 *
 * @param <T>  entity type
 * @param <ID> type of the entity's primary key
 */
public interface Repository<T, ID> {

    /**
     * Inserts the entity and returns it with its generated id.
     */
    T save(T entity) throws SQLException;

    Optional<T> findById(ID id) throws SQLException;

    List<T> findAll() throws SQLException;
}
