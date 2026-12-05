import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ICalExportGateway implements CalendarExportGateway {
    private static final DateTimeFormatter ICS_TIME = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");

    public int export(List<Appointment> appointments, boolean includePatientNames, String filePath) {
        try {
            PrintWriter writer = new PrintWriter(filePath, "UTF-8");
            writeLine(writer, "BEGIN:VCALENDAR");
            writeLine(writer, "VERSION:2.0");
            writeLine(writer, "PRODID:-//SOEN342 Clinic//Appointment Export//EN");
            writeLine(writer, "CALSCALE:GREGORIAN");
            for (Appointment a : appointments) {
                writeEvent(writer, a, includePatientNames);
            }
            writeLine(writer, "END:VCALENDAR");
            writer.close();
        } catch (IOException e) {
            System.out.println("Could not write file: " + filePath);
            return -1;
        }
        return appointments.size();
    }

    private void writeEvent(PrintWriter writer, Appointment a, boolean includePatientNames) {
        HealthCareProfessional hp = a.getProfessional();
        String summary = "Appointment";
        if (a.getService() != null) {
            summary = a.getService().getName();
        }
        if (includePatientNames) {
            summary = summary + " - " + a.getPatient().getFullName();
        }
        String description = "With " + hp.getTitle() + " " + hp.getFirstName() + " " + hp.getLastName();

        writeLine(writer, "BEGIN:VEVENT");
        writeLine(writer, "UID:" + a.getAppointmentId() + "@soen342-clinic");
        writeLine(writer, "DTSTAMP:" + LocalDateTime.now().format(ICS_TIME));
        writeLine(writer, "DTSTART:" + a.getStartTime().format(ICS_TIME));
        writeLine(writer, "DTEND:" + a.getEndTime().format(ICS_TIME));
        writeLine(writer, "SUMMARY:" + escape(summary));
        writeLine(writer, "DESCRIPTION:" + escape(description));
        if (a.getLocation() != null) {
            writeLine(writer, "LOCATION:" + escape(a.getLocation().getName()));
        }
        writeLine(writer, "END:VEVENT");
    }

    private void writeLine(PrintWriter writer, String line) {
        writer.print(line + "\r\n");
    }

    private String escape(String text) {
        return text.replace("\\", "\\\\").replace(",", "\\,").replace(";", "\\;");
    }
}