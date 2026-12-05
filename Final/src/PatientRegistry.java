import java.util.List;

//Registries keep the same methods as in the Proof of Concept, but now read and write the database through the mappers.
public class PatientRegistry {
    private PatientMapper mapper = Mappers.patients;

    public Patient findById(String id) {
        return mapper.findById(id);
    }

    public void add(Patient p) {
        mapper.save(p);
    }

    public List<Patient> findAll() {
        return mapper.findAll();
    }
}
