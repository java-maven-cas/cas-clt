package ph.com.guanzongroup.cas.clt.validator;

import java.util.Date;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.appdriver.constant.UserRight;
import ph.com.guanzongroup.appdriver.iface.GValidator;
import org.json.simple.JSONObject;
import org.junit.Before;
import org.junit.Test;
import ph.com.guanzongroup.cas.clt.model.Model_AP_Client_Master;
import ph.com.guanzongroup.cas.clt.model.Model_Account_Client_Accreditation;
import ph.com.guanzongroup.cas.clt.status.AccountAccreditationStatus;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ValidatorsTest {

    private GRiderCAS app;
    private Model_Account_Client_Accreditation accreditation;
    private final Date today = new Date();

    @Before
    public void setUp() throws Exception {
        app = mock(GRiderCAS.class);
        when(app.getIndustry()).thenReturn("09");
        when(app.getServerDate()).thenReturn(new java.sql.Timestamp(today.getTime()));
        when(app.getUserLevel()).thenReturn(UserRight.SUPERVISOR);
        accreditation = mock(Model_Account_Client_Accreditation.class);
        when(accreditation.getDateTransact()).thenReturn(today);
        when(accreditation.getAccountType()).thenReturn("0");
        when(accreditation.getClientId()).thenReturn("C001");
        when(accreditation.getContactId()).thenReturn("P001");
        when(accreditation.getCategoryCode()).thenReturn("0001");
        when(accreditation.getRecordStatus()).thenReturn(AccountAccreditationStatus.OPEN);
    }

    private JSONObject validate(String status) {
        GValidator validator = ClientAccreditationValidatorFactory.make("09");
        validator.setApplicationDriver(app);
        validator.setMaster(accreditation);
        validator.setTransactionStatus(status);
        return validator.validate();
    }

    @Test
    public void everyIndustryGetsTheSameRules() {
        for (String industry : new String[]{"01", "02", "05", "09", "", "99"}) {
            assertTrue(ClientAccreditationValidatorFactory.make(industry) instanceof ClientAccreditationValidator);
            assertTrue(APClientValidatorFactory.make(industry) instanceof APClientValidator);
        }
    }

    @Test
    public void requiredFields() {
        assertEquals("success", validate(AccountAccreditationStatus.OPEN).get("result"));
        assertEquals(false, validate(AccountAccreditationStatus.OPEN).get("isRequiredApproval"));
        when(accreditation.getAccountType()).thenReturn("");
        assertEquals("Account type is not set.", validate(AccountAccreditationStatus.OPEN).get("message"));
        when(accreditation.getAccountType()).thenReturn("0");
        when(accreditation.getContactId()).thenReturn(null);
        assertEquals("Contact must not be empty.", validate(AccountAccreditationStatus.OPEN).get("message"));
        when(accreditation.getContactId()).thenReturn("P001");
        when(accreditation.getDateTransact()).thenReturn(null);
        assertEquals("Invalid Transaction Date.", validate(AccountAccreditationStatus.OPEN).get("message"));
    }

    @Test
    public void anotherDayNeedsApproval() {
        when(accreditation.getDateTransact()).thenReturn(new Date(today.getTime() - 3L * 24 * 3600 * 1000));
        JSONObject result = validate(AccountAccreditationStatus.OPEN);
        assertEquals("success", result.get("result"));
        assertEquals(true, result.get("isRequiredApproval"));
    }

    @Test
    public void confirm() {
        assertEquals(false, validate(AccountAccreditationStatus.CONFIRMED).get("isRequiredApproval"));
        when(app.getUserLevel()).thenReturn(UserRight.ENCODER);
        assertEquals(true, validate(AccountAccreditationStatus.CONFIRMED).get("isRequiredApproval"));
        when(accreditation.getRecordStatus()).thenReturn(AccountAccreditationStatus.CONFIRMED);
        assertEquals("Transaction already confirmed!", validate(AccountAccreditationStatus.CONFIRMED).get("message"));
    }

    @Test
    public void voidRecord() {
        assertEquals("success", validate(AccountAccreditationStatus.VOID).get("result"));
        when(accreditation.getRecordStatus()).thenReturn(AccountAccreditationStatus.VOID);
        assertEquals("Transaction already voided!", validate(AccountAccreditationStatus.VOID).get("message"));
    }

    @Test
    public void apClient() {
        Model_AP_Client_Master master = mock(Model_AP_Client_Master.class);
        when(master.getClientId()).thenReturn("C001");
        when(master.getContactId()).thenReturn("P001");
        when(master.getCategoryCode()).thenReturn("0001");
        GValidator validator = APClientValidatorFactory.make("09");
        validator.setApplicationDriver(app);
        validator.setMaster(master);
        validator.setTransactionStatus("0"); //cas-client threw here
        assertEquals("success", validator.validate().get("result"));
        when(master.getCategoryCode()).thenReturn("");
        assertEquals("Category not be empty.", validator.validate().get("message"));
        when(app.getIndustry()).thenReturn(null);
        assertEquals("Company is not set.", validator.validate().get("message"));
    }
}
