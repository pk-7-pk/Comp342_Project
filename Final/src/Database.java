import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

//One connection to the SQLite file, shared by every mapper. Creates the schema the first time it is used.
//The file is clinic.db in the working directory, or whatever -Dclinic.db=... says.
public class Database {
    private static Database instance = null;
    private static final List<Runnable> rollbackListeners = new ArrayList<Runnable>();

    private final Connection connection;
    private int transactionDepth = 0;

    private Database(String path) {
        try {
            connection = DriverManager.getConnection("jdbc:sqlite:" + path);
            try (Statement st = connection.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON");
                for (String ddl : Schema.STATEMENTS) {
                    st.execute(ddl);
                }
            }
        } catch (SQLException e) {
            throw new PersistenceException("Could not open database " + path, e);
        }
    }

    public static synchronized Database getInstance() {
        if (instance == null) {
            instance = new Database(System.getProperty("clinic.db", "clinic.db"));
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    //mappers register here so their identity maps are emptied when a transaction is rolled back
    public static synchronized void addRollbackListener(Runnable r) {
        rollbackListeners.add(r);
    }

    //Runs the work as one atomic unit: either everything is saved or nothing is. Nested calls join the outer one.
    public void inTransaction(Runnable work) {
        if (transactionDepth > 0) {
            work.run();
            return;
        }
        try {
            connection.setAutoCommit(false);
            transactionDepth++;
            try {
                work.run();
                connection.commit();
            } catch (RuntimeException | Error e) {
                connection.rollback();
                for (Runnable r : rollbackListeners) {
                    r.run();
                }
                throw e;
            } finally {
                transactionDepth--;
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PersistenceException("Transaction failed", e);
        }
    }

    public void close() {
        try {
            connection.close();
        } catch (SQLException e) {
            throw new PersistenceException("Could not close database", e);
        }
        instance = null;
    }
}
