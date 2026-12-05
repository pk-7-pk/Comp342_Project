import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AppointmentBook {
    private Map<String, Appointment> appointments = new LinkedHashMap<String, Appointment>();

    public Appointment findById(String id) {
        return appointments.get(id);
    }

    public void add(Appointment a) {
        appointments.put(a.getAppointmentId(), a);
    }

    public List<Appointment> findForPatientOn(Patient p, LocalDate d) {
        List<Appointment> result = new ArrayList<Appointment>();
        for (Appointment a : appointments.values()) {
            if (a.getPatient() == p && a.isOn(d)) {
                result.add(a);
            }
        }
        return result;
    }

    public List<Appointment> findArrivedOn(LocalDate d) {
        List<Appointment> result = new ArrayList<Appointment>();
        for (Appointment a : appointments.values()) {
            if (a.isOn(d) && a.getStatus() == AppointmentStatus.ARRIVED) {
                result.add(a);
            }
        }
        return result;
    }

    public List<Appointment> findForExport(ExportFilter filterType, String filterValue, LocalDate startDate) {
        List<Appointment> result = new ArrayList<Appointment>();
        for (Appointment a : appointments.values()) {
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