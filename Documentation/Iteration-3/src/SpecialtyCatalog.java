public class SpecialtyCatalog {
    private SpecialtyMapper mapper = Mappers.specialties;

    public Specialty findByName(String name) {
        return mapper.findById(name);
    }

    public void add(Specialty s) {
        mapper.save(s);
    }
}
