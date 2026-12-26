package ph.com.guanzongroup.cas.clt.hook;

import java.util.List;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import org.json.simple.JSONObject;

/**
 * Told when a supplier accreditation is closed (approved), inside the same
 * database transaction, so another module can add its own records without
 * cas-clt depending on it.
 *
 * <p>
 * cas-fund implements this to create the Payee rows (what cas-client did
 * itself, which made cas-client depend on cas-cashflow). Register an
 * implementation in
 * {@code META-INF/services/ph.com.guanzongroup.cas.clt.hook.ClientAccreditationListener};
 * cas-clt finds it with ServiceLoader. An error result rolls the whole
 * accreditation back.</p>
 */
public interface ClientAccreditationListener {

    /**
     * The accredited supplier and the contact persons marked as payee
     * (cPayeexxx = 1). Return {"result":"success"} or an error with
     * "message".
     */
    JSONObject onAccredited(GRiderCAS foApp, AccreditedClient foClient) throws Exception;

    /** What a listener gets: the supplier and its payee contact persons. */
    final class AccreditedClient {

        private final String clientId;
        private final String companyName;
        private final List<PayeeContact> payeeContacts;

        public AccreditedClient(String fsClientId, String fsCompanyName, List<PayeeContact> faPayeeContacts) {
            clientId = fsClientId;
            companyName = fsCompanyName;
            payeeContacts = java.util.Collections.unmodifiableList(new java.util.ArrayList<>(faPayeeContacts));
        }

        /** The supplier's client ID. */
        public String getClientId() {
            return clientId;
        }

        /** The supplier's name. */
        public String getCompanyName() {
            return companyName;
        }

        /** Contact persons marked as payee; empty when none (the payee is then the supplier itself). */
        public List<PayeeContact> getPayeeContacts() {
            return payeeContacts;
        }
    }

    /** A contact person marked as payee. */
    final class PayeeContact {

        private final String clientId;
        private final String name;

        public PayeeContact(String fsClientId, String fsName) {
            clientId = fsClientId;
            name = fsName;
        }

        /** The contact person's own client ID. */
        public String getClientId() {
            return clientId;
        }

        public String getName() {
            return name;
        }
    }
}
