public class ServiceCatalog {
    private ServiceMapper mapper = Mappers.services;

    public Service findByCode(String code) {
        return mapper.findById(code.toUpperCase());
    }

    public void add(Service s) {
        mapper.save(s);
    }
}
