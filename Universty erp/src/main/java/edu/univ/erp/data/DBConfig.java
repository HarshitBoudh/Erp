package edu.univ.erp.data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

public class DBConfig {
    private static final String AUTH_DB_URL = "jdbc:mysql://localhost:3306/auth_db?useSSL=false&serverTimezone=UTC";
    private static final String ERP_DB_URL = "jdbc:mysql://localhost:3306/erp_db?useSSL=false&serverTimezone=UTC";
    private static final String DB_USERNAME = "root";
    private static final String DB_PASSWORD = "Jayant@123";

    private static final int MAX_CONNECTIONS = 20;
    private static final java.util.concurrent.Semaphore connectionSemaphore = 
        new java.util.concurrent.Semaphore(MAX_CONNECTIONS, true);
    
    private static int db_connection_check = 0;
    private static int query_execution_status = 0;
    
    public static Connection auth() throws SQLException {
        return create_connect(AUTH_DB_URL);
    }
    
    public static Connection erp() throws SQLException {
        return create_connect(ERP_DB_URL);
    }
    
    private static Connection create_connect(String url) throws SQLException {
        try {
            connectionSemaphore.acquire();
            db_connection_check = 0;

            Properties props = new Properties();
            props.setProperty("user", DB_USERNAME);
            props.setProperty("password", DB_PASSWORD);
            props.setProperty("useSSL", "false");
            props.setProperty("allowPublicKeyRetrieval", "true");
            props.setProperty("serverTimezone", "UTC");
            props.setProperty("autoReconnect", "true");
            props.setProperty("useUnicode", "true");
            props.setProperty("characterEncoding", "UTF-8");
            props.setProperty("rewriteBatchedStatements", "true");

            final Connection realConnection = DriverManager.getConnection(url, props);

            realConnection.setAutoCommit(true);
            db_connection_check = 1;

            Connection proxy = (Connection) Proxy.newProxyInstance(
                    Connection.class.getClassLoader(),
                    new Class[]{Connection.class},
                    new InvocationHandler() {
                        private volatile boolean closed = false;

                        @Override
                        public Object invoke(Object proxyObj, Method method, Object[] args) throws Throwable {
                            String name = method.getName();
                            if ("close".equals(name)) {
                                try {
                                    if (!closed) {
                                        closed = true;
                                        method.invoke(realConnection, args);
                                    }
                                } finally {
                                    connectionSemaphore.release();
                                }
                                return null;
                            }

                            try {
                                return method.invoke(realConnection, args);
                            } catch (java.lang.reflect.InvocationTargetException ite) {
                                throw ite.getCause();
                            }
                        }
                    }
            );

            return proxy;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SQLException("Interrupted while acquiring database connection", e);
        }
    }
    
    public static boolean test_connection() {
        query_execution_status = 0;
        Connection authConn = null;
        Connection erpConn = null;
        
        try {
            authConn = auth();
            erpConn = erp();
            query_execution_status = 1;
            return true;
            
        } catch (SQLException e) {
            System.err.println("Database connection test failed: " + e.getMessage());
            return false;
            
        } finally {
            close_quiet(authConn);
            close_quiet(erpConn);
        }
    }

    public static void close_quiet(Connection connection) {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException e) {
                
            }
        }
    }

    public static void release_connect() {
        connectionSemaphore.release();
    }

    public static boolean limit_reached() {
        return connectionSemaphore.availablePermits() == 0;
    }
}


