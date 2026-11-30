public class ClinicRegistry {
    private ClinicMapper mapper = Mappers.clinics;

    public ClinicLocation findById(String id) {
        return mapper.findById(id);
    }

    public void add(ClinicLocation c) {
        mapper.save(c);
    }
}
