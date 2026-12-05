import java.util.HashMap;
import java.util.Map;

public class ReferralRegistry {
    private Map<String, Referral> referrals = new HashMap<String, Referral>();

    public Referral findById(String id) {
        return referrals.get(id);
    }

    public void add(Referral r) {
        referrals.put(r.getReferralId(), r);
    } }