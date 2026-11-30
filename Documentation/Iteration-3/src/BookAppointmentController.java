import java.util.List;

public class BookAppointmentController {
    private Patient patient;
    private Service service;
    private Referral referral;
    private BookingChannel channel;

    public void startBooking(String patientId, BookingChannel channel) {
        this.patient = ClinicSystem.getInstance().getPatients().findById(patientId);
        this.channel = channel;
        this.service = null;
        this.referral = null;
        if (patient == null) {
            System.out.println("Error: no patient with ID " + patientId);
        }
    }

    public void selectService(String serviceCode) {
        this.service = ClinicSystem.getInstance().getServices().findByCode(serviceCode);
        if (service == null) {
            System.out.println("Error: no service with code " + serviceCode);
        }
    }

    public void selectReferral(String referralId) {
        this.referral = ClinicSystem.getInstance().getReferrals().findById(referralId);
        if (referral == null) {
            System.out.println("Error: no referral with ID " + referralId);
        }
    }

    public List<TimeSlot> searchAvailability(AvailabilityQuery q) {
        return ClinicSystem.getInstance().getAvailability().search(q);
    }

    public Appointment confirmAppointment(String slotId, String reason) {
        ClinicSystem system = ClinicSystem.getInstance();
        TimeSlot slot = system.getAvailability().findSlot(slotId);
        if (slot == null || !slot.isAvailable()) {
            System.out.println("Error: slot " + slotId + " is not available.");
            return null;
        }
        if (service.isReferralRequired()) {
            if (referral == null || !referral.isActive() || !referral.belongsTo(patient)
                    || !referral.matches(slot.getProfessional())) {
                System.out.println("Error: this service needs a valid referral for this patient and professional.");
                return null;
            }
        }
        Appointment a = new Appointment(patient, slot, service, referral, reason, channel);
        try {
            //the referral, the slot and the appointment are saved together, or not at all
            Database.getInstance().inTransaction(() -> {
                if (service.isReferralRequired()) {
                    referral.markUsed();
                    system.getReferrals().update(referral);
                }
                slot.book();
                system.getAvailability().update(slot);
                system.getAppointments().add(a);
            });
        } catch (PersistenceException e) {
            slot.release();
            System.out.println("Error: could not book slot " + slotId + " (" + e.getMessage() + ")");
            return null;
        }
        return a;
    }

    public Patient getPatient() {
        return patient;
    }

    public Service getService() {
        return service;
    }
}