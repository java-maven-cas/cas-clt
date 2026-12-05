package ph.com.guanzongroup.cas.clt.controller;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import ph.com.guanzongroup.appdriver.agent.ShowDialogFX;
import ph.com.guanzongroup.appdriver.agent.services.Parameter;
import ph.com.guanzongroup.appdriver.base.CommonUtils;
import ph.com.guanzongroup.appdriver.base.GuanzonException;
import ph.com.guanzongroup.appdriver.base.MiscUtil;
import ph.com.guanzongroup.appdriver.base.SQLUtil;
import ph.com.guanzongroup.appdriver.constant.ClientType;
import ph.com.guanzongroup.appdriver.constant.EditMode;
import ph.com.guanzongroup.appdriver.constant.Logical;
import ph.com.guanzongroup.cas.clt.model.Model_Client_Address;
import ph.com.guanzongroup.cas.clt.model.Model_Client_Employment;
import ph.com.guanzongroup.cas.clt.model.Model_Client_Institution_Contact;
import ph.com.guanzongroup.cas.clt.model.Model_Client_Mail;
import ph.com.guanzongroup.cas.clt.model.Model_Client_Master;
import ph.com.guanzongroup.cas.clt.model.Model_Client_Mobile;
import ph.com.guanzongroup.cas.clt.model.Model_Client_Social_Media;
import ph.com.guanzongroup.cas.clt.services.ClientControllers;
import ph.com.guanzongroup.cas.clt.services.ClientModels;
import ph.com.guanzongroup.cas.param.controller.Barangay;
import ph.com.guanzongroup.cas.param.controller.Country;
import ph.com.guanzongroup.cas.param.controller.Province;
import ph.com.guanzongroup.cas.param.controller.TownCity;
import ph.com.guanzongroup.cas.param.services.ParamControllers;
import org.json.simple.JSONObject;

/**
 * The duplicate checks of the client entry (split out of ClientInfo; same code
 * and messages): company / client name already on file, and repeated
 * addresses, mobile numbers, e-mails, social media accounts and contact
 * persons in the rows being entered. ClientInfo keeps the public methods and
 * calls these.
 */
final class ClientDuplicateChecks {

    private final ClientInfo c;
    private JSONObject poJSON;

    ClientDuplicateChecks(ClientInfo foOwner) {
        c = foOwner;
    }

    private ph.com.guanzongroup.appdriver.base.GRiderCAS app() {
        return c.app();
    }

    private ph.com.guanzongroup.appdriver.base.LogWrapper log() {
        return c.log();
    }

    /**
     * Check Existing Company Name
     * @return
     * @throws SQLException
     * @throws GuanzonException 
     */
    JSONObject checkExistingCompanyName() throws SQLException, GuanzonException{
        poJSON = new JSONObject();
        String lsPTownAdd = "";
        String lsPBrgyAdd = "";
        for(int lnCtr = 0; lnCtr < c.getAddressCount(); lnCtr++){
            if(c.Address(lnCtr).isPrimaryAddress()){
                lsPTownAdd = c.Address(lnCtr).getTownId();
                lsPBrgyAdd = c.Address(lnCtr).getBarangayId();
                break;
            }
        }
        
        String lsSQL = " SELECT " +
                        "a.sClientID " +
                        ", a.cClientTp " +
                        ", a.sCompnyNm xFullName " +
                        ", a.cGenderCd " +
                        ", a.cCvilStat " +
                        ", a.sCitizenx " +
                        ", a.dBirthDte " +
//                        ", TRIM(CONCAT(a.sLastName, ', ', a.sFrstName, IF(a.sSuffixNm <> '', CONCAT(' ', a.sSuffixNm, ''), ''), ' ', a.sMiddName)) xFullName  " +
                        ", TRIM(CONCAT(a.sLastName, ', ',a.sFrstName, " +
                        "     CASE  " +
                        "         WHEN a.sSuffixNm IS NOT NULL AND TRIM(a.sSuffixNm) <> ''  " +
                        "         THEN CONCAT(' ', TRIM(a.sSuffixNm))  " +
                        "         ELSE '' " +
                        "     END, " +
                        "     ' ', " +
                        "     a.sMiddName " +
                        "  )) AS xFullName " +
                        ", IFNULL(b.sTownIDxx, '') xTownIDxx " +
                        ", IFNULL(b.sBrgyIDxx, '') xBrgyIDxx " +
                        "FROM Client_Master a " +
                        "LEFT JOIN Client_Address b ON b.sClientID = a.sClientID AND b.cPrimaryx = '1' ";
        lsSQL = MiscUtil.addCondition(lsSQL, " TRIM(a.sCompnyNm) LIKE " + SQLUtil.toSQL(c.getModel().getCompanyName().trim())
                                                + " AND a.sClientID != " + SQLUtil.toSQL(c.getModel().getClientId())
                                                );
        
        String lsCondition = "";
        if(lsPTownAdd != null && !"".equals(lsPTownAdd) && lsPBrgyAdd != null && !"".equals(lsPBrgyAdd)){
           lsCondition = " AND b.sTownIDxx = "  + SQLUtil.toSQL(lsPTownAdd) + " AND b.sBrgyIDxx = "  + SQLUtil.toSQL(lsPBrgyAdd);
        }
        
        if(ClientType.INDIVIDUAL.equals(c.poClient.getClientType())){
            //fix 2026-11-27: added to the address condition (it replaced it, so the town / barangay was ignored)
            lsCondition += " AND a.dBirthDte = "  + SQLUtil.toSQL(xsDateShort(c.getModel().getBirthDate()));
        } 
        
        if(lsCondition != null && !"".equals(lsCondition)){
            lsSQL = lsSQL + lsCondition;
        }
        
        ResultSet loRS = app().executeQuery(lsSQL);
        try {
            if (MiscUtil.RecordCount(loRS) > 0) {
                if(loRS.next()){
                    if(loRS.getString("sClientID") != null && !"".equals(loRS.getString("sClientID"))){
                        poJSON.put("result", "error");
                        if(ClientType.INDIVIDUAL.equals(c.poClient.getClientType())){
                            poJSON.put("message", "Client name already exist.");
                        } else {
                            poJSON.put("message", "Company name already exist.");
                        }
                    }
                }
            }
            MiscUtil.close(loRS);
        } catch (SQLException e) {
            //fix 2026-11-27: a failed check was ignored and the save went on
            return sqlError(e);
        }
        return poJSON;
    }

    private static String xsDateShort(Date fdValue) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String date = sdf.format(fdValue);
        return date;
    }

    JSONObject checkExistingAddress() throws SQLException, GuanzonException{
        poJSON = new JSONObject();
        String lsValue = "";
        List<String> laValue = new ArrayList<>();
        for(int lnCtr = 0; lnCtr < c.getAddressCount(); lnCtr++){
            lsValue = getFullAddress(lnCtr);
            if(lsValue != null && !"".equals(lsValue)){
                if(laValue.contains(lsValue)){
                    poJSON.put("result", "error");
                    poJSON.put("message", "Duplicate address at row " +(lnCtr+1)+".");
                    return poJSON;
                }
                laValue.add(lsValue);
            }
        }
    
        poJSON.put("result", "success");
        poJSON.put("message", "success");
        return poJSON;
    }

    String getFullAddress(int row) throws SQLException, GuanzonException{
//        Address(row).getHouseNo() == null || Address(row).getHouseNo().isEmpty() ? "" : Address(row).getHouseNo() + " "
//        + Address(row).getAddress() == null || Address(row).getAddress().isEmpty() ? "" : Address(row).getAddress() + " "
//        + Address(row).Barangay().getBarangayName() == null || Address(row).Barangay().getBarangayName().isEmpty() ? "" : Address(row).Barangay().getBarangayName() + " "
//        + Address(row).Town().getDescription() == null || Address(row).Town().getDescription().isEmpty() ? "" : Address(row).Town().getDescription() + ", "
//        + Address(row).Town().Province().getDescription() == null || Address(row).Town().Province().getDescription().isEmpty() ? "" : Address(row).Town().Province().getDescription();

        String lsHouseNo = c.Address(row).getHouseNo() == null || c.Address(row).getHouseNo().isEmpty() ? "" : c.Address(row).getHouseNo();
        String lsAddress = c.Address(row).getAddress() == null || c.Address(row).getAddress().isEmpty() ? "" : c.Address(row).getAddress();
        String lsBrgy = c.Address(row).Barangay().getBarangayName() == null || c.Address(row).Barangay().getBarangayName().isEmpty() ? "" : c.Address(row).Barangay().getBarangayName();
        String lsTown = c.Address(row).Town().getDescription() == null || c.Address(row).Town().getDescription().isEmpty() ? "" : c.Address(row).Town().getDescription();
        String lsProvince = c.Address(row).Town().Province().getDescription() == null || c.Address(row).Town().Province().getDescription().isEmpty() ? "" : c.Address(row).Town().Province().getDescription();
        
//        System.out.println("House no : " + lsHouseNo);
//        System.out.println("Address : " + lsAddress);
//        System.out.println("Brgy : " + lsBrgy);
//        System.out.println("Town : " + lsTown);
//        System.out.println("Province : " + lsProvince);
        
        String lsFullAddress = "";
        if(!lsHouseNo.isEmpty()){
            lsFullAddress = lsHouseNo;
        }
        if(!lsAddress.isEmpty()){
            if(!lsFullAddress.isEmpty()){
                lsFullAddress = lsFullAddress + " " + lsAddress;
            } else {
                lsFullAddress = lsAddress;
            }
        }
        if(!lsBrgy.isEmpty()){
            if(!lsFullAddress.isEmpty()){
                lsFullAddress = lsFullAddress + " " + lsBrgy;
            } else {
                lsFullAddress = lsBrgy;
            }
        }
        if(!lsTown.isEmpty()){
            if(!lsFullAddress.isEmpty()){
                lsFullAddress = lsFullAddress + " " + lsTown;
            } else {
                lsFullAddress = lsTown;
            }
        }
        if(!lsProvince.isEmpty()){
            if(!lsFullAddress.isEmpty()){
                lsFullAddress = lsFullAddress + ", " + lsProvince;
            } else {
                lsFullAddress = lsProvince;
            }
        }
        
        if(lsFullAddress == null){
            lsFullAddress = "";
        } else {
            lsFullAddress = lsFullAddress.trim();
        }
        return lsFullAddress;
    }

    JSONObject checkExistingContact() throws SQLException, GuanzonException{
        poJSON = new JSONObject();
        String lsValue = "";
        List<String> laValue = new ArrayList<>();
        for(int lnCtr = 0; lnCtr < c.getMobileCount(); lnCtr++){
            lsValue = c.Mobile(lnCtr).getMobileNo();
            if(lsValue != null && !"".equals(lsValue)){
                if(laValue.contains(lsValue)){
                    poJSON.put("result", "error");
                    poJSON.put("message", "Duplicate contact number at row " +(lnCtr+1)+".");
                    return poJSON;
                }
                laValue.add(lsValue);
            }
        }
    
        poJSON.put("result", "success");
        poJSON.put("message", "success");
        return poJSON;
    }

    JSONObject checkExistingEmail() throws SQLException, GuanzonException{
        poJSON = new JSONObject();
        String lsValue = "";
        List<String> laValue = new ArrayList<>();
        for(int lnCtr = 0; lnCtr < c.getMailCount(); lnCtr++){
            lsValue = c.Mail(lnCtr).getMailAddress();
            if(lsValue != null && !"".equals(lsValue)){
                if(laValue.contains(lsValue)){
                    poJSON.put("result", "error");
                    poJSON.put("message", "Duplicate email address at row " +(lnCtr+1)+".");
                    return poJSON;
                }
                laValue.add(lsValue);
            }
        }
    
        poJSON.put("result", "success");
        poJSON.put("message", "success");
        return poJSON;
    }

    JSONObject checkExistingSocMed() throws SQLException, GuanzonException{
        poJSON = new JSONObject();
        String lsValue = "";
        List<String> laValue = new ArrayList<>();
        for(int lnCtr = 0; lnCtr < c.getSocMedCount(); lnCtr++){
            lsValue = c.SocMed(lnCtr).getAccount();
            if(lsValue != null && !"".equals(lsValue)){
                if(laValue.contains(lsValue)){
                    poJSON.put("result", "error");
                    poJSON.put("message", "Duplicate social media account at row " +(lnCtr+1)+".");
                    return poJSON;
                }
                laValue.add(lsValue);
            }
        }
    
        poJSON.put("result", "success");
        poJSON.put("message", "success");
        return poJSON;
    }

    JSONObject checkExistingContactPerson(String fsClientId) throws SQLException, GuanzonException{
        poJSON = new JSONObject();
        boolean hasPayee = false;
        String lsValue = "";
        List<String> laValue = new ArrayList<>();
        if(fsClientId != null && !"".equals(fsClientId)){
            laValue.add(fsClientId);
        }
        for(int lnCtr = 0; lnCtr < c.getInstiContactCount(); lnCtr++){
            lsValue = c.InstiContact(lnCtr).getcCPrsonID();
            if(lsValue != null && !"".equals(lsValue)){
                if(laValue.contains(lsValue)){
                    poJSON.put("result", "error");
                    if(fsClientId != null && !"".equals(fsClientId)){
                        poJSON.put("message", "Contact person already exist at row " +(lnCtr+1)+".");
                    } else {
                        poJSON.put("message", "Duplicate contact person at row " +(lnCtr+1)+".");
                    }
                    return poJSON;
                }
                laValue.add(lsValue);
            }
            if (c.pbRequired && "1".equals(c.InstiContact(lnCtr).getcPayeexxx())) {
                hasPayee = true;
            }
        }
        //saving (no client id given) from accreditation: at least one contact person must be the payee
        if ((fsClientId == null || fsClientId.isEmpty()) && c.pbRequired && !hasPayee) {
            poJSON.put("result", "error");
            poJSON.put("message", "Please set atleast 1 Contact Person as Payee");
            return poJSON;
        }
    
        poJSON.put("result", "success");
        poJSON.put("message", "success");
        return poJSON;
    }

    JSONObject checkExistingCPSupplier(String fsClientId) throws SQLException, GuanzonException{
        poJSON = new JSONObject();
        //fix 2026-11-27: started false and was never set true, so every contact person was refused
        boolean lbSuccess = true;
        Model_Client_Master loClient = new ClientModels(app()).ClientMaster();
        Model_Client_Institution_Contact loObj = new ClientModels(app()).ClientInstitutionContact();
        loObj.initialize();
        String lsSQL = MiscUtil.addCondition(MiscUtil.makeSelect(loObj), " cCPrsonID = " + SQLUtil.toSQL(fsClientId)
                                                + " AND sClientID != " + SQLUtil.toSQL(c.getModel().getClientId())
                                                );
        
        ResultSet loRS = app().executeQuery(lsSQL);
        try {
            if (MiscUtil.RecordCount(loRS) > 0) {
                if(loRS.next()){
                    if(loRS.getString("sClientID") != null && !"".equals(loRS.getString("sClientID"))){
                        loClient.initialize();
                        loClient.openRecord(loRS.getString("sClientID"));
                        lbSuccess = false;
                    }
                }
            }
            MiscUtil.close(loRS);
        } catch (SQLException e) {
            //fix 2026-11-27: a failed check now stops instead of passing
            return sqlError(e);
        }
        if(lbSuccess){
            poJSON.put("result", "success");
            poJSON.put("message", "success");
        } else {
            poJSON.put("result", "error");
            if(loClient.getEditMode() == EditMode.READY){
                poJSON.put("message", "Select contact person already connected to the supplier.\n"
                                        + "<" + loClient.getCompanyName() + "> Contact system administrator for assistance.");
            } else { 
                poJSON.put("message", "Select contact person already connected to the supplier");
            }
        }
        return poJSON;
    }

    @SuppressWarnings("unchecked")
    private JSONObject sqlError(SQLException foError) {
        if (log() != null) {
            log().severe(foError.getMessage());
        }
        poJSON = new JSONObject();
        poJSON.put("result", "error");
        poJSON.put("message", foError.getMessage());
        return poJSON;
    }
}
