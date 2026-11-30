import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class ReferralMapper extends AbstractMapper<Referral> {
    private final PatientMapper patients;
    private final ProfessionalMapper professionals;
    private final SpecialtyMapper specialties;

    public ReferralMapper(PatientMapper patients, ProfessionalMapper professionals, SpecialtyMapper specialties) {
        this.patients = patients;
        this.professionals = professionals;
        this.specialties = specialties;
    }

    protected String table() { return "referral"; }
    protected String idColumn() { return "referral_id"; }
    protected String idOf(Referral r) { return r.getReferralId(); }

    protected Referral load(ResultSet rs) throws SQLException {
        return new Referral(rs.getString("referral_id"), patients.findById(rs.getString("patient_id")),
                professionals.findById(rs.getString("issuer_id")), specialties.findById(rs.getString("requested_specialty")),
                professionals.findById(rs.getString("requested_professional_id")),
                ReferralType.valueOf(rs.getString("type")), rs.getString("clinical_reason"), rs.getInt("priority"),
                LocalDate.parse(rs.getString("date_issued")), ReferralStatus.valueOf(rs.getString("status")));
    }

    protected void insertRow(Referral r) throws SQLException {
        try (PreparedStatement ps = prepare("INSERT INTO referral(referral_id, type, clinical_reason, priority, date_issued, status, patient_id, issuer_id, requested_specialty, requested_professional_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            ps.setString(1, r.getReferralId());
            ps.setString(2, r.getType().name());
            ps.setString(3, r.getClinicalReason());
            ps.setInt(4, r.getPriority());
            ps.setString(5, r.getDateIssued().toString());
            ps.setString(6, r.getStatus().name());
            ps.setString(7, r.getPatient().getPatientId());
            ps.setString(8, r.getIssuer().getProfessionalId());
            ps.setString(9, r.getRequestedSpecialty() == null ? null : r.getRequestedSpecialty().getName());
            ps.setString(10, r.getRequestedProfessional() == null ? null : r.getRequestedProfessional().getProfessionalId());
            ps.executeUpdate();
        }
    }

    //only the status changes after a referral is issued (ACTIVE -> USED / EXPIRED)
    protected void updateRow(Referral r) throws SQLException {
        try (PreparedStatement ps = prepare("UPDATE referral SET status = ? WHERE referral_id = ?")) {
            ps.setString(1, r.getStatus().name());
            ps.setString(2, r.getReferralId());
            ps.executeUpdate();
        }
    }
}
