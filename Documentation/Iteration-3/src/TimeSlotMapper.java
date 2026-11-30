import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;

public class TimeSlotMapper extends AbstractMapper<TimeSlot> {
    private final ProfessionalMapper professionals;
    private final ClinicMapper clinics;

    public TimeSlotMapper(ProfessionalMapper professionals, ClinicMapper clinics) {
        this.professionals = professionals;
        this.clinics = clinics;
    }

    protected String table() { return "time_slot"; }
    protected String idColumn() { return "slot_id"; }
    protected String idOf(TimeSlot s) { return s.getSlotId(); }

    protected TimeSlot load(ResultSet rs) throws SQLException {
        return new TimeSlot(rs.getString("slot_id"), LocalDate.parse(rs.getString("slot_date")),
                LocalTime.parse(rs.getString("start_time")), LocalTime.parse(rs.getString("end_time")),
                SlotStatus.valueOf(rs.getString("status")),
                professionals.findById(rs.getString("professional_id")), clinics.findById(rs.getString("clinic_id")));
    }

    //a slot created by an Availability belongs to it (foreign key); a slot imported from CSV belongs to none
    public void save(TimeSlot s, String availabilityId) {
        try {
            if (loaded.containsKey(s.getSlotId())) {
                updateRow(s);
            } else {
                insertRow(s, availabilityId);
                loaded.put(s.getSlotId(), s);
            }
        } catch (SQLException e) {
            throw new PersistenceException("Could not save to time_slot: " + e.getMessage(), e);
        }
    }

    protected void insertRow(TimeSlot s) throws SQLException {
        insertRow(s, null);
    }

    private void insertRow(TimeSlot s, String availabilityId) throws SQLException {
        try (PreparedStatement ps = prepare("INSERT INTO time_slot(slot_id, availability_id, professional_id, clinic_id, slot_date, start_time, end_time, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) {
            ps.setString(1, s.getSlotId());
            ps.setString(2, availabilityId);
            ps.setString(3, s.getProfessional().getProfessionalId());
            ps.setString(4, s.getLocation().getClinicId());
            ps.setString(5, s.getDate().toString());
            ps.setString(6, s.getStartTime().toString());
            ps.setString(7, s.getEndTime().toString());
            ps.setString(8, s.getStatus().name());
            ps.executeUpdate();
        }
    }

    protected void updateRow(TimeSlot s) throws SQLException {
        try (PreparedStatement ps = prepare("UPDATE time_slot SET status = ? WHERE slot_id = ?")) {
            ps.setString(1, s.getStatus().name());
            ps.setString(2, s.getSlotId());
            ps.executeUpdate();
        }
    }
}
