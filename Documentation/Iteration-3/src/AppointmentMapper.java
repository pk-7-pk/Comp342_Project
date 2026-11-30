import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

public class AppointmentMapper extends AbstractMapper<Appointment> {
    private final PatientMapper patients;
    private final ServiceMapper services;
    private final TimeSlotMapper slots;
    private final ReferralMapper referrals;

    public AppointmentMapper(PatientMapper patients, ServiceMapper services, TimeSlotMapper slots, ReferralMapper referrals) {
        this.referrals = referrals;
        this.patients = patients;
        this.services = services;
        this.slots = slots;
    }

    protected String table() { return "appointment"; }
    protected String idColumn() { return "appointment_id"; }
    protected String idOf(Appointment a) { return a.getAppointmentId(); }

    protected Appointment load(ResultSet rs) throws SQLException {
        String channel = rs.getString("booking_channel");
        String arrival = rs.getString("arrival_time");
        return Appointment.restore(rs.getString("appointment_id"), patients.findById(rs.getString("patient_id")),
                slots.findById(rs.getString("slot_id")), services.findById(rs.getString("service_code")),
                referrals.findById(rs.getString("referral_id")),
                rs.getString("reason"), channel == null ? null : BookingChannel.valueOf(channel),
                AppointmentStatus.valueOf(rs.getString("status")),
                arrival == null ? null : LocalDateTime.parse(arrival), rs.getString("additional_notes"));
    }

    protected void insertRow(Appointment a) throws SQLException {
        try (PreparedStatement ps = prepare("INSERT INTO appointment(appointment_id, patient_id, professional_id, clinic_id, service_code, slot_id, referral_id, start_time, end_time, reason, status, booking_channel, arrival_time, additional_notes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            ps.setString(1, a.getAppointmentId());
            ps.setString(2, a.getPatient().getPatientId());
            ps.setString(3, a.getProfessional().getProfessionalId());
            ps.setString(4, a.getLocation().getClinicId());
            ps.setString(5, a.getService() == null ? null : a.getService().getServiceCode().toUpperCase());
            ps.setString(6, a.getSlot().getSlotId());
            ps.setString(7, a.getReferral() == null ? null : a.getReferral().getReferralId());
            ps.setString(8, a.getStartTime().toString());
            ps.setString(9, a.getEndTime().toString());
            ps.setString(10, a.getReason());
            ps.setString(11, a.getStatus().name());
            ps.setString(12, a.getBookingChannel() == null ? null : a.getBookingChannel().name());
            ps.setString(13, a.getArrivalTime() == null ? null : a.getArrivalTime().toString());
            ps.setString(14, a.getAdditionalNotes());
            ps.executeUpdate();
        }
    }

    protected void updateRow(Appointment a) throws SQLException {
        try (PreparedStatement ps = prepare("UPDATE appointment SET reason = ?, status = ?, booking_channel = ?, arrival_time = ?, additional_notes = ? WHERE appointment_id = ?")) {
            ps.setString(1, a.getReason());
            ps.setString(2, a.getStatus().name());
            ps.setString(3, a.getBookingChannel() == null ? null : a.getBookingChannel().name());
            ps.setString(4, a.getArrivalTime() == null ? null : a.getArrivalTime().toString());
            ps.setString(5, a.getAdditionalNotes());
            ps.setString(6, a.getAppointmentId());
            ps.executeUpdate();
        }
    }
}
