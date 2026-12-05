import java.util.ArrayList;
import java.util.List;

public class AvailabilityRegistry {
    private AvailabilityMapper availabilities = Mappers.availabilities;
    private TimeSlotMapper slots = Mappers.slots;

    //saves the availability together with all the slots it generated
    public void addAvailability(Availability a) {
        availabilities.save(a);
    }

    //a slot that does not belong to an Availability (imported from CSV)
    public void addSlot(TimeSlot s) {
        slots.save(s);
    }

    //call after a slot changed (booked / released) to save its new status
    public void update(TimeSlot s) {
        slots.save(s);
    }

    public TimeSlot findSlot(String id) {
        return slots.findById(id);
    }

    public List<TimeSlot> search(AvailabilityQuery q) {
        List<TimeSlot> result = new ArrayList<TimeSlot>();
        for (TimeSlot slot : slots.findAll()) {
            if (slot.isAvailable() && q.matches(slot)) {
                result.add(slot);
            }
        }
        return result;
    }

    public List<TimeSlot> getAllSlots() {
        return slots.findAll();
    }
}
