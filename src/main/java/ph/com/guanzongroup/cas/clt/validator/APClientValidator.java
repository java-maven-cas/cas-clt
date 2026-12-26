package ph.com.guanzongroup.cas.clt.validator;

import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.appdriver.iface.GValidator;
import org.json.simple.JSONObject;
import ph.com.guanzongroup.cas.clt.model.Model_AP_Client_Master;

/**
 * Rules of a supplier (AP client) account, for every industry (cas-client had
 * nine identical copies, APClient_MP ... _General): the user's industry,
 * client, contact person and category are set.
 */
public class APClientValidator implements GValidator {

    private static final Logger LOG = Logger.getLogger(APClientValidator.class.getName());

    private GRiderCAS poGRider;
    private Model_AP_Client_Master poMaster;

    @Override
    public void setApplicationDriver(Object foApplicationDriver) {
        poGRider = (GRiderCAS) foApplicationDriver;
    }

    /** Not used (cas-client threw here; no caller sets it). */
    @Override
    public void setTransactionStatus(String fsTransactionStatus) {
    }

    @Override
    public void setMaster(Object foValue) {
        poMaster = (Model_AP_Client_Master) foValue;
    }

    @Override
    public void setDetail(ArrayList<Object> faValue) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void setOthers(ArrayList<Object> faValue) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    @SuppressWarnings("unchecked")
    public JSONObject validate() {
        JSONObject loJSON = new JSONObject();
        try {
            String lsError = null;
            if (isEmpty(poGRider.getIndustry())) {
                lsError = "Company is not set.";
            } else if (isEmpty(poMaster.getClientId())) {
                lsError = "Client must not be empty.";
            } else if (isEmpty(poMaster.getContactId())) {
                lsError = "Contact person not be empty.";
            } else if (isEmpty(poMaster.getCategoryCode())) {
                lsError = "Category not be empty.";
            }
            loJSON.put("result", lsError == null ? "success" : "error");
            if (lsError != null) {
                loJSON.put("message", lsError);
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "AP client validation failed.", ex);
            loJSON.put("result", "error");
            loJSON.put("message", ex.getMessage());
        }
        return loJSON;
    }

    private static boolean isEmpty(String fsValue) {
        return fsValue == null || fsValue.isEmpty();
    }
}
