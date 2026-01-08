package com.craiglowery.java.postgrespool;

import com.craiglowery.java.util.Log;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.URI;

/**
 * A static class that can be associated with a {@link ConnectionPool} so that connections can be accessed
 * globally from anywhere this class can be referenced.  All connections come from the same pool.
 */
public class MasterConnection {

    private static final Logger logger = LogManager.getLogger(MasterConnection.class);

    static public ConnectionPool connectionPool=null;

    /**
     * Create a connection pool to be associated with this static class.  Any previously assigned connection
     * pool is closed before a new one is created.
     * @param connectionURI The URI to use for connections in the pool.
     */
    public static void initializeConnectionPool(URI connectionURI) {
        if (connectionPool != null) {
            connectionPool.close();
            connectionPool=null;
        }
        connectionPool = new ConnectionPool(connectionURI);
    }

    /**
     * Get a connection from the master pool.
     * @return An unused {@link PooledConnection}
     * @throws Exception On error.
     */
    public static PooledConnection get() throws Exception {
        if (connectionPool == null)
            throw Log.exception(new Exception("EXID-006B: Master connection pool not initialized. First call InitializeConnectionPool(URI)"),logger,'E');
        return connectionPool.getPooledConnection();
    }

}
