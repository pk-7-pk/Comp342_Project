import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

//A professional is one row in "professional" plus one row per specialty in the association table
//"professional_specialty" (many-to-many).
public class ProfessionalMapper extends AbstractMapper<HealthCareProfessional> {
    private final SpecialtyMapper specialties;

    public ProfessionalMapper(SpecialtyMapper specialties) {
        this.specialties = specialties;
    }

    protected String table() { return "professional"; }
    protected String idColumn() { return "professional_id"; }
    protected String idOf(HealthCareProfessional h) { return h.getProfessionalId(); }

    protected HealthCareProfessional load(ResultSet rs) throws SQLException {
        HealthCareProfessional h = new HealthCareProfessional(rs.getString("professional_id"), rs.getString("title"),
                rs.getString("first_name"), rs.getString("last_name"), rs.getString("license_number"));
        try (PreparedStatement ps = prepare("SELECT specialty_name FROM professional_specialty WHERE professional_id = ? ORDER BY rowid")) {
            ps.setString(1, h.getProfessionalId());
            try (ResultSet links = ps.executeQuery()) {
                while (links.next()) {
                    h.addSpecialty(specialties.findById(links.getString(1)));
                }
            }
        }
        return h;
    }

    protected void insertRow(HealthCareProfessional h) throws SQLException {
        try (PreparedStatement ps = prepare("INSERT INTO professional(professional_id, title, first_name, last_name, license_number) VALUES (?, ?, ?, ?, ?)")) {
            ps.setString(1, h.getProfessionalId());
            ps.setString(2, h.getTitle());
            ps.setString(3, h.getFirstName());
            ps.setString(4, h.getLastName());
            ps.setString(5, h.getLicenseNumber());
            ps.executeUpdate();
        }
        saveSpecialties(h);
    }

    protected void updateRow(HealthCareProfessional h) throws SQLException {
        try (PreparedStatement ps = prepare("UPDATE professional SET title = ?, first_name = ?, last_name = ?, license_number = ? WHERE professional_id = ?")) {
            ps.setString(1, h.getTitle());
            ps.setString(2, h.getFirstName());
            ps.setString(3, h.getLastName());
            ps.setString(4, h.getLicenseNumber());
            ps.setString(5, h.getProfessionalId());
            ps.executeUpdate();
        }
        saveSpecialties(h);
    }

    //rewrite the association rows so they match the object's list of specialties
    private void saveSpecialties(HealthCareProfessional h) throws SQLException {
        try (PreparedStatement del = prepare("DELETE FROM professional_specialty WHERE professional_id = ?")) {
            del.setString(1, h.getProfessionalId());
            del.executeUpdate();
        }
        List<Specialty> list = h.getSpecialties();
        for (Specialty s : list) {
            if (specialties.findById(s.getName()) == null) {
                specialties.save(s);
            }
            try (PreparedStatement ins = prepare("INSERT INTO professional_specialty(professional_id, specialty_name) VALUES (?, ?)")) {
                ins.setString(1, h.getProfessionalId());
                ins.setString(2, s.getName());
                ins.executeUpdate();
            }
        }
    }
}
