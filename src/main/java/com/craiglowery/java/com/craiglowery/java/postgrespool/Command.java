package com.craiglowery.java.postgrespool;

import com.craiglowery.java.util.Log;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;

/**
 * Helper and convenience functions for issuing commands to a database.
 * @author Craig Lowery
 */
public class Command {

    private static final Logger logger = LogManager.getLogger(Command.class);

    final private Connection connection;

    /**
     * Creates a command helper that will use the specified connection.  Consider using a unique
     * connection if sharing causes a conflict with other logic.
     *
     * @param connection The connection to send commands to.  This object does not manage the connection.
     *                   The caller is responsible for closing the connection.
     * @author Craig Lowery
     */
    public Command(Connection connection) {
        this.connection=connection;
    }

    /**
     * Executes an INSERT, DELETE, or UPDATE, or SQL DDL statement like CREATE, ALTER, etc.
     * @param sql The SQL statement to execute.
     * @return The number of rows affected, or 0 for statements that do not affect rows.
     * @throws SQLException on error.
     */
     public int update(String sql) throws SQLException {
         try (Statement statement=connection.createStatement()) {
             return statement.executeUpdate(sql);
         }
     }

    /**
     * Returns the number of rows in a table.
     * @param table The table of interest.
     * @param where Optional expression to filter the number of rows selected.
     * @return
     * @throws SQLException
     */
     public int count(String table, String... where) throws SQLException {
         try (Statement statement=connection.createStatement()) {
             ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM "+table+" WHERE "+(where.length>0?where[0]:"TRUE"));
             resultSet.next();
             return resultSet.getInt(1);
         }
     }

    /**
     * Creates a one-shot prepared statement to insert values into the database.
     * @param sql  The "INSERT INTO..." statement with '?' placeholders.  Some placeholders may need
     *             explicit typecast to accept the string arguments passed.
     * @param args The values to insert, coded as {@code String} values.
     * @return
     */
     public int insert(String sql,String...args) throws SQLException{
         try (PreparedStatement statement = connection.prepareStatement(sql)) {
             for (int i = 0; i < args.length; i++) {
                 statement.setString(i + 1, args[i]);
             }
             return statement.executeUpdate();
         }
     }

    /**
     * Tests for the existence of a table in the current schema.  In postgres,
     * this is the first schema on the {@code search_path}.
     * @param tableName The table sought.
     * @return True if the table exists.
     * @throws SQLException upon SQL error.
     */
    public boolean tableExists(String tableName) throws SQLException {
        String sql = """
            select exists (
                select 1
                from information_schema.tables
                where table_name = '%s' and schema_name = current_schema()
            )
            """.formatted(tableName);;
        try (Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql) ) {
                return rs.next() && rs.getBoolean(1);
        }
    }

    /**
     * Executes a command. Does not return any value as it is assumed to be used for simple
     * commands, relying on runtime exceptions.
     * @param cmd The Postgresql statement to execute.
     */
    public void executeCommand(String cmd) {
        try (Statement statement = connection.createStatement()) {
            statement.execute(cmd);
        } catch (SQLException e) {
            throw Log.exception(new RuntimeException("EXID-00E6: SQL error executing command: %s".formatted(e.getMessage())),logger,'E');
        }
    }

}
