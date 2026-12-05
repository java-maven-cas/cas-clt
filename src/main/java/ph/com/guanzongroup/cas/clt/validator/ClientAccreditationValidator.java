package ph.com.guanzongroup.cas.clt.validator;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.appdriver.constant.UserRight;
import ph.com.guanzongroup.appdriver.iface.GValidator;
import org.json.simple.JSONObject;
import ph.com.guanzongroup.cas.clt.model.Model_Account_Client_Accreditation;
import ph.com.guanzongroup.cas.clt.status.AccountAccreditationStatus;

/**
 * Rules of an account accreditation, for every industry (cas-client had nine
 * identical copies, ClientAccreditation_MP ... _General).
 *
 * <ul>
 * <li>Always: transaction date, the user's industry, account type, client,
 * contact and category are set. A transaction date other than today needs
 * an approving officer ("isRequiredApproval").</li>
 * <li>Confirm: not confirmed yet; encoders need an approving officer.</li>
 * <li>Void: not confirmed nor voided yet.</li>
 * </ul>
 */
public class ClientAccreditationValidator implements GValidator {

    private static final Logger LOG = Logger.getLogger(ClientAccreditationValidator.class.getName());

    private GRiderCAS poGRider;
    private String psTranStat = "";
    private Model_Account_Client_Accreditation poMaster;

    @Override
    public void setApplicationDriver(Object foApplicationDriver) {
        poGRider = (GRiderCAS) foApplicationDriver;
    }

    @Override
    public void setTransactionStatus(String fsTransactionStatus) {
        psTranStat = fsTransactionStatus == null ? "" : fsTransactionStatus;
    }

    @Override
    public void setMaster(Object foValue) {
        poMaster = (Model_Account_Client_Accreditation) foValue;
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
    public JSONObject validate() {
        try {
            if (poMaster.getDateTransact() == null) {
                return error("Invalid Transaction Date.");
            }
            if (isEmpty(poGRider.getIndustry())) {
                return error("Company is not set.");
            }
            if (isEmpty(poMaster.getAccountType())) {
                //cas-client said "Company is not set." here
                return error("Account type is not set.");
            }
            if (isEmpty(poMaster.getClientId())) {
                return error("Client must not be empty.");
            }
            if (isEmpty(poMaster.getContactId())) {
                return error("Contact must not be empty.");
            }
            if (isEmpty(poMaster.getCategoryCode())) {
                return error("Category not be empty.");
            }

            //another day than today needs an approving officer
            LocalDate ldTransact = LocalDate.parse(new SimpleDateFormat("yyyy-MM-dd").format(poMaster.getDateTransact()));
            LocalDate ldToday = poGRider.getServerDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            boolean lbApproval = !ldTransact.isEqual(ldToday);

            switch (psTranStat) {
                case AccountAccreditationStatus.CONFIRMED:
                    if (AccountAccreditationStatus.CONFIRMED.equals(poMaster.getRecordStatus())) {
                        return error("Transaction already confirmed!");
                    }
                    return success(lbApproval || poGRider.getUserLevel() <= UserRight.ENCODER);
                case AccountAccreditationStatus.VOID:
                    if (AccountAccreditationStatus.CONFIRMED.equals(poMaster.getRecordStatus())) {
                        return error("Transaction already confirmed!");
                    }
                    if (AccountAccreditationStatus.VOID.equals(poMaster.getRecordStatus())) {
                        return error("Transaction already voided!");
                    }
                    return success(lbApproval);
                default:
                    JSONObject loJSON = success(lbApproval);
                    if (lbApproval) {
                        loJSON.put("message", "Change of transaction date are not allowed.! Approval is Required");
                    }
                    return loJSON;
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "Accreditation validation failed.", ex);
            return error(ex.getMessage());
        }
    }

    private static boolean isEmpty(String fsValue) {
        return fsValue == null || fsValue.isEmpty();
    }

    @SuppressWarnings("unchecked")
    private static JSONObject error(String fsMessage) {
        JSONObject loJSON = new JSONObject();
        loJSON.put("result", "error");
        loJSON.put("message", fsMessage);
        return loJSON;
    }

    @SuppressWarnings("unchecked")
    private static JSONObject success(boolean fbApproval) {
        JSONObject loJSON = new JSONObject();
        loJSON.put("result", "success");
        loJSON.put("isRequiredApproval", fbApproval);
        return loJSON;
    }
}
