import java.util.List;

public class ProfessionalRegistry {
    private ProfessionalMapper mapper = Mappers.professionals;

    public HealthCareProfessional findById(String id) {
        return mapper.findById(id);
    }

    public HealthCareProfessional findByName(String first, String last) {
        for (HealthCareProfessional hp : mapper.findAll()) {
            if (hp.getFirstName().equalsIgnoreCase(first) && hp.getLastName().equalsIgnoreCase(last)) {
                return hp;
            }
        }
        return null;
    }

    public void add(HealthCareProfessional hp) {
        mapper.save(hp);
    }

    //call after changing a professional (for example adding a specialty) to save the change
    public void update(HealthCareProfessional hp) {
        mapper.save(hp);
    }

    public List<HealthCareProfessional> findAll() {
        return mapper.findAll();
    }
}
