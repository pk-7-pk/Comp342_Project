import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ServiceMapper extends AbstractMapper<Service> {
    protected String table() { return "service"; }
    protected String idColumn() { return "service_code"; }
    protected String idOf(Service s) { return s.getServiceCode(); }
    protected String key(String id) { return id.toUpperCase(); } //service codes are looked up in upper case

    protected Service load(ResultSet rs) throws SQLException {
        return new Service(rs.getString("service_code"), rs.getString("name"),
                rs.getInt("requires_referral") == 1, rs.getInt("default_duration_minutes"));
    }

    protected void insertRow(Service s) throws SQLException {
        try (PreparedStatement ps = prepare("INSERT INTO service(service_code, name, requires_referral, default_duration_minutes) VALUES (?, ?, ?, ?)")) {
            ps.setString(1, s.getServiceCode().toUpperCase());
            ps.setString(2, s.getName());
            ps.setInt(3, s.isReferralRequired() ? 1 : 0);
            ps.setInt(4, s.getDefaultDuration());
            ps.executeUpdate();
        }
    }

    protected void updateRow(Service s) throws SQLException {
        try (PreparedStatement ps = prepare("UPDATE service SET name = ?, requires_referral = ?, default_duration_minutes = ? WHERE service_code = ?")) {
            ps.setString(1, s.getName());
            ps.setInt(2, s.isReferralRequired() ? 1 : 0);
            ps.setInt(3, s.getDefaultDuration());
            ps.setString(4, s.getServiceCode().toUpperCase());
            ps.executeUpdate();
        }
    }
}
