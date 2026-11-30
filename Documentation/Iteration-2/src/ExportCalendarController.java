import java.time.LocalDate;
import java.util.List;

public class ExportCalendarController {

    public int exportAppointmentsToICal(ExportFilter filterType, String filterValue, LocalDate startDate, String filePath) {
        ClinicSystem system = ClinicSystem.getInstance();

        if (filterType == ExportFilter.PROFESSIONAL && system.getProfessionals().findById(filterValue) == null) {
            System.out.println("Error: no professional with ID " + filterValue);
            return -1;
        }
        if (filterType == ExportFilter.PATIENT && system.getPatients().findById(filterValue) == null) {
            System.out.println("Error: no patient with ID " + filterValue);
            return -1;
        }
        if (filterType == ExportFilter.REFERRAL_TYPE && !isReferralType(filterValue)) {
            System.out.println("Error: unknown referral type " + filterValue);
            return -1;
        }
         if (!filePath.endsWith(".ics")) {
            filePath = filePath + ".ics";
        }

        if (startDate == null) {
            startDate = LocalDate.now();
        }

        List<Appointment> list = system.getAppointments().findForExport(filterType, filterValue, startDate);
        boolean includePatientNames = filterType != ExportFilter.PROFESSIONAL;

        CalendarExportGateway gateway = new ICalExportGateway();
        return gateway.export(list, includePatientNames, filePath);
    }

    private boolean isReferralType(String value) {
        for (ReferralType t : ReferralType.values()) {
            if (t.name().equals(value)) {
                return true;
            }
        }
        return false;
    }
}