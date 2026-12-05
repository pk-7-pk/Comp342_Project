import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

//Hands out String ids like "A1", "P7", "PT3". The first time a prefix is used the counter starts from the
//highest id already stored in the database, so ids keep going after a restart instead of starting over.
public class IdGenerator {
    private static final Map<String, Integer> counters = new HashMap<String, Integer>();

    public static synchronized String next(String prefix, String table, String column) {
        String key = table + "|" + prefix;
        Integer current = counters.get(key);
        if (current == null) {
            current = highestInDatabase(prefix, table, column);
        }
        current++;
        counters.put(key, current);
        return prefix + current;
    }

    private static int highestInDatabase(String prefix, String table, String column) {
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTR(" + column + ", ?) AS INTEGER)), 0) FROM " + table
                + " WHERE " + column + " LIKE ?";
        try (PreparedStatement ps = Database.getInstance().getConnection().prepareStatement(sql)) {
            ps.setInt(1, prefix.length() + 1);
            ps.setString(2, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenceException("Could not read highest id of " + table, e);
        }
    }
}
