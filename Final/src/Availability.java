import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;


public class Availability {
    private String availabilityId;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private int slotLengthMinutes;
    private HealthCareProfessional professional;
    private ClinicLocation location;
    private RecurrencePattern pattern;
    private List<TimeSlot> slots = new ArrayList<TimeSlot>();

    public Availability(HealthCareProfessional professional, ClinicLocation location, LocalDate startDate, LocalDate endDate, RecurrencePattern pattern, LocalTime startTime, LocalTime endTime, int slotLengthMinutes) {
        this.availabilityId = IdGenerator.next("Avail.", "availability", "availability_id");
        this.professional = professional;
        this.location = location;
        this.startDate = startDate;
        this.endDate = endDate;
        this.pattern = pattern;
        this.startTime = startTime;
        this.endTime = endTime;
        this.slotLengthMinutes = slotLengthMinutes;
    }

    //used by the mapper to rebuild an object that is already stored (keeps its id)
    public Availability(String availabilityId, HealthCareProfessional professional, ClinicLocation location, LocalDate startDate, LocalDate endDate, RecurrencePattern pattern, LocalTime startTime, LocalTime endTime, int slotLengthMinutes) {
        this.availabilityId = availabilityId;
        this.professional = professional;
        this.location = location;
        this.startDate = startDate;
        this.endDate = endDate;
        this.pattern = pattern;
        this.startTime = startTime;
        this.endTime = endTime;
        this.slotLengthMinutes = slotLengthMinutes;
    }

    //here we generate the slots based on the availability information. We check each date in the range, and if it matches the recurrence pattern, we create slots for that day
    //cuts time window into slots of slotlengthminutes
    public List<TimeSlot> generateSlots() {
        slots = new ArrayList<TimeSlot>();
        LocalDate date = startDate;
        while (!date.isAfter(endDate)) {
            if (pattern.occursOn(date)) {
                LocalTime start = startTime;
                while (!start.plusMinutes(slotLengthMinutes).isAfter(endTime)) {
                    LocalTime end = start.plusMinutes(slotLengthMinutes);
                    TimeSlot slot = new TimeSlot(date, start, end, professional, location);
                    slots.add(slot);
                    start = end;
                }
            }
            date = date.plusDays(1);
        }
        return slots;
    }

    public String getAvailabilityId() {
        return availabilityId;
    }

    public List<TimeSlot> getSlots() {
        return slots;
    }

    public HealthCareProfessional getProfessional() {
        return professional;
    }

    public ClinicLocation getLocation() {
        return location;
    }

    public RecurrencePattern getPattern() {
        return pattern;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public int getSlotLengthMinutes() {
        return slotLengthMinutes;
    }

    public void setSlots(List<TimeSlot> slots) {
        this.slots = slots;
    }





}
