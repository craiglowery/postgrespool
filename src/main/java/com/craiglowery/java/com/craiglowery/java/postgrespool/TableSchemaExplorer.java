package com.craiglowery.java.postgrespool;


import com.craiglowery.java.util.Log;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Used to explore metadata about tables in a postgres table.  It uses a pooled connection provided
 * by the {@link MasterConnection} object.  Metadata for tables is cached and won't be refreshed
 * once retrieved by an instance of this class.
 */

//TODO: Cache the metadata itself and answer more types of questions about columns,stream over them, etc.

public class TableSchemaExplorer {

    private static final Logger logger = LogManager.getLogger(TableSchemaExplorer.class);

    // Maps table -> attribute -> type
    final private static Map<String,Map<String,String>> cache=new HashMap<>();

    // Maps current table's attribute -> type
    final private Map<String,String> postgresTypeMap;

    //The name of the currently explored table
    final String tableName;

    /**
     * Load a table into the schema explorer for future queries with this object.
     * @param tableName The table to be explored.
     */
    public TableSchemaExplorer(String tableName) {
        this.tableName = tableName;
        if (cache.containsKey(tableName))
            // Reuse existing map if cached
            postgresTypeMap=cache.get(tableName);
        else {
            // Build a new map
            postgresTypeMap = new HashMap<>();
            try (PooledConnection pooledConnection = MasterConnection.get();
                 Statement statement = pooledConnection.getConnection().createStatement()) {

                ResultSet resultSet = statement.executeQuery(String.format("SELECT * FROM %s LIMIT 0", tableName));
                // We just want the metadata
                ResultSetMetaData md = resultSet.getMetaData();

                // Construct the mape of arribute -> type
                for (int x = 1; x <= md.getColumnCount(); x++) {
                    String columnName = md.getColumnName(x);
                    String postgresType = md.getColumnTypeName(x);
                    postgresTypeMap.put(columnName.toLowerCase(), postgresType.toUpperCase());
                }

                cache.put(tableName, postgresTypeMap);

            } catch (Exception e) {
                throw Log.exception(new RuntimeException("EXID-00F6: Error exploring schema for table %s".formatted(e.getMessage())), logger, 'E');
            }
        }
    }

    /**
     * Returns the name of the type for a column.
     * @param columnName The column of interest
     * @return
     */
    public String getPostgresType(String columnName) {
        columnName=columnName.toLowerCase();
        if (!postgresTypeMap.containsKey(columnName))
            throw Log.exception(new RuntimeException("EXID-00F5: Column %s.%s not found".formatted(tableName,columnName)),logger,'E');
        return postgresTypeMap.get(columnName);
    }


}
