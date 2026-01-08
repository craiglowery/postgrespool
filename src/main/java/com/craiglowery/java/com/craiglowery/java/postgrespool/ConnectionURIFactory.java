package com.craiglowery.java.postgrespool;

import com.craiglowery.java.util.Log;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.URI;
import java.sql.DriverManager;
import java.util.HashMap;
import java.util.Map;

/**
 * <p>Class used to create JDBC connection URIs. The following aspects of the connection URI can vary and
 * be managed by this class:</p>
 * <table>
 *    <tr><th>key</th><th>description</th><th>default</th></tr>
 *    <tr> <td>driver</td> <td>Short name of the driver</td> <td>postgres</td> </tr>
 *    <tr> <td>currentSchema</td> <td>The current schema</td> <td>public</td> </tr>
 *    <tr> <td>port</td> <td>Server port</td> <td>5432</td> </tr>
 *    <tr> <td>ip</td> <td>Server address</td> <td>localhost</td> </tr>
 *    <tr> <td>user</td> <td>User or role</td ><td></td> </tr>
 *    <tr> <td>password</td> <td>Credential</td ><td></td> </tr>
 * </table>
 *
 * <p>Typical use patterns:</p>
 * <code>
 *     String url = new ConnectionURIFactory().getURL("ip","192.168.1.4","user","jane","password","hill");
 * </code>
 *
 * @author Craig Lowery
 */
public class ConnectionURIFactory {

    private static final Logger logger = LogManager.getLogger(ConnectionURIFactory.class);

    /**
     * These are the default parameters for any new instance constructed. Only the driver,
     * schema, and port are pre-filled.  You can set this using the static {@link #configure(String...)}
     * method.
     */
    private static Map<String,String> persistentParms = new HashMap<>();
    {
        persistentParms.put("driver","postgresql");
        persistentParms.put("currentSchema","public");
        persistentParms.put("port","5432");
        persistentParms.put("ip","localhost");
        persistentParms.put("db",null);
        persistentParms.put("user",null);
        persistentParms.put("password",null);
    }

    /**
     * Configures the persistent (static) URI parameters.
     * @param keyValuePairs key1,value1,key2,value2...
     */
    public static void configure(String...keyValuePairs)  {
        if (keyValuePairs.length % 2 !=0)
            throw Log.exception(new RuntimeException("Parameters must come in pairs: new com.craiglowery.java.com.craiglowery.java.postgres.DefaultSqlConnection(key,value,key,value,..."),
                logger,'E');
        persistentParms=replaceParms(persistentParms,keyValuePairs);
    }

    /**
     * Accepts an existing map of URi parameters and a list of validated (even length) key value pairs.  It creates a new
     * map from the old map and returns the new map.
     * @param parmsIn  The existing map.
     * @param keyValuePairs The list of "key,value,key,value" arguments (vararg)
     * @throws RuntimeException if an unknown key is referenced in the {@code keyValuePairs}.
     * @return The new map
     */
    private static Map<String,String> replaceParms(Map<String,String> parmsIn, String...keyValuePairs) {
        Map<String,String> parms = new HashMap<>(parmsIn);  //New result
        for (int x=0; x<keyValuePairs.length; x+=2) {
            if (!parms.containsKey(keyValuePairs[x]))
                throw Log.exception(new RuntimeException("Unknown parameter key: "+keyValuePairs[x]),logger,'E');
            parms.put(keyValuePairs[x],keyValuePairs[x+1]);
        }
        return parms;
    }

    /**
     * Returns the URL for connecting to the configured database.
     * @return The database URL, suitable for {@link DriverManager#getConnection(String)}.
     */
    public String getURL(Map<String,String> parms) {
        return
                    "jdbc:%s://%s:%s/%s?currentSchema=%s&user=%s&password=%s"
                            .formatted(
                                    parms.get("driver"),
                                    parms.get("ip"),
                                    parms.get("port"),
                                    parms.get("db"),
                                    parms.get("currentSchema"),
                                    parms.get("user"),
                                    parms.get("password")
                            );
    }

    public String getURL(String...keyValuePairs) {
        return getURL(replaceParms(persistentParms,keyValuePairs));
    }

    public URI getURI(String...keyValuePairs) throws Exception {
        return new URI(getURL(keyValuePairs));
    }


}

