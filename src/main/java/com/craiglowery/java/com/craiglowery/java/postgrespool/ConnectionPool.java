package com.craiglowery.java.postgrespool;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.URI;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;


/**
 * Implements a pool of JDBC SQL connections using the provided URI. Usage pattern is:
 * <ol>
 *     <li>Construct the connection pool object using {@link ConnectionPool}.</li>
 *     <li>Use {@link #getPooledConnection()} where you need a connection.</li>
 *     <li>Use the {@link PooledConnection#getConnection()}  method of the pooled connection to access the database</li>
 *     <li>Call the {@link PooledConnection#close()} or use {@code try} with auto-close to return the
 *     connection to the pool.</li>
 * </ol>
 *
 * Instances of this class are thread-safe.
 */
public class ConnectionPool implements AutoCloseable {

    private static final Logger logger = LogManager.getLogger(ConnectionPool.class);

    final private Set<PooledConnection> unused = new HashSet<>();
    final private Set<PooledConnection> used = new HashSet<>();

    final private URI connectionURI;

    /**
     * Create a new connection pool.
     * @param connectionURI  The URI to use with {@link DriverManager#getConnection(String url)}
     */
    public ConnectionPool(URI connectionURI) {
        this.connectionURI = connectionURI;
        logger.debug("%x pool created (EXID-006E)".formatted(hashCode()));
    }

    /**
     * Get a connection from the pool.
     * @return A new or reusable connection object.
     * @throws SQLException On error.
     */
    public PooledConnection getPooledConnection() throws SQLException {
        synchronized (used) {
            PooledConnection pooledConnection;
            if (unused.isEmpty()) {
                pooledConnection=new PooledConnection(DriverManager.getConnection(connectionURI.toString()),this);
                logger.debug("Created new connection %x in pool %x (EXID-006F)".formatted(pooledConnection.hashCode(),hashCode()));
            } else {
                pooledConnection =unused.stream().findFirst().get();
                logger.debug("Vending existing connection %x in pool %x (EXID-0070)".formatted(pooledConnection.hashCode(),hashCode()));
            }
            used.add(pooledConnection);
            unused.remove(pooledConnection);
            return pooledConnection;
        }
    }


    /**
     * Returns a connection to the pool if is currently marked as in-use.
     * @param pooledConnection The pooled connection to release (return to unused). {@link PooledConnection} calls
     *                         this method automatically upon closed.
     */
    protected void releaseConnection(PooledConnection pooledConnection) {
        synchronized (used) {
            if (used.contains(pooledConnection)) {
                logger.debug("Releasing connection %x in pool %x (EXID-0071)".formatted(pooledConnection.hashCode(), hashCode()));
                used.remove(pooledConnection);
                unused.add(pooledConnection);
            }
        }
    }

    ///  Closes all connections in the pool.
    @Override
    public void close()  {
        synchronized (used) {
            for (PooledConnection pooledConnection : used) {
                try {
                    pooledConnection.close();
                } catch (Exception e) { /* best effort */ }
            }
        }
    }

}
