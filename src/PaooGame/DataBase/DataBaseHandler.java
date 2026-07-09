package PaooGame.DataBase;
import java.sql.*;
import java.util.Optional;


/**
 * @class DataBaseHandler
 * @brief Singleton class that manages the database connection and executes queries in a safe way
 *
 * Implements the Holder design pattern for singleton access;
 * Provides a method for connecting, clossing, checking connection and exeecuting querries
 * */

public class DataBaseHandler {
    /** path to the database file*/
    private String path= "";
    /**JDBC connection object*/
    private Connection conn = null;
    /**
     * Private constructor preventing external instantiation;
     * */
    private DataBaseHandler() {}

    /**
     * @class Holder
     * @brief Inner static class holding singleton instance;
     *
     * This instance is created only when the Holder class is firs accessed;
     */
    private static class Holder{
        private static final DataBaseHandler INSTANCE = new  DataBaseHandler();
    }

    /**
     * @brief Returns the singleton instance of DataBaseHandler;
     * @return Singleton instance;
     */
    public static DataBaseHandler getInstance(){
        return Holder.INSTANCE;
    }

    /**
     * @brief Initialisez the path to the database file;
     * @param path Path to database file;
     */
    public void init(String path){
        this.path = path;
    }

    /**
     * Connects to the database
     * @return true if connection is succesful;
     */
    public boolean connect()
    {
        if(path == null || path.isEmpty()) {
            throw new IllegalStateException("Database path not initialized!");
        }
        if(conn!=null && isConnected()) return true;
        try{
            Class.forName("org.sqlite.JDBC");
            conn = DriverManager.getConnection("jdbc:sqlite:"+path);
            return true;
        }
        catch ( Exception e)
        {
            e.printStackTrace();
            return  false;
        }
    }

    /**
     * @brief Closes the database connection if one exists;
     */
    public void close()
    {
        if(conn==null) return;
        try{
            conn.close();
            conn = null;
        }
        catch ( Exception e )
        {
            e.printStackTrace();
        }
    }

    /**
     * @brief Closes a ResultSet and its associated Statement to prevent resource leaks
     *
     * This metod ensurest that both the ResultSet and the underlying Statement
     * used to create it are properly closed. It should be called after finishng processing a query result returned by executeQuery()
     *
     * @param rs The ResultSet to be closed, can also be null.
     */
    public void closeResultSet(ResultSet rs) {
        try {
            if (rs != null) {
                Statement stmt = rs.getStatement();
                rs.close();
                if (stmt != null) stmt.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    /**
     * @brief Executes a Select query with optional params;
     * @param query SQL query string with ? for param placeholders;
     * @param params Optional param safely fill into query
     * @return Optional containing either ResultSet on query success, Optional.empty otherwise;
     */

    public Optional<ResultSet> executeQuery(String query, Object... params)
    {
        if(conn == null) return Optional.empty();
        try {
            PreparedStatement stmt = conn.prepareStatement(query);
            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i+1, params[i]);
            }
            ResultSet rs = stmt.executeQuery();
            return Optional.of(rs);
        } catch(SQLException e)
        {
            e.printStackTrace();
            return Optional.empty();
        }
    }

    /**
     * @brief Executes: INSERT, UPDATE, DELETE; with optional params
     *  @param query SQL query string with ? for param placeholders;
     *  @param params Optional param safely fill into query
     * @return Number of rows afected, -1 on query fail;
     */
    public int executeUpdate(String query, Object... params)
    {
        if(conn == null) return -1;
        try(PreparedStatement stmt = conn.prepareStatement(query))
        {
            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i+1,params[i]);
            }
            return  stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }

    /**
     * @brief Checks if the connection is alive
     * @return true if connected;
     */
    public boolean isConnected()
    {
        try{
            return conn!=null && !conn.isClosed();
        } catch(SQLException e)
        {
            return false;
        }
    }
}
