import java.util.ArrayList;
import java.util.List;

public class CsvController {

    public int importAvailability(String filePath) {
        AvailabilityCsvImporter importer = new AvailabilityCsvImporter();
        List<TimeSlot> imported = new ArrayList<TimeSlot>();
        //a file is imported completely or not at all
        Database.getInstance().inTransaction(() -> {
            List<TimeSlot> slots = importer.read(filePath);
            for (TimeSlot slot : slots) {
                ClinicSystem.getInstance().getAvailability().addSlot(slot);
            }
            imported.addAll(slots);
        });
        return imported.size();
    }

    public void exportAvailability(String filePath) {
        AvailabilityCsvExporter exporter = new AvailabilityCsvExporter();
        List<TimeSlot> slots = ClinicSystem.getInstance().getAvailability().getAllSlots();
        exporter.write(filePath, slots);
    } }