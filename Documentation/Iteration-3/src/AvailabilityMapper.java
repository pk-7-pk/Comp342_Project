import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

//An Availability is one row. Its RecurrencePattern is stored inside that row (Embedded Value: frequency,
//days_of_week, day_of_month). Its time slots are rows of time_slot pointing back with availability_id (Foreign Key Mapping).
public class AvailabilityMapper extends AbstractMapper<Availability> {
    private final ProfessionalMapper professionals;
    private final ClinicMapper clinics;
    private final TimeSlotMapper slots;

    public AvailabilityMapper(ProfessionalMapper professionals, ClinicMapper clinics, TimeSlotMapper slots) {
        this.professionals = professionals;
        this.clinics = clinics;
        this.slots = slots;
    }

    protected String table() { return "availability"; }
    protected String idColumn() { return "availability_id"; }
    protected String idOf(Availability a) { return a.getAvailabilityId(); }

    protected Availability load(ResultSet rs) throws SQLException {
        Set<DayOfWeek> days = EnumSet.noneOf(DayOfWeek.class);
        String stored = rs.getString("days_of_week");
        if (!stored.isEmpty()) {
            for (String d : stored.split(",")) {
                days.add(DayOfWeek.valueOf(d));
            }
        }
        RecurrencePattern pattern = new RecurrencePattern(Frequency.valueOf(rs.getString("frequency")), days, rs.getInt("day_of_month"));
        Availability a = new Availability(rs.getString("availability_id"),
                professionals.findById(rs.getString("professional_id")), clinics.findById(rs.getString("clinic_id")),
                LocalDate.parse(rs.getString("start_date")), LocalDate.parse(rs.getString("end_date")), pattern,
                LocalTime.parse(rs.getString("start_time")), LocalTime.parse(rs.getString("end_time")),
                rs.getInt("slot_length_minutes"));

        List<TimeSlot> mine = new ArrayList<TimeSlot>();
        try (PreparedStatement ps = prepare("SELECT slot_id FROM time_slot WHERE availability_id = ? ORDER BY rowid")) {
            ps.setString(1, a.getAvailabilityId());
            try (ResultSet ids = ps.executeQuery()) {
                while (ids.next()) {
                    mine.add(slots.findById(ids.getString(1)));
                }
            }
        }
        a.setSlots(mine);
        return a;
    }

    protected void insertRow(Availability a) throws SQLException {
        RecurrencePattern p = a.getPattern();
        StringBuilder days = new StringBuilder();
        for (DayOfWeek d : p.getDaysOfWeek()) {
            if (days.length() > 0) {
                days.append(",");
            }
            days.append(d.name());
        }
        try (PreparedStatement ps = prepare("INSERT INTO availability(availability_id, professional_id, clinic_id, start_date, end_date, start_time, end_time, slot_length_minutes, frequency, days_of_week, day_of_month) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            ps.setString(1, a.getAvailabilityId());
            ps.setString(2, a.getProfessional().getProfessionalId());
            ps.setString(3, a.getLocation().getClinicId());
            ps.setString(4, a.getStartDate().toString());
            ps.setString(5, a.getEndDate().toString());
            ps.setString(6, a.getStartTime().toString());
            ps.setString(7, a.getEndTime().toString());
            ps.setInt(8, a.getSlotLengthMinutes());
            ps.setString(9, p.getFrequency().name());
            ps.setString(10, days.toString());
            ps.setInt(11, p.getDayOfMonth());
            ps.executeUpdate();
        }
        for (TimeSlot s : a.getSlots()) {
            slots.save(s, a.getAvailabilityId());
        }
    }

    //an availability does not change after it is made; only its slots do, and those are saved by TimeSlotMapper
    protected void updateRow(Availability a) throws SQLException {
        for (TimeSlot s : a.getSlots()) {
            slots.save(s, a.getAvailabilityId());
        }
    }
}
