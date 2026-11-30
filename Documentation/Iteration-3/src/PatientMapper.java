import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class PatientMapper extends AbstractMapper<Patient> {
    protected String table() { return "patient"; }
    protected String idColumn() { return "patient_id"; }
    protected String idOf(Patient p) { return p.getPatientId(); }

    protected Patient load(ResultSet rs) throws SQLException {
        String dob = rs.getString("date_of_birth");
        return new Patient(rs.getString("patient_id"), rs.getString("first_name"), rs.getString("last_name"),
                dob == null ? null : LocalDate.parse(dob), rs.getString("phone_number"), rs.getString("ramq_number"));
    }

    protected void insertRow(Patient p) throws SQLException {
        try (PreparedStatement ps = prepare("INSERT INTO patient(patient_id, first_name, last_name, date_of_birth, phone_number, ramq_number) VALUES (?, ?, ?, ?, ?, ?)")) {
            ps.setString(1, p.getPatientId());
            ps.setString(2, p.getFirstName());
            ps.setString(3, p.getLastName());
            ps.setString(4, p.getDateOfBirth() == null ? null : p.getDateOfBirth().toString());
            ps.setString(5, p.getPhoneNumber());
            ps.setString(6, p.getRamqNumber());
            ps.executeUpdate();
        }
    }

    protected void updateRow(Patient p) throws SQLException {
        try (PreparedStatement ps = prepare("UPDATE patient SET first_name = ?, last_name = ?, date_of_birth = ?, phone_number = ?, ramq_number = ? WHERE patient_id = ?")) {
            ps.setString(1, p.getFirstName());
            ps.setString(2, p.getLastName());
            ps.setString(3, p.getDateOfBirth() == null ? null : p.getDateOfBirth().toString());
            ps.setString(4, p.getPhoneNumber());
            ps.setString(5, p.getRamqNumber());
            ps.setString(6, p.getPatientId());
            ps.executeUpdate();
        }
    }
}
