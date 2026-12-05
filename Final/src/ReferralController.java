public class ReferralController {
    private HealthCareProfessional issuer;
    private Patient patient;
    private Specialty specialty;
    private HealthCareProfessional professional;
    private ReferralType type;
    private String clinicalReason;
    private int priority;

    public void startConsultationRequest(String issuerId, String patientId) {
        ClinicSystem system = ClinicSystem.getInstance();
        this.issuer = system.getProfessionals().findById(issuerId);
        this.patient = system.getPatients().findById(patientId);
        this.specialty = null;
        this.professional = null;
    }

    public void specifyRecipient(String specialty, String professionalId) {
        ClinicSystem system = ClinicSystem.getInstance();
        if (specialty != null) {
            this.specialty = system.getSpecialties().findByName(specialty);
        }
        if (professionalId != null) {
            this.professional = system.getProfessionals().findById(professionalId);
        }
    }

    public void enterReferralDetails(ReferralType type, String clinicalReason, int priority) {
        this.type = type;
        this.clinicalReason = clinicalReason;
        this.priority = priority;
    }

    public Referral submitConsultationRequest() {
        if (issuer == null || patient == null) {
            System.out.println("Error: unknown physician or patient.");
            return null;
        }
        if (specialty == null && professional == null) {
            System.out.println("Error: a specialty or a professional must be requested.");
            return null;
        }
        if (clinicalReason == null || clinicalReason.isEmpty()) {
            System.out.println("Error: the clinical reason is missing.");
            return null;
        }
        Referral r = new Referral(patient, issuer, specialty, professional, type, clinicalReason, priority);
        ClinicSystem.getInstance().getReferrals().add(r);
        return r;
    } }