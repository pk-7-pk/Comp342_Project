import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AppointmentBook {
    private AppointmentMapper mapper = Mappers.appointments;

    public Appointment findById(String id) {
        return mapper.findById(id);
    }

    public void add(Appointment a) {
        mapper.save(a);
    }

    //call after changing an appointment (arrival, closing, cancelling...) to save the change
    public void update(Appointment a) {
        mapper.save(a);
    }

    public List<Appointment> findAll() {
        return mapper.findAll();
    }

    public List<Appointment> findForPatientOn(Patient p, LocalDate d) {
        List<Appointment> result = new ArrayList<Appointment>();
        for (Appointment a : mapper.findAll()) {
            if (a.getPatient() == p && a.isOn(d)) {
                result.add(a);
            }
        }
        return result;
    }

    public List<Appointment> findArrivedOn(LocalDate d) {
        List<Appointment> result = new ArrayList<Appointment>();
        for (Appointment a : mapper.findAll()) {
            if (a.isOn(d) && a.getStatus() == AppointmentStatus.ARRIVED) {
                result.add(a);
            }
        }
        return result;
    }

    public List<Appointment> findForExport(ExportFilter filterType, String filterValue, LocalDate startDate) {
        List<Appointment> result = new ArrayList<Appointment>();
        for (Appointment a : mapper.findAll()) {
            if (a.isCancelled() || a.getStartTime().toLocalDate().isBefore(startDate)) {
                continue;
            }
            if (filterType == ExportFilter.PROFESSIONAL
                    && a.getProfessional().getProfessionalId().equals(filterValue)) {
                result.add(a);
            } else if (filterType == ExportFilter.PATIENT
                    && a.getPatient().getPatientId().equals(filterValue)) {
                result.add(a);
            } else if (filterType == ExportFilter.REFERRAL_TYPE && a.getReferral() != null
                    && a.getReferral().getType().name().equals(filterValue)) {
                result.add(a);
            }
        }
        return result;
    }
}