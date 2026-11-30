import java.time.LocalDate;
import java.util.List;

public class CloseAppointmentController {

    public List<Appointment> listTodaysAppointments() {
        return ClinicSystem.getInstance().getAppointments().findArrivedOn(LocalDate.now());
    }

    public void closeAppointment(String appointmentId, String additionalNotes) {
        Appointment a = ClinicSystem.getInstance().getAppointments().findById(appointmentId);
        if (a != null && a.getStatus() == AppointmentStatus.ARRIVED) {
            a.close(additionalNotes);
            ClinicSystem.getInstance().getAppointments().update(a);
            System.out.println("Appointment " + appointmentId + " closed.");
        } else {
            System.out.println("Error: appointment " + appointmentId + " cannot be closed (the patient must have arrived).");
        }
    }
}