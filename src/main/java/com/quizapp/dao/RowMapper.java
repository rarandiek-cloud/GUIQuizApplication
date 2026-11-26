package com.quizapp.dao;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Converts the current row of a {@link ResultSet} into an object.
 *
 * @param <R> the type produced from each row
 */
@FunctionalInterface
public interface RowMapper<R> {

    R map(ResultSet rs) throws SQLException;
}
