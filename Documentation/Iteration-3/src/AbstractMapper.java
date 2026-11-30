import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

//Data Mapper base class. Each subclass moves one kind of domain object to and from one table, so the domain
//classes never see SQL. The "loaded" map is the Identity Map: a row is turned into an object only once,
//so asking for the same id twice gives the very same instance (the domain code compares objects with ==).
public abstract class AbstractMapper<T> {
    protected final Map<String, T> loaded = new LinkedHashMap<String, T>();
    private boolean allLoaded = false;

    protected abstract String table();
    protected abstract String idColumn();
    protected abstract String idOf(T item);
    protected abstract T load(ResultSet rs) throws SQLException;
    protected abstract void insertRow(T item) throws SQLException;
    protected abstract void updateRow(T item) throws SQLException;

    protected String key(String id) {
        return id;
    }

    protected AbstractMapper() {
        Database.addRollbackListener(new Runnable() {
            public void run() {
                reset();
            }
        });
    }

    public void reset() {
        loaded.clear();
        allLoaded = false;
    }

    public T findById(String id) {
        if (id == null) {
            return null;
        }
        T cached = loaded.get(key(id));
        if (cached != null) {
            return cached;
        }
        List<T> rows = query("SELECT * FROM " + table() + " WHERE " + idColumn() + " = ?", id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    public List<T> findAll() {
        if (!allLoaded) {
            query("SELECT * FROM " + table() + " ORDER BY rowid");
            allLoaded = true;
        }
        return new ArrayList<T>(loaded.values());
    }

    //new object -> INSERT, object we already know -> UPDATE
    public void save(T item) {
        try {
            if (loaded.containsKey(key(idOf(item)))) {
                updateRow(item);
            } else {
                insertRow(item);
                loaded.put(key(idOf(item)), item);
            }
        } catch (SQLException e) {
            throw new PersistenceException("Could not save to " + table() + ": " + e.getMessage(), e);
        }
    }

    protected List<T> query(String sql, Object... params) {
        List<T> result = new ArrayList<T>();
        try (PreparedStatement ps = Database.getInstance().getConnection().prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String k = key(rs.getString(idColumn()));
                    T item = loaded.get(k);
                    if (item == null) {
                        item = load(rs);
                        loaded.put(k, item);
                    }
                    result.add(item);
                }
            }
        } catch (SQLException e) {
            throw new PersistenceException("Could not read from " + table(), e);
        }
        return result;
    }

    protected PreparedStatement prepare(String sql) throws SQLException {
        return Database.getInstance().getConnection().prepareStatement(sql);
    }
}
