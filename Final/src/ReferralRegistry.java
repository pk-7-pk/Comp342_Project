import java.util.List;

public class ReferralRegistry {
    private ReferralMapper mapper = Mappers.referrals;

    public Referral findById(String id) {
        return mapper.findById(id);
    }

    public void add(Referral r) {
        mapper.save(r);
    }

    //call after changing a referral (for example marking it used) to save the change
    public void update(Referral r) {
        mapper.save(r);
    }

    public List<Referral> findAll() {
        return mapper.findAll();
    }
}
