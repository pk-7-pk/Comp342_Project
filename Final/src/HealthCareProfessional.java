import java.util.ArrayList;
import java.util.List;

public class HealthCareProfessional {
    

    private String professionalId;
    private String title;
    private String firstName;
    private String lastName;
    private String licenseNumber;
    private List<Specialty> specialties = new ArrayList<Specialty>();


    public HealthCareProfessional(String title, String firstName, String lastName, String licenseNumber) {
        this.professionalId = IdGenerator.next("P", "professional", "professional_id");
        this.title = title;
        this.firstName = firstName;
        this.lastName = lastName;
        this.licenseNumber = licenseNumber;
    }

    //used by the mapper to rebuild an object that is already stored (keeps its id)
    public HealthCareProfessional(String professionalId, String title, String firstName, String lastName, String licenseNumber) {
        this.professionalId = professionalId;
        this.title = title;
        this.firstName = firstName;
        this.lastName = lastName;
        this.licenseNumber = licenseNumber;
    }

    public boolean hasSpecialty(Specialty s) {
        return specialties.contains(s);
    }

    public void addSpecialty(Specialty s) {
        specialties.add(s);
    }

    public String getProfessionalId() {
        return professionalId;
    }

    public String getTitle() {
        return title;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public List<Specialty> getSpecialties() {
        return specialties;
    }

}
