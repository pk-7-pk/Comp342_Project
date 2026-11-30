import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Appointment {
    private String appointmentId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String reason;
    private AppointmentStatus status;
    private BookingChannel bookingChannel;
    private LocalDateTime arrivalTime;
    private String additionalNotes;
    private Patient patient;
    private HealthCareProfessional professional;
    private ClinicLocation location;
    private Service service;
    private TimeSlot slot;
    private Referral referral;

    public Appointment(Patient p, TimeSlot slot, Service sv, Referral r, String reason, BookingChannel channel) {
        this.appointmentId = IdGenerator.next("A", "appointment", "appointment_id");
        this.patient = p;
        this.slot = slot;
        this.service = sv;
        this.referral = r;
        this.reason = reason;
        this.bookingChannel = channel;
        this.professional = slot.getProfessional();
        this.location = slot.getLocation();
        this.startTime = LocalDateTime.of(slot.getDate(), slot.getStartTime());
        this.endTime = LocalDateTime.of(slot.getDate(), slot.getEndTime());
        this.status = AppointmentStatus.CONFIRMED;
    }

    private Appointment() {
    }

    //rebuilds an appointment that is already stored (keeps its id, status, arrival time and notes)
    public static Appointment restore(String id, Patient patient, TimeSlot slot, Service service, Referral referral,
                                      String reason, BookingChannel channel, AppointmentStatus status,
                                      LocalDateTime arrivalTime, String additionalNotes) {
        Appointment a = new Appointment();
        a.appointmentId = id;
        a.patient = patient;
        a.slot = slot;
        a.service = service;
        a.referral = referral;
        a.reason = reason;
        a.bookingChannel = channel;
        a.status = status;
        a.arrivalTime = arrivalTime;
        a.additionalNotes = additionalNotes;
        a.startTime = LocalDateTime.of(slot.getDate(), slot.getStartTime());
        a.endTime = LocalDateTime.of(slot.getDate(), slot.getEndTime());
        a.professional = slot.getProfessional();
        a.location = slot.getLocation();
        return a;
    }

    public boolean isOn(LocalDate date) {
        return startTime.toLocalDate().equals(date);
    }

    public boolean isCancelled() {
        return status == AppointmentStatus.CANCELLED;
    }

    public void markArrived(LocalDateTime time) {
        arrivalTime = time;
        status = AppointmentStatus.ARRIVED;
    }

    public void cancel() {
        status = AppointmentStatus.CANCELLED;
        slot.release();
    }

    public void close(String notes) {
        additionalNotes = notes;
        status = AppointmentStatus.COMPLETED;
    }

    public int getDurationMinutes() {
        return (int) Duration.between(startTime, endTime).toMinutes();
    }

    public String getReason() {
        return reason;
    }

    public BookingChannel getBookingChannel() {
        return bookingChannel;
    }

    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    public TimeSlot getSlot() {
        return slot;
    }

    public LocalDateTime getDateTime() {
        return startTime;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public String getAdditionalNotes() {
        return additionalNotes;
    }

    public Patient getPatient() {
        return patient;
    }

    public HealthCareProfessional getProfessional() {
        return professional;
    }

    public ClinicLocation getLocation() {
        return location;
    }

    public Service getService() {
        return service;
    }

    public Referral getReferral() {
        return referral;
    }
}