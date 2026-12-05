//fee and isInsured were removed in Iteration 3 (payments are out of scope, see the project description)
public class Service {
    private String serviceCode;
    private String name;
    private boolean requiresReferral;
    private int defaultDurationMinutes;

    public Service(String serviceCode, String name, boolean requiresReferral, int defaultDurationMinutes) {
        this.serviceCode = serviceCode;
        this.name = name;
        this.requiresReferral = requiresReferral;
        this.defaultDurationMinutes = defaultDurationMinutes;
    }

    public boolean isReferralRequired() {
        return requiresReferral;
    }

    public int getDefaultDuration() {
        return defaultDurationMinutes;
    }

    public String getServiceCode() {
        return serviceCode;
    }

    public String getName() {
        return name;
    }
}
