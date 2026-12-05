import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Appointment {
    private static int counter = 0;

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
        counter++;
        this.appointmentId = "A" + counter;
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