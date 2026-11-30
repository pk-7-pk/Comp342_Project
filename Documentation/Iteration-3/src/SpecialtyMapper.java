import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SpecialtyMapper extends AbstractMapper<Specialty> {
    protected String table() { return "specialty"; }
    protected String idColumn() { return "name"; }
    protected String idOf(Specialty s) { return s.getName(); }
    protected String key(String id) { return id.toLowerCase(); } //specialty names are not case sensitive

    protected Specialty load(ResultSet rs) throws SQLException {
        return new Specialty(rs.getString("name"), rs.getString("description"));
    }

    protected void insertRow(Specialty s) throws SQLException {
        try (PreparedStatement ps = prepare("INSERT INTO specialty(name, description) VALUES (?, ?)")) {
            ps.setString(1, s.getName());
            ps.setString(2, s.getDescription());
            ps.executeUpdate();
        }
    }

    protected void updateRow(Specialty s) throws SQLException {
        try (PreparedStatement ps = prepare("UPDATE specialty SET description = ? WHERE name = ?")) {
            ps.setString(1, s.getDescription());
            ps.setString(2, s.getName());
            ps.executeUpdate();
        }
    }
}
