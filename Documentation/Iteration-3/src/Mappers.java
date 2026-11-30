//One shared instance of each mapper, so there is exactly one Identity Map per table.
public class Mappers {
    public static final SpecialtyMapper specialties = new SpecialtyMapper();
    public static final PatientMapper patients = new PatientMapper();
    public static final ClinicMapper clinics = new ClinicMapper();
    public static final ServiceMapper services = new ServiceMapper();
    public static final ProfessionalMapper professionals = new ProfessionalMapper(specialties);
    public static final TimeSlotMapper slots = new TimeSlotMapper(professionals, clinics);
    public static final AvailabilityMapper availabilities = new AvailabilityMapper(professionals, clinics, slots);
    public static final ReferralMapper referrals = new ReferralMapper(patients, professionals, specialties);
    public static final AppointmentMapper appointments = new AppointmentMapper(patients, services, slots, referrals);
}
