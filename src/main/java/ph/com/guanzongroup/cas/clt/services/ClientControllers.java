package ph.com.guanzongroup.cas.clt.services;

import java.sql.SQLException;
import ph.com.guanzongroup.appdriver.agent.services.Parameter;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.appdriver.base.GuanzonException;
import ph.com.guanzongroup.appdriver.base.LogWrapper;
import ph.com.guanzongroup.cas.clt.controller.Client_Master;
import ph.com.guanzongroup.cas.clt.controller.AP_Client_Master;
import ph.com.guanzongroup.cas.clt.controller.Account_Accreditation;
import ph.com.guanzongroup.cas.clt.controller.ClientInfo;
import ph.com.guanzongroup.cas.clt.controller.Client_Role;

/**
 * Creates the client controllers.
 *
 * <p>
 * Same method names as cas-client's ClientControllers, except: no Payee()
 * (cas-fund owns the payee), no Client() (the older client controller;
 * ClientInfo replaces it) and no AccountAccreditationTransaction() (not used
 * by any screen). Each call gives a new controller (cas-client cached one per
 * factory). ClientInfo() still starts a new record, as before.</p>
 */
public class ClientControllers {

    private final GRiderCAS poGRider;
    private final LogWrapper poLogWrapper;

    public ClientControllers(GRiderCAS foGRider, LogWrapper foLogWrapper) {
        poGRider = foGRider;
        poLogWrapper = foLogWrapper;
    }

    public ClientInfo ClientInfo() throws SQLException, GuanzonException {
        ClientInfo loClient = init(new ClientInfo());
        loClient.newRecord();
        return loClient;
    }

    public Client_Role ClientRole() throws SQLException, GuanzonException {
        return init(new Client_Role());
    }

    public Account_Accreditation AccountAccreditation() throws SQLException, GuanzonException {
        return init(new Account_Accreditation());
    }

    public AP_Client_Master APClientMaster() throws SQLException, GuanzonException {
        return init(new AP_Client_Master());
    }

    /**
     * The client master on its own (added 2026-11-29): what cas-client's
     * Client().Master() gave, e.g. to search a supplier (setClientType("1")).
     */
    public Client_Master ClientMaster() throws SQLException, GuanzonException {
        return init(new Client_Master());
    }

    private <T extends Parameter> T init(T foRecord) throws SQLException, GuanzonException {
        if (poGRider == null) {
            throw new IllegalStateException("ClientControllers: the application driver is not set.");
        }
        foRecord.setApplicationDriver(poGRider);
        foRecord.setWithParentClass(false);
        foRecord.setLogWrapper(poLogWrapper);
        foRecord.initialize();
        return foRecord;
    }
}
