import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ClinicMapper extends AbstractMapper<ClinicLocation> {
    protected String table() { return "clinic_location"; }
    protected String idColumn() { return "clinic_id"; }
    protected String idOf(ClinicLocation c) { return c.getClinicId(); }

    protected ClinicLocation load(ResultSet rs) throws SQLException {
        return new ClinicLocation(rs.getString("clinic_id"), rs.getString("name"), rs.getString("address"), rs.getString("phone_number"));
    }

    protected void insertRow(ClinicLocation c) throws SQLException {
        try (PreparedStatement ps = prepare("INSERT INTO clinic_location(clinic_id, name, address, phone_number) VALUES (?, ?, ?, ?)")) {
            ps.setString(1, c.getClinicId());
            ps.setString(2, c.getName());
            ps.setString(3, c.getAddress());
            ps.setString(4, c.getPhoneNumber());
            ps.executeUpdate();
        }
    }

    protected void updateRow(ClinicLocation c) throws SQLException {
        try (PreparedStatement ps = prepare("UPDATE clinic_location SET name = ?, address = ?, phone_number = ? WHERE clinic_id = ?")) {
            ps.setString(1, c.getName());
            ps.setString(2, c.getAddress());
            ps.setString(3, c.getPhoneNumber());
            ps.setString(4, c.getClinicId());
            ps.executeUpdate();
        }
    }
}
