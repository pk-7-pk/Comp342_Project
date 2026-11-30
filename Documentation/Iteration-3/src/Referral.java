import java.time.LocalDate;


public class Referral {
    private String referralId;
    private ReferralType type;
    private String clinicalReason;
    private int priority;
    private LocalDate dateIssued;
    private ReferralStatus status;
    private Patient patient;
    private HealthCareProfessional issuer;
    private Specialty requestedSpecialty;
    private HealthCareProfessional requestedProfessional;

    public Referral(Patient patient, HealthCareProfessional issuer, Specialty requestedSpecialty, HealthCareProfessional requestedProfessional, ReferralType type, String clinicalReason, int priority) {
        this.referralId = IdGenerator.next("R", "referral", "referral_id");
        this.patient = patient;
        this.issuer = issuer;
        this.requestedSpecialty = requestedSpecialty;
        this.requestedProfessional = requestedProfessional;
        this.type = type;
        this.clinicalReason = clinicalReason;
        this.priority = priority;
        this.dateIssued = LocalDate.now();
        this.status = ReferralStatus.ACTIVE;
    }

    //used by the mapper to rebuild a referral that is already stored (keeps its id, date and status)
    public Referral(String referralId, Patient patient, HealthCareProfessional issuer, Specialty requestedSpecialty, HealthCareProfessional requestedProfessional, ReferralType type, String clinicalReason, int priority, LocalDate dateIssued, ReferralStatus status) {
        this.referralId = referralId;
        this.patient = patient;
        this.issuer = issuer;
        this.requestedSpecialty = requestedSpecialty;
        this.requestedProfessional = requestedProfessional;
        this.type = type;
        this.clinicalReason = clinicalReason;
        this.priority = priority;
        this.dateIssued = dateIssued;
        this.status = status;
    }

    public boolean isActive() {
        return status == ReferralStatus.ACTIVE;
    }

    public boolean belongsTo(Patient p) {
        return patient == p;
    }

    public boolean matches(HealthCareProfessional hp) {
        if (requestedProfessional != null) {
            return requestedProfessional == hp;
        }
        return hp.hasSpecialty(requestedSpecialty);
    }

    public void markUsed() {
        status = ReferralStatus.USED;
    }

    public String getReferralId() {
        return referralId;
    }

    public ReferralType getType() {
        return type;
    }

    public ReferralStatus getStatus() {
        return status;
    }

    public String getClinicalReason() {
        return clinicalReason;
    }

    public int getPriority() {
        return priority;
    }

    public LocalDate getDateIssued() {
        return dateIssued;
    }

    public Patient getPatient() {
        return patient;
    }

    public HealthCareProfessional getIssuer() {
        return issuer;
    }

    public Specialty getRequestedSpecialty() {
        return requestedSpecialty;
    }

    public HealthCareProfessional getRequestedProfessional() {
        return requestedProfessional;
    }




}
