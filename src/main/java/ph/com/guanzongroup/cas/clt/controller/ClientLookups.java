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
 * The searches of the client entry (split out of ClientInfo; same code): birth
 * place, citizenship / nationality, spouse, province / town / barangay of an
 * address row, and the contact person of an institution. Each fills the
 * owner's records; ClientInfo keeps the public methods and calls these.
 */
final class ClientLookups {

    private final ClientInfo c;
    private JSONObject poJSON;

    ClientLookups(ClientInfo foOwner) {
        c = foOwner;
    }

    private ph.com.guanzongroup.appdriver.base.GRiderCAS app() {
        return c.app();
    }

    private ph.com.guanzongroup.appdriver.base.LogWrapper log() {
        return c.log();
    }

    JSONObject searchBirthPlace(String lsValue) throws SQLException, GuanzonException{
        if (lsValue == null) lsValue = "";
        
        TownCity loParam = new ParamControllers(app(), log()).TownCity();
        
        poJSON = loParam.searchRecord(lsValue, false);
        
        if ("success".equals((String) poJSON.get("result"))){
            c.poClient.setBirthPlaceId(loParam.getModel().getTownId());
            c.poClient.BirthTown().setTownId(loParam.getModel().getTownId());
            c.poClient.BirthTown().setDescription(loParam.getModel().getDescription());
        } else {
            c.poClient.setBirthPlaceId("");
            c.poClient.BirthTown().setTownId("");
            c.poClient.BirthTown().setDescription("");
        }
        
        poJSON = new JSONObject();
        poJSON.put("result", "success");
        return poJSON;
    }

    JSONObject searchCitizenship(String lsValue) throws SQLException, GuanzonException{
        if (lsValue == null) lsValue = "";
        
        Country loParam = new ParamControllers(app(), log()).Country();
        
        poJSON = loParam.searchRecord(lsValue, false);
        
        if ("success".equals((String) poJSON.get("result"))){
            c.poClient.setCitizenshipId(loParam.getModel().getCountryId());
            c.poClient.Citizenship().setCountryId(loParam.getModel().getCountryId());
            c.poClient.Citizenship().setDescription(loParam.getModel().getDescription());
        } else {
            c.poClient.setCitizenshipId("");
            c.poClient.Citizenship().setCountryId("");
            c.poClient.Citizenship().setDescription("");
        }
        
        poJSON = new JSONObject();
        poJSON.put("result", "success");
        return poJSON;
    }

    //Added by Arsiela- 05-23-2026
    JSONObject searchSpouse(String lsValue) throws SQLException, GuanzonException{
        if (lsValue == null) lsValue = "";
        ClientInfo loParam = new ClientControllers(app(), log()).ClientInfo();
        loParam.setClientType(Logical.NO);
        poJSON = loParam.searchRecord(lsValue, false);
        if ("success".equals((String) poJSON.get("result"))){
            c.poClient.setSpouseId(loParam.getModel().getClientId());
        } else {
            c.poClient.setSpouseId("");
        }
        poJSON = new JSONObject();
        poJSON.put("result", "success");
        return poJSON;
    }

    String getSpouseName() throws SQLException, GuanzonException{
        Model_Client_Master loClient = new ClientModels(app()).ClientMaster();
        poJSON = loClient.openRecord(c.getModel().getSpouseId());
        if (!"success".equals((String) poJSON.get("result"))){
            return "";
        }
        return loClient.getCompanyName();
    }

    JSONObject searcbNationality(String lsValue, boolean byCode)  throws SQLException, GuanzonException{
        
        //filter data with cRecdStat(1) and sNational is not empty. To force the user on completing the data
        String lsSql = "SELECT sCntryIDx, sNational, sDescript FROM Country WHERE cRecdStat = '1' AND (sNational IS NOT NULL and trim(sNational) <> '')";
 
        poJSON = ShowDialogFX.Search(
                app(),
                lsSql, 
                lsValue, 
                "ID»Nationality»Country",
                "sCntryIDx»sNational»sDescript",
                "sCntryIDx»sNational»sDescript",
                byCode ? 0 : 1);
        
        if (poJSON == null) {
            poJSON = new JSONObject();
            poJSON.put("result", "error");
            poJSON.put("message", "No record loaded.");
            return poJSON;
        }
        Country loParam = new ParamControllers(app(), log()).Country();
        poJSON = loParam.openRecord((String) poJSON.get("sCntryIDx"));
        
        if ("success".equals((String) poJSON.get("result"))){
            c.poClient.setCitizenshipId(loParam.getModel().getCountryId());
            c.poClient.Citizenship().setCountryId(loParam.getModel().getCountryId());
            c.poClient.Citizenship().setDescription(loParam.getModel().getDescription());
            c.poClient.Citizenship().setNationality(loParam.getModel().getNationality());
        } else {
            c.poClient.setCitizenshipId("");
            c.poClient.Citizenship().setCountryId("");
            c.poClient.Citizenship().setDescription("");
            c.poClient.Citizenship().setNationality("");
        }
        
        poJSON = new JSONObject();
        poJSON.put("result", "success");
        return poJSON;
    }

    JSONObject searchProvince(int lnRow, String lsValue, boolean lbByCode) throws SQLException, GuanzonException{
        if (lsValue == null) lsValue = "";
        
        Province loParam = new ParamControllers(app(), log()).Province();
        
        poJSON = loParam.searchRecord(lsValue, lbByCode);
        
        if ("success".equals((String) poJSON.get("result"))){
            if(!loParam.getModel().getProvinceId().equals(c.paAddress.get(lnRow).Town().Province().getProvinceId())){
                c.paAddress.get(lnRow).setTownId("");
                c.paAddress.get(lnRow).setBarangayId("");
                //Reset town model
                c.paAddress.get(lnRow).Town().initialize();
            }
            c.paAddress.get(lnRow).Town().setProvinceId(loParam.getModel().getProvinceId());
            c.paAddress.get(lnRow).Town().Province().setProvinceId(loParam.getModel().getProvinceId());
            c.paAddress.get(lnRow).Town().Province().setDescription(loParam.getModel().getDescription());
        } else {
            c.paAddress.get(lnRow).setTownId("");
            c.paAddress.get(lnRow).setBarangayId("");
            //Reset town model
            c.paAddress.get(lnRow).Town().initialize();
        }
        
        poJSON = new JSONObject();
        poJSON.put("result", "success");
        return poJSON;
    }

    JSONObject searchTown(int lnRow, String lsValue, boolean lbByCode) throws SQLException, GuanzonException{
        if (lsValue == null) lsValue = "";
        
        TownCity loParam = new ParamControllers(app(), log()).TownCity();
        
        if (c.paAddress.get(lnRow).Town().getProvinceId() == null ||
            c.paAddress.get(lnRow).Town().getProvinceId().isEmpty()){
            poJSON = loParam.searchRecord(lsValue, lbByCode);
        } else {
            poJSON = loParam.searchRecord(lsValue, lbByCode, c.paAddress.get(lnRow).Town().getProvinceId());
        }
        
        if ("success".equals((String) poJSON.get("result"))){
            if(!loParam.getModel().getTownId().equals(c.paAddress.get(lnRow).getTownId())){
                c.paAddress.get(lnRow).setBarangayId("");
            }
            c.paAddress.get(lnRow).setTownId(loParam.getModel().getTownId());
            c.paAddress.get(lnRow).Town().setTownId(loParam.getModel().getTownId());
            c.paAddress.get(lnRow).Town().setDescription(loParam.getModel().getDescription());
            c.paAddress.get(lnRow).Town().setProvinceId(loParam.getModel().getProvinceId());
            c.paAddress.get(lnRow).Town().Province().setProvinceId(loParam.getModel().getProvinceId());  
            c.paAddress.get(lnRow).Town().Province().setDescription(loParam.getModel().Province().getDescription());
        } else {
            c.paAddress.get(lnRow).setTownId("");
            c.paAddress.get(lnRow).Town().setTownId("");
            c.paAddress.get(lnRow).Town().setDescription("");
            c.paAddress.get(lnRow).setBarangayId("");
        }
        
        return poJSON;
    }

    JSONObject searchBarangay(int lnRow, String lsValue, boolean lbByCode) throws SQLException, GuanzonException{
        if (lsValue == null) lsValue = "";
        
        Barangay loParam = new ParamControllers(app(), log()).Barangay();
        
        if (c.paAddress.get(lnRow).Town().getTownId() == null ||
            c.paAddress.get(lnRow).Town().getTownId().isEmpty()){
            poJSON = loParam.searchRecord(lsValue, lbByCode);
        } else {
            poJSON = loParam.searchRecord(lsValue, lbByCode, c.paAddress.get(lnRow).Town().getTownId());
        }
        
        if ("success".equals((String) poJSON.get("result"))){
            c.paAddress.get(lnRow).setBarangayId(loParam.getModel().getBarangayId());
            c.paAddress.get(lnRow).Barangay().setBarangayId(loParam.getModel().getBarangayId());
            c.paAddress.get(lnRow).Barangay().setBarangayName(loParam.getModel().getBarangayName());
            
            c.paAddress.get(lnRow).setTownId(loParam.getModel().getTownId());
            c.paAddress.get(lnRow).Town().setTownId(loParam.getModel().getTownId());
            c.paAddress.get(lnRow).Town().setProvinceId(loParam.getModel().Town().getProvinceId());              
            c.paAddress.get(lnRow).Town().Province().setProvinceId(loParam.getModel().Town().Province().getProvinceId());     
            c.paAddress.get(lnRow).Town().Province().setDescription(loParam.getModel().Town().Province().getDescription());               
        } else {
            c.paAddress.get(lnRow).setBarangayId("");
            c.paAddress.get(lnRow).Barangay().setBarangayId("");
            c.paAddress.get(lnRow).Barangay().setBarangayName("");        
        }
        
        return poJSON;
    }

    JSONObject searchContactPerson(String value, boolean byCode){
        
        try{
            
            String lsSQL = c.getSQ_Browse();
            
            String lsCondition = "(c.sClientID IS NOT NULL and d.sClientID IS NOT NULL) "
                                    + "AND a.sClientID IN (SELECT e.sClientID FROM Client_Address e WHERE e.cRecdStat = '1' AND e.cPrimaryx = '1') "
                                    + "AND a.sClientID IN (SELECT f.sClientID FROM Client_Social_Media f WHERE f.cRecdStat = '1')";
            lsSQL = MiscUtil.addCondition(lsSQL, lsCondition);
            poJSON = ShowDialogFX.Search(app(),
                    lsSQL,
                    value,
                    "Birthday»Name»Mobile»Email",
                    "dBirthDte»xFullName»xMobileNo»xEMailAdd",
                    "a.dBirthDte»TRIM(CONCAT(a.sLastName, ', ', a.sFrstName, IF(a.sSuffixNm <> '', CONCAT(' ', a.sSuffixNm, ''), ''), ' ', a.sMiddName))»IFNULL(c.sMobileNo, '')»IFNULL(d.sEMailAdd, '')",
                    byCode ? 0 : 1);

            if (poJSON != null) {
                String lsClientID = (String) poJSON.get("sClientID");
                //Check existing contact person
                poJSON = c.checkExistingContactPerson(lsClientID);
                if ("error".equals((String) poJSON.get("result"))){
                    return poJSON;
                }
                
                //Check contact person existing supplier
                poJSON = c.checkExistingCPSupplier(lsClientID);
                if ("error".equals((String) poJSON.get("result"))){
                    return poJSON;
                }
                
                return c.poContactPerson.getModel().openRecord(lsClientID);
            } else {
                poJSON = new JSONObject();
                poJSON.put("result", "error");
                poJSON.put("message", "No record loaded.");
                return poJSON;
            }

        }catch(Exception e){
            log().severe(e.getMessage());
            
            poJSON = new JSONObject();
            poJSON.put("result", "error");
            poJSON.put("message", e.getMessage());
            return poJSON;
        }
        
    }
}
