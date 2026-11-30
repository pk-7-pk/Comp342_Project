import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RegisterArrivalController {
    private Patient patient;

    public List<Appointment> findTodaysAppointments(String patientId) {
        ClinicSystem system = ClinicSystem.getInstance();
        this.patient = system.getPatients().findById(patientId);
        if (patient == null) {
            System.out.println("Error: no patient with ID " + patientId);
            return new ArrayList<Appointment>();
        }
        return system.getAppointments().findForPatientOn(patient, LocalDate.now());
    }

    public void registerArrival(String appointmentId) {
        Appointment a = ClinicSystem.getInstance().getAppointments().findById(appointmentId);
        if (a != null && a.getPatient() == patient && a.isOn(LocalDate.now())
                && a.getStatus() == AppointmentStatus.CONFIRMED) {
            a.markArrived(LocalDateTime.now());
            ClinicSystem.getInstance().getAppointments().update(a);
            System.out.println("Arrival registered for " + patient.getFullName() + ".");
        } else {
            System.out.println("Error: appointment " + appointmentId + " cannot be registered.");
        }
    }
}