import java.util.List;
public interface CalendarExportGateway {

    int export(List<Appointment> appointments, boolean includePatientNames, String filePath);
}