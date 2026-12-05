package ph.com.guanzongroup.cas.clt.services;

import ph.com.guanzongroup.appdriver.agent.services.Model;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.cas.clt.model.Model_AP_Client_Bank_Account;
import ph.com.guanzongroup.cas.clt.model.Model_AP_Client_Ledger;
import ph.com.guanzongroup.cas.clt.model.Model_AP_Client_Master;
import ph.com.guanzongroup.cas.clt.model.Model_Account_Client_Accreditation;
import ph.com.guanzongroup.cas.clt.model.Model_Client_Address;
import ph.com.guanzongroup.cas.clt.model.Model_Client_Employment;
import ph.com.guanzongroup.cas.clt.model.Model_Client_Institution_Contact;
import ph.com.guanzongroup.cas.clt.model.Model_Client_Mail;
import ph.com.guanzongroup.cas.clt.model.Model_Client_Master;
import ph.com.guanzongroup.cas.clt.model.Model_Client_Mobile;
import ph.com.guanzongroup.cas.clt.model.Model_Client_Social_Media;
import ph.com.guanzongroup.cas.clt.model.Model_Corporate_Role;

/**
 * Creates the client models.
 *
 * <p>
 * Same method names as cas-client's ClientModels, without Payee (it belongs
 * to cas-fund). Each call gives a new model; cas-client kept one per factory,
 * so two callers of the same factory shared (and overwrote) one record.</p>
 */
public class ClientModels {

    private final GRiderCAS poGRider;

    public ClientModels(GRiderCAS foGRider) {
        poGRider = foGRider;
    }

    public Model_Client_Master ClientMaster() {
        return init(new Model_Client_Master(), "Model_Client_Master", "Client_Master");
    }

    public Model_Client_Address ClientAddress() {
        return init(new Model_Client_Address(), "Model_Client_Address", "Client_Address");
    }

    public Model_Client_Employment ClientEmployment() {
        return init(new Model_Client_Employment(), "Model_Client_Employment", "Client_Employment");
    }

    public Model_Client_Institution_Contact ClientInstitutionContact() {
        return init(new Model_Client_Institution_Contact(), "Model_Client_Institution_Contact_Person", "Client_Institution_Contact_Person");
    }

    public Model_Corporate_Role ClientRole() {
        return init(new Model_Corporate_Role(), "Model_Corporate_Role", "Corporate_Role");
    }

    public Model_Client_Mobile ClientMobile() {
        return init(new Model_Client_Mobile(), "Model_Client_Mobile", "Client_Mobile");
    }

    public Model_Client_Mail ClientMail() {
        return init(new Model_Client_Mail(), "Model_Client_eMail_Address", "Client_eMail_Address");
    }

    public Model_Client_Social_Media ClientSocMed() {
        return init(new Model_Client_Social_Media(), "Model_Client_Social_Media", "Client_Social_Media");
    }

    public Model_Account_Client_Accreditation ClientAccreditation() {
        return init(new Model_Account_Client_Accreditation(), "Model_Account_Client_Accreditation", "Account_Client_Accreditation");
    }

    public Model_AP_Client_Master APClientMaster() {
        return init(new Model_AP_Client_Master(), "Model_AP_Client_Master", "AP_Client_Master");
    }

    public Model_AP_Client_Ledger APClientLedger() {
        return init(new Model_AP_Client_Ledger(), "Model_AP_Client_Ledger", "AP_Client_Ledger");
    }

    public Model_AP_Client_Bank_Account APClientBankAccount() {
        return init(new Model_AP_Client_Bank_Account(), "Model_AP_Client_Bank_Account", "AP_Client_Bank_Account");
    }

    private <T extends Model> T init(T foModel, String fsXML, String fsTable) {
        if (poGRider == null) {
            throw new IllegalStateException("ClientModels: the application driver is not set.");
        }
        foModel.setApplicationDriver(poGRider);
        foModel.setXML(fsXML);
        foModel.setTableName(fsTable);
        foModel.initialize();
        return foModel;
    }
}
