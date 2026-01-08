package com.craiglowery.java.postgrespool;


import java.sql.Connection;

/**
 * A wrapper for a JDBC Postgresql connection to catch calls to{@link #close()} to ensure the connection is returned to the pool.
 */
public class PooledConnection implements AutoCloseable {

    // The JDBC connection to manage in this wrapper
    final private Connection connection;

    //The pool to which this connection belongs
    final private ConnectionPool pool;

    //A complimentary command object
    final public Command command;
    /**
     * Creates a new managed pool connection.  This is usually called by the connection pool object, and not directly.
     * @param connection The JDBC connection to wrap.
     * @param pool The pool that owns this connection, and to which it will be released upon "close."
     */
    /* Package */ PooledConnection(Connection connection, ConnectionPool pool) {
        super();
        this.connection=connection;
        this.pool=pool;
        command=new Command(connection);
    }

    ///  Returns the JDBC connection wrapped by this object.
    public Connection getConnection() {
        return connection;
    }


    ///  Releases the connection back to the pool that owns it, marking it as available for others to use.
    @Override
    public void close() throws Exception {
        pool.releaseConnection(this);
        //We don't close the JDBC connection since we want to re-use it later
    }

}
