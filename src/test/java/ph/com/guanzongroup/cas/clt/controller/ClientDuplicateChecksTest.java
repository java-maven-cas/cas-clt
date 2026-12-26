package ph.com.guanzongroup.cas.clt.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.appdriver.base.MiscUtil;
import ph.com.guanzongroup.appdriver.constant.ClientType;
import ph.com.guanzongroup.appdriver.constant.EditMode;
import ph.com.guanzongroup.appdriver.iface.GEntity;
import org.json.simple.JSONObject;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import ph.com.guanzongroup.cas.clt.model.Model_Client_Address;
import ph.com.guanzongroup.cas.clt.model.Model_Client_Master;
import ph.com.guanzongroup.cas.clt.services.ClientModels;
import org.junit.Test;
import ph.com.guanzongroup.cas.clt.model.Model_Client_Institution_Contact;
import ph.com.guanzongroup.cas.clt.model.Model_Client_Mail;
import ph.com.guanzongroup.cas.clt.model.Model_Client_Mobile;

/** The duplicate checks split out of ClientInfo keep their results and messages. */
public class ClientDuplicateChecksTest {

    private static Model_Client_Mobile mobile(String fsNo) {
        Model_Client_Mobile loRow = mock(Model_Client_Mobile.class);
        when(loRow.getMobileNo()).thenReturn(fsNo);
        return loRow;
    }

    @Test
    public void repeatedMobileNumberIsReportedWithItsRow() throws Exception {
        ClientInfo loOwner = mock(ClientInfo.class);
        Model_Client_Mobile la = mobile("09171234567"), lb = mobile(""), lc = mobile("09171234567");
        when(loOwner.getMobileCount()).thenReturn(3);
        when(loOwner.Mobile(0)).thenReturn(la);
        when(loOwner.Mobile(1)).thenReturn(lb);
        when(loOwner.Mobile(2)).thenReturn(lc);

        JSONObject loJSON = new ClientDuplicateChecks(loOwner).checkExistingContact();

        assertEquals("error", loJSON.get("result"));
        assertEquals("Duplicate contact number at row 3.", loJSON.get("message"));
    }

    @Test
    public void distinctEmailsPass() throws Exception {
        ClientInfo loOwner = mock(ClientInfo.class);
        Model_Client_Mail la = mock(Model_Client_Mail.class), lb = mock(Model_Client_Mail.class);
        when(la.getMailAddress()).thenReturn("a@x.com");
        when(lb.getMailAddress()).thenReturn("b@x.com");
        when(loOwner.getMailCount()).thenReturn(2);
        when(loOwner.Mail(0)).thenReturn(la);
        when(loOwner.Mail(1)).thenReturn(lb);

        assertEquals("success", new ClientDuplicateChecks(loOwner).checkExistingEmail().get("result"));
    }

    @Test
    public void contactPersonAlreadyListed() throws Exception {
        ClientInfo loOwner = mock(ClientInfo.class);
        Model_Client_Institution_Contact la = mock(Model_Client_Institution_Contact.class);
        when(la.getcCPrsonID()).thenReturn("CP001");
        when(loOwner.getInstiContactCount()).thenReturn(1);
        when(loOwner.InstiContact(0)).thenReturn(la);

        JSONObject loJSON = new ClientDuplicateChecks(loOwner).checkExistingContactPerson("CP001");

        assertEquals("error", loJSON.get("result"));
        assertEquals("Contact person already exist at row 1.", loJSON.get("message"));
    }

    // ---- contact person already linked to another supplier (fix: it always refused) ----

    /** checkExistingCPSupplier with the query giving fnRows rows (sClientID of the other supplier). */
    private JSONObject cpSupplier(long fnRows, boolean fbFail) throws Exception {
        ClientInfo loOwner = mock(ClientInfo.class);
        GRiderCAS loApp = mock(GRiderCAS.class);
        ResultSet loRS = mock(ResultSet.class);
        Model_Client_Master loModel = mock(Model_Client_Master.class);
        when(loModel.getClientId()).thenReturn("SUP001");
        when(loOwner.getModel()).thenReturn(loModel);
        when(loOwner.app()).thenReturn(loApp);
        when(loApp.executeQuery(anyString())).thenReturn(loRS);
        if (fbFail) {
            when(loRS.next()).thenThrow(new SQLException("connection lost"));
        } else {
            when(loRS.next()).thenReturn(fnRows > 0);
        }
        when(loRS.getString("sClientID")).thenReturn("SUP999");
        final Model_Client_Master loOther = mock(Model_Client_Master.class);
        when(loOther.getEditMode()).thenReturn(EditMode.READY);
        when(loOther.getCompanyName()).thenReturn("OTHER SUPPLIER");
        try (MockedConstruction<ClientModels> laModels = mockConstruction(ClientModels.class, (m, ctx) -> {
                when(m.ClientMaster()).thenReturn(loOther);
                when(m.ClientInstitutionContact()).thenReturn(mock(Model_Client_Institution_Contact.class));
            });
             MockedStatic<MiscUtil> loUtil = mockStatic(MiscUtil.class, CALLS_REAL_METHODS)) {
            loUtil.when(() -> MiscUtil.makeSelect(any(GEntity.class))).thenReturn("SELECT * FROM Client_Institution_Contact_Person");
            loUtil.when(() -> MiscUtil.RecordCount(any(ResultSet.class))).thenReturn(fbFail ? 1L : fnRows);
            loUtil.when(() -> MiscUtil.close(any(ResultSet.class))).then(inv -> null);
            return new ClientDuplicateChecks(loOwner).checkExistingCPSupplier("CP001");
        }
    }

    @Test
    public void contactPersonOfNoOtherSupplierIsAccepted() throws Exception {
        assertEquals("success", cpSupplier(0, false).get("result"));
    }

    @Test
    public void contactPersonOfAnotherSupplierIsRefused() throws Exception {
        JSONObject loJSON = cpSupplier(1, false);
        assertEquals("error", loJSON.get("result"));
        assertEquals("Select contact person already connected to the supplier.\n"
                + "<OTHER SUPPLIER> Contact system administrator for assistance.", loJSON.get("message"));
    }

    @Test
    public void aFailedContactPersonCheckStops() throws Exception {
        JSONObject loJSON = cpSupplier(1, true);
        assertEquals("error", loJSON.get("result"));
        assertEquals("connection lost", loJSON.get("message"));
    }

    // ---- company / client name already on file (fix: the address was dropped for individuals) ----

    private String companyNameSql(String fsClientType) throws Exception {
        ClientInfo loOwner = mock(ClientInfo.class);
        GRiderCAS loApp = mock(GRiderCAS.class);
        ResultSet loRS = mock(ResultSet.class);
        Model_Client_Master loModel = mock(Model_Client_Master.class);
        when(loModel.getCompanyName()).thenReturn("DELA CRUZ, JUAN");
        when(loModel.getClientId()).thenReturn("C001");
        when(loModel.getClientType()).thenReturn(fsClientType);
        when(loModel.getBirthDate()).thenReturn(new java.text.SimpleDateFormat("yyyy-MM-dd").parse("1990-05-01"));
        loOwner.poClient = loModel;
        when(loOwner.getModel()).thenReturn(loModel);
        when(loOwner.app()).thenReturn(loApp);
        Model_Client_Address loAddress = mock(Model_Client_Address.class);
        when(loAddress.isPrimaryAddress()).thenReturn(true);
        when(loAddress.getTownId()).thenReturn("0314");
        when(loAddress.getBarangayId()).thenReturn("1100123");
        when(loOwner.getAddressCount()).thenReturn(1);
        when(loOwner.Address(0)).thenReturn(loAddress);
        when(loApp.executeQuery(anyString())).thenReturn(loRS);
        try (MockedStatic<MiscUtil> loUtil = mockStatic(MiscUtil.class, CALLS_REAL_METHODS)) {
            loUtil.when(() -> MiscUtil.RecordCount(any(ResultSet.class))).thenReturn(0L);
            loUtil.when(() -> MiscUtil.close(any(ResultSet.class))).then(inv -> null);
            assertFalse("error".equals(new ClientDuplicateChecks(loOwner).checkExistingCompanyName().get("result")));
        }
        ArgumentCaptor<String> loSQL = ArgumentCaptor.forClass(String.class);
        org.mockito.Mockito.verify(loApp).executeQuery(loSQL.capture());
        return loSQL.getValue();
    }

    @Test
    public void individualNameCheckKeepsTheAddressAndAddsTheBirthDate() throws Exception {
        String lsSQL = companyNameSql(ClientType.INDIVIDUAL);
        assertTrue(lsSQL, lsSQL.contains("b.sTownIDxx = '0314' AND b.sBrgyIDxx = '1100123'"));
        assertTrue(lsSQL, lsSQL.contains("a.dBirthDte = '1990-05-01'"));
    }

    @Test
    public void companyNameCheckUsesTheAddressOnly() throws Exception {
        String lsSQL = companyNameSql(ClientType.INSTITUTION);
        assertTrue(lsSQL, lsSQL.contains("b.sTownIDxx = '0314'"));
        assertFalse(lsSQL, lsSQL.contains("dBirthDte ="));
    }
}
