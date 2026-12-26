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

public class ClientInfo extends Parameter{
    Model_Client_Master poClient;
    Model_Client_Mobile poMobile;
    Model_Client_Address poAddress;
    Model_Client_Mail poMail;
    Model_Client_Social_Media poSocMed;
    Model_Client_Institution_Contact poContact;
    Model_Client_Employment poClientEmployment;
    
    Client_Role poRole;
    Client_Master poContactPerson;
    
    ArrayList<Model_Client_Mobile> paMobile;
    ArrayList<Model_Client_Address> paAddress;
    ArrayList<Model_Client_Mail> paMail;
    ArrayList<Model_Client_Social_Media> paSocMed;
    ArrayList<Model_Client_Institution_Contact> paContact;
    
    String psClientTp;
    String psCategory;
    /** Accreditation: a new institution needs at least one contact person marked payee (cas-client 2026-12-05). */
    boolean pbRequired;

    //the parts split out of this class (same package): searches, duplicate checks, entry rules
    private ClientLookups poLookups;
    private ClientDuplicateChecks poDuplicates;

    ClientLookups clientLookups() {
        if (poLookups == null) {
            poLookups = new ClientLookups(this);
        }
        return poLookups;
    }

    private ClientEntryRules poRules;

    ClientEntryRules clientEntryRules() {
        if (poRules == null) {
            poRules = new ClientEntryRules(this);
        }
        return poRules;
    }

    ClientDuplicateChecks clientDuplicateChecks() {
        if (poDuplicates == null) {
            poDuplicates = new ClientDuplicateChecks(this);
        }
        return poDuplicates;
    }

    ph.com.guanzongroup.appdriver.base.GRiderCAS app() {
        return poGRider;
    }

    ph.com.guanzongroup.appdriver.base.LogWrapper log() {
        return logwrapr;
    }
    
    @Override
    public void initialize() throws SQLException, GuanzonException{
        super.initialize();
        pbRequired = false;
        
        psRecdStat = Logical.YES;

        ClientModels model = new ClientModels(poGRider);
        
        poRole = new ClientControllers(poGRider, logwrapr).ClientRole();
        //cas-client took it from the older Client controller (Client().Master()); built the same way here
        poContactPerson = new Client_Master();
        poContactPerson.setApplicationDriver(poGRider);
        poContactPerson.setWithParentClass(true);
        poContactPerson.initialize();
        
        poClient = model.ClientMaster();
        poMobile = model.ClientMobile();               
        poMail = model.ClientMail();
        poAddress = model.ClientAddress();
        poSocMed = model.ClientSocMed();
        poContact = model.ClientInstitutionContact();
        poClientEmployment = model.ClientEmployment();
        
        if (psClientTp == null || psClientTp.isEmpty()) psClientTp = ClientType.INDIVIDUAL;
    }
        
    @Override
    public Model_Client_Master getModel() {
        return poClient;
    }
    
    /** Accreditation sets this: saving a new institution then needs at least one contact person marked payee. */
    public void setRequiredPayeee(boolean requiredPayment) {
        pbRequired = requiredPayment;
    }

    public void setClientType(String clientType){
        psClientTp = clientType;
    }
    
    public Client_Role Role(){
        return poRole;
    }
    
    public Client_Master ContactPerson(){
        return poContactPerson;
    }
    
    public Model_Client_Employment ClientEmployment(){
        return poClientEmployment;
    }

    public Model_Client_Mobile Mobile(int row){
        if (row > paMobile.size() -1) return null;
        
        return paMobile.get(row);
    }
    
    public Model_Client_Address Address(int row){
        if (row > paAddress.size() -1) return null;
        
        return paAddress.get(row);
    }
    
    public Model_Client_Mail Mail(int row){
        if (row > paMail.size() -1) return null;
        
        return paMail.get(row);
    }
    
    public Model_Client_Social_Media SocMed(int row){
        if (row > paSocMed.size() -1) return null;
        
        return paSocMed.get(row);
    }
    
    public Model_Client_Institution_Contact InstiContact(int row){
        if (row > paContact.size() -1) return null;
        
        return paContact.get(row);
    }
    
    public ArrayList<Model_Client_Address> AddressList(){
        return paAddress;
    }
    
    public ArrayList<Model_Client_Institution_Contact> InstiContactList(){
        return paContact;
    }
        
    public int getMobileCount(){
        return paMobile.size();
    }
    
    public int getAddressCount(){
        return paAddress.size();
    }
    
    public int getMailCount(){
        return paMail.size();
    }
    
    public int getSocMedCount(){
        return paSocMed.size();
    }
    
    public int getInstiContactCount(){
        return paContact.size();
    }
    
    public void setCategory(String category){
        psCategory = category;
    }
    
    public String getCategory(){
        return psCategory;
    }

    public JSONObject openClientRecord(String Id) throws SQLException, GuanzonException, CloneNotSupportedException {
        if (!pbInitRec){
            poJSON = new JSONObject();
            poJSON.put("result", "error");
            poJSON.put("message", "Object is not initialized.");
            return poJSON;
        }
        
        poJSON = poClient.openRecord(Id);
        
        if ("success".equals((String) poJSON.get("result"))){
            
            //load addresses
            String lsSQL = "SELECT * FROM Client_Address" +
                            " WHERE sClientID = " + SQLUtil.toSQL(poClient.getClientId()) +
                            " ORDER BY sAddrssID";
            
            paAddress = new ArrayList<>();
            ResultSet loRS = poGRider.executeQuery(lsSQL);
            
            while (loRS.next()){
                Model_Client_Address object = (Model_Client_Address) poAddress.clone();
                object.newRecord();
                
                JSONObject loJSON = object.openRecord(loRS.getString("sAddrssID"));
                
                if ("success".equals((String) loJSON.get("result"))) {
                    lsSQL = "SELECT sTownIDxx, sTownName, sProvIDxx FROM TownCity WHERE sTownIDxx = " + SQLUtil.toSQL(object.getTownId());
                    
                    ResultSet loRx = poGRider.executeQuery(lsSQL);
                    
                    if (loRx.next()){
                        object.Town().setTownId(loRx.getString("sTownIDxx"));
                        object.Town().setDescription(loRx.getString("sTownName"));
                        
                        lsSQL = "SELECT sProvIDxx, sDescript FROM Province WHERE sProvIDxx = " + SQLUtil.toSQL(loRx.getString("sProvIDxx"));
                    
                        loRx = poGRider.executeQuery(lsSQL);
                        
                        if (loRx.next()){
                            object.Town().Province().setProvinceId(loRx.getString("sProvIDxx"));
                            object.Town().Province().setDescription(loRx.getString("sDescript"));
                        }
                    }
                    
                    lsSQL = "SELECT sBrgyIDxx, sBrgyName FROM Barangay WHERE sBrgyIDxx = " + SQLUtil.toSQL(object.getBarangayId());
                    
                    loRx = poGRider.executeQuery(lsSQL);

                    if (loRx.next()){
                        object.Barangay().setBarangayId(loRx.getString("sBrgyIDxx"));
                        object.Barangay().setBarangayName(loRx.getString("sBrgyName"));
                    }

                    paAddress.add(object);                    
                } else 
                    return loJSON;
            }
            
            //load mobile nos
            lsSQL = "SELECT * FROM Client_Mobile" +
                            " WHERE sClientID = " + SQLUtil.toSQL(poClient.getClientId()) +
                            " ORDER BY sMobileID";
            
            loRS = poGRider.executeQuery(lsSQL);
            
            paMobile = new ArrayList<>();
            while (loRS.next()){
                Model_Client_Mobile object = (Model_Client_Mobile) poMobile.clone();
                object.newRecord();
                
                JSONObject loJSON = object.openRecord(loRS.getString("sMobileID"));
                
                if ("success".equals((String) loJSON.get("result"))) 
                    paMobile.add(object);
                else 
                    return loJSON;
            }
            
            //load email addresses
            lsSQL = "SELECT * FROM Client_eMail_Address" +
                            " WHERE sClientID = " + SQLUtil.toSQL(poClient.getClientId()) +
                            " ORDER BY sEmailIDx";
            
            loRS = poGRider.executeQuery(lsSQL);
            
            paMail = new ArrayList<>();
            while (loRS.next()){
                Model_Client_Mail object = (Model_Client_Mail) poMail.clone();
                object.newRecord();
                
                JSONObject loJSON = object.openRecord(loRS.getString("sEmailIDx"));
                
                if ("success".equals((String) loJSON.get("result"))) 
                    paMail.add(object);
                else 
                    return loJSON;
            }
            
            //load social media accounts
            lsSQL = "SELECT * FROM Client_Social_Media" +
                            " WHERE sClientID = " + SQLUtil.toSQL(poClient.getClientId()) +
                            " ORDER BY sSocialID";
            
            loRS = poGRider.executeQuery(lsSQL);
            
            paSocMed = new ArrayList<>();
            while (loRS.next()){
                Model_Client_Social_Media object = (Model_Client_Social_Media) poSocMed.clone();
                object.newRecord();
                
                JSONObject loJSON = object.openRecord(loRS.getString("sSocialID"));
                
                if ("success".equals((String) loJSON.get("result"))) 
                    paSocMed.add(object);
                else 
                    return loJSON;
            }
         
            //load institution contact person
            lsSQL = "SELECT * FROM Client_Institution_Contact_Person"
                    + " WHERE sClientID = " + SQLUtil.toSQL(poClient.getClientId())
                    + " ORDER BY sContctID";
            loRS = poGRider.executeQuery(lsSQL);
            
            boolean lbHasContact = false;
            paContact = new ArrayList<>();
            Model_Client_Institution_Contact object;
            while (loRS.next()) {
                lbHasContact = true;
                object = (Model_Client_Institution_Contact) poContact.clone();
                object.initialize();

                JSONObject loJSON = object.openRecord(loRS.getString("sContctID"));
                if ("success".equals((String) loJSON.get("result"))) {
                    paContact.add(object);
                } else {
                    return loJSON;
                }
            }
            
            if(!lbHasContact){
                object = (Model_Client_Institution_Contact) poContact.clone();
                object.newRecord();
                paContact.add(object);
            }
            
            //Open Client Employment
            if(poClientEmployment == null){
                poClientEmployment = new ClientModels(poGRider).ClientEmployment();
            }
            JSONObject loJSON = poClientEmployment.openRecord(poClient.getClientId());
            if (!"success".equals((String) loJSON.get("result"))) {
                loJSON = poClientEmployment.newRecord();
                if (!"success".equals((String) loJSON.get("result"))) {
                    return loJSON;
                }
            } 
        }

        return poJSON;
    }
    public static String formatFullName(
            String surname,
            String firstName,
            String suffix,
            String middleName) {

        return (cap(surname) + ", "
                + cap(firstName)
                + (isEmpty(suffix) ? "" : " " + cap(suffix))
                + (isEmpty(middleName) ? "" : " " + cap(middleName)))
                .replaceAll("\\s+", " ")
                .trim();
    }

    private static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static String cap(String s) {
        if (isEmpty(s)) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (String word : s.trim().split("\\s+")) {
            sb.append(    Character.toUpperCase(word.charAt(0))   + word.substring(1).toLowerCase()  ).append(" ");
        }
        return sb.toString().trim();
    }
    
    public JSONObject openContactRecord(String Id, int fnRow) throws SQLException, GuanzonException, CloneNotSupportedException {
        if (!pbInitRec){
            poJSON = new JSONObject();
            poJSON.put("result", "error");
            poJSON.put("message", "Object is not initialized.");
            return poJSON;
        }
        
        //open contact record
        poJSON = poContactPerson.getModel().openRecord(Id);
        
        if ("success".equals((String) poJSON.get("result"))){
            
            //get last row and update record (considered new record when added to array list)
            Model_Client_Institution_Contact loContact = (Model_Client_Institution_Contact) InstiContact(fnRow);
            
            loContact.setCategoryCode(psCategory);
            loContact.setClientId(poClient.getClientId());
            loContact.setcCPrsonID(poContactPerson.getModel().getClientId());
            
            //contact person name
            String lsLastnme = poContactPerson.getModel().getLastName() == null ? "" : poContactPerson.getModel().getLastName();
            String lsFrstnme = poContactPerson.getModel().getFirstName()== null ? "" : poContactPerson.getModel().getFirstName();
            String lsMidnme = poContactPerson.getModel().getMiddleName()== null ? "" : poContactPerson.getModel().getMiddleName();
            String lsSuffix = poContactPerson.getModel().getSuffixName()== null ? "" : poContactPerson.getModel().getSuffixName();

            String lsfullname = poContactPerson.getModel().getCompanyName() == null ? "" : formatFullName(lsLastnme,lsFrstnme,lsSuffix,lsMidnme);

            loContact.setContactPersonName(lsfullname);
            
            //load mobile nos
            String lsSQL = "SELECT * FROM Client_Mobile" +
                            " WHERE sClientID = " + SQLUtil.toSQL(poContactPerson.getModel().getClientId()) +
                            " AND cRecdStat = '1'" +
                            " AND cPrimaryx = '1'" +
                            " ORDER BY sMobileID";
            
            ResultSet loRS = poGRider.executeQuery(lsSQL);
            
            while (loRS.next()){
                Model_Client_Mobile object = (Model_Client_Mobile) poMobile.clone();
                object.newRecord();
                
                JSONObject loJSON = object.openRecord(loRS.getString("sMobileID"));
                if ("success".equals((String) loJSON.get("result"))){
                    
                    switch(object.getMobileType()){
                    
                    case "0": //Mobile
                        loContact.setMobileNo(object.getMobileNo());
                        break;
                    case "1": //Telephone
                        loContact.setLandlineNo(object.getMobileNo());
                        break;
                    case "2": //Fax No
                        loContact.setFaxNo(object.getMobileNo());
                    }
                }
            }
            
            //load email addresses
            lsSQL = "SELECT * FROM Client_eMail_Address" +
                            " WHERE sClientID = " + SQLUtil.toSQL(poContactPerson.getModel().getClientId()) +
                            " AND cRecdStat = '1'" +
                            " AND cPrimaryx = '1'" +
                            " ORDER BY sEmailIDx";

            loRS = poGRider.executeQuery(lsSQL);

            while (loRS.next()){
                Model_Client_Mail object = (Model_Client_Mail) poMail.clone();
                object.newRecord();

                JSONObject loJSON = object.openRecord(loRS.getString("sEmailIDx"));
                if ("success".equals((String) loJSON.get("result"))) loContact.setMailAddress(object.getMailAddress());

            }
            
            //load social media accounts
            lsSQL = "SELECT * FROM Client_Social_Media" +
                            " WHERE sClientID = " + SQLUtil.toSQL(poContactPerson.getModel().getClientId()) +
                            " AND cRecdStat = '1'" +
                            " ORDER BY sSocialID";
            
            loRS = poGRider.executeQuery(lsSQL);
            
            //clear exisitng records before initializing data
            loContact.setSocMedAccount1("");
            loContact.setSocMedAccount2("");
            loContact.setSocMedAccount3("");
            
            while (loRS.next()){
                Model_Client_Social_Media object = (Model_Client_Social_Media) poSocMed.clone();
                object.newRecord();
                
                //set first 3 accounts of contact social media
                JSONObject loJSON = object.openRecord(loRS.getString("sSocialID"));
                switch(loRS.getRow()){
                    
                    case 1:
                        if ("success".equals((String) loJSON.get("result"))) loContact.setSocMedAccount1(object.getAccount());
                        break;
                    case 2:
                        if ("success".equals((String) loJSON.get("result"))) loContact.setSocMedAccount2(object.getAccount());
                    break;
                    case 3:
                        if ("success".equals((String) loJSON.get("result"))) loContact.setSocMedAccount3(object.getAccount());
                    break;
                }
            }
        }

        return poJSON;
    }
    
    public JSONObject addMobile() throws CloneNotSupportedException{
        poJSON = new JSONObject();
        
        if (!pbInitRec){
            poJSON.put("result", "error");
            poJSON.put("message", "Object is not initialized.");
            return poJSON;
        }
        
        if (getEditMode() != EditMode.ADDNEW && getEditMode() != EditMode.UPDATE){
            poJSON.put("result", "error");
            poJSON.put("message", "Invalid edit mode. Unable to add mobile.");
            return poJSON;
        }
         
        if (paMobile.size() > 0){
            if (paMobile.get(getMobileCount() - 1).getMobileNo().isEmpty()){
                poJSON.put("result", "error");
                poJSON.put("message", "Unable to add new mobile record.\n\nLast record is still empty.");
                return poJSON;
            }
        }
        
        Model_Client_Mobile object = new ClientModels(poGRider).ClientMobile();//(Model_Client_Mobile) poMobile.clone();
        object.newRecord();

        paMobile.add(object);
        
        poJSON.put("result", "success");
        return poJSON;
    }
    
    public JSONObject addAddress() throws CloneNotSupportedException, SQLException{
        poJSON = new JSONObject();
        
        if (!pbInitRec){
            poJSON.put("result", "error");
            poJSON.put("message", "Object is not initialized.");
            return poJSON;
        }
        
        if (getEditMode() != EditMode.ADDNEW && getEditMode() != EditMode.UPDATE){
            poJSON.put("result", "error");
            poJSON.put("message", "Invalid edit mode. Unable to add mobile.");
            return poJSON;
        }
         
        if (paAddress.size() > 0){
            if (paAddress.get(getAddressCount() - 1).getAddress().isEmpty()){
                poJSON.put("result", "error");
                poJSON.put("message", "Unable to add new address record.\n\nLast record's address is still empty.");
                return poJSON;
            }
            
            if (paAddress.get(getAddressCount() - 1).getTownId().isEmpty()){
                poJSON.put("result", "error");
                poJSON.put("message", "Unable to add new address record.\n\nLast record's town is still empty.");
                return poJSON;
            }
        }
        
        Model_Client_Address object = new ClientModels(poGRider).ClientAddress(); //(Model_Client_Address) poaddress.clone();
        object.newRecord();

        paAddress.add(object);
        
        poJSON.put("result", "success");
        return poJSON;
    }
    
    public JSONObject addMail() throws CloneNotSupportedException{
        poJSON = new JSONObject();
        
        if (!pbInitRec){
            poJSON.put("result", "error");
            poJSON.put("message", "Object is not initialized.");
            return poJSON;
        }
        
        if (getEditMode() != EditMode.ADDNEW && getEditMode() != EditMode.UPDATE){
            poJSON.put("result", "error");
            poJSON.put("message", "Invalid edit mode. Unable to add mobile.");
            return poJSON;
        }
         
        if (paMail.size() > 0){
            if (paMail.get(getMailCount()- 1).getMailAddress().isEmpty()){
                poJSON.put("result", "error");
                poJSON.put("message", "Unable to add new email record.\n\nLast record is still empty.");
                return poJSON;
            }
        }
        
        Model_Client_Mail object = new ClientModels(poGRider).ClientMail();//(Model_Client_Mail) poMail.clone();
        object.newRecord();

        paMail.add(object);
        
        poJSON.put("result", "success");
        return poJSON;
    }
    
    public JSONObject addSocMed() throws CloneNotSupportedException{
        poJSON = new JSONObject();
        
        if (!pbInitRec){
            poJSON.put("result", "error");
            poJSON.put("message", "Object is not initialized.");
            return poJSON;
        }
        
        if (getEditMode() != EditMode.ADDNEW && getEditMode() != EditMode.UPDATE){
            poJSON.put("result", "error");
            poJSON.put("message", "Invalid edit mode. Unable to add mobile.");
            return poJSON;
        }
         
        if (paSocMed.size() > 0){
            if (paSocMed.get(getSocMedCount()- 1).getAccount().isEmpty()){
                poJSON.put("result", "error");
                poJSON.put("message", "Unable to add new social media record.\n\nLast record is still empty.");
                return poJSON;
            }
        }
        
        Model_Client_Social_Media object = new ClientModels(poGRider).ClientSocMed();//(Model_Client_Social_Media) poSocMed.clone();
        object.newRecord();

        paSocMed.add(object);
        
        poJSON.put("result", "success");
        return poJSON;
    }
    
    public JSONObject addInstiContact() throws CloneNotSupportedException, SQLException{
        poJSON = new JSONObject();
        
        if (!pbInitRec){
            poJSON.put("result", "error");
            poJSON.put("message", "Object is not initialized.");
            return poJSON;
        }
        
        if (getEditMode() != EditMode.ADDNEW && getEditMode() != EditMode.UPDATE){
            poJSON.put("result", "error");
            poJSON.put("message", "Invalid edit mode. Unable to add mobile.");
            return poJSON;
        }
         
        if (paContact.size() > 0){
            
            if (paContact.get(getInstiContactCount()- 1).getContactPersonName().isEmpty()){
                poJSON.put("result", "error");
                poJSON.put("message", "Unable to add new contact person record.\n\nLast record's name is still empty.");
                return poJSON;
            }
            
            if (paContact.get(getInstiContactCount()- 1).getMobileNo().isEmpty()){
                poJSON.put("result", "error");
                poJSON.put("message", "Unable to add new contact person record.\n\nLast record's mobile number is still empty.");
                return poJSON;
            }
            
            if (paContact.get(getInstiContactCount()- 1).getsRoleIDxx().isEmpty()){
                poJSON.put("result", "error");
                poJSON.put("message", "Unable to add new contact person record.\n\nLast record's role is still empty.");
                return poJSON;
            }
        }
        
        Model_Client_Institution_Contact object = new ClientModels(poGRider).ClientInstitutionContact();//(Model_Client_Institution_Contact) poContact.clone();
        object.newRecord();
        
        paContact.add(object);
        
        poJSON.put("result", "success");
        return poJSON;
    }

    public JSONObject searchBirthPlace(String lsValue) throws SQLException, GuanzonException {
        poJSON = clientLookups().searchBirthPlace(lsValue);
        return poJSON;
    }
    
    public JSONObject searchCitizenship(String lsValue) throws SQLException, GuanzonException {
        poJSON = clientLookups().searchCitizenship(lsValue);
        return poJSON;
    }
    
    //Added by Arsiela- 05-23-2026
    public JSONObject searchSpouse(String lsValue) throws SQLException, GuanzonException {
        poJSON = clientLookups().searchSpouse(lsValue);
        return poJSON;
    }
    
    public String getSpouseName() throws SQLException, GuanzonException {
        return clientLookups().getSpouseName();
    }
    
    public JSONObject searcbNationality(String lsValue, boolean byCode) throws SQLException, GuanzonException {
        poJSON = clientLookups().searcbNationality(lsValue, byCode);
        return poJSON;
    }
    
    public JSONObject searchProvince(int lnRow, String lsValue, boolean lbByCode) throws SQLException, GuanzonException {
        poJSON = clientLookups().searchProvince(lnRow, lsValue, lbByCode);
        return poJSON;
    }
    
    public JSONObject searchTown(int lnRow, String lsValue, boolean lbByCode) throws SQLException, GuanzonException {
        poJSON = clientLookups().searchTown(lnRow, lsValue, lbByCode);
        return poJSON;
    }
    
    public JSONObject searchBarangay(int lnRow, String lsValue, boolean lbByCode) throws SQLException, GuanzonException {
        poJSON = clientLookups().searchBarangay(lnRow, lsValue, lbByCode);
        return poJSON;
    }
    
    public JSONObject searchContactPerson(String value, boolean byCode) {
        poJSON = clientLookups().searchContactPerson(value, byCode);
        return poJSON;
    }

    @Override
    public JSONObject isEntryOkay() throws SQLException, GuanzonException, CloneNotSupportedException {
        poJSON = clientEntryRules().isEntryOkay();
        return poJSON;
    }
    
    /**
     * Check Existing Company Name
     * @return
     * @throws SQLException
     * @throws GuanzonException 
     */
    JSONObject checkExistingCompanyName() throws SQLException, GuanzonException {
        poJSON = clientDuplicateChecks().checkExistingCompanyName();
        return poJSON;
    }
    
    
    public JSONObject checkExistingAddress() throws SQLException, GuanzonException {
        poJSON = clientDuplicateChecks().checkExistingAddress();
        return poJSON;
    }
    
    public String getFullAddress(int row) throws SQLException, GuanzonException {
        return clientDuplicateChecks().getFullAddress(row);
    }
    
    public JSONObject checkExistingContact() throws SQLException, GuanzonException {
        poJSON = clientDuplicateChecks().checkExistingContact();
        return poJSON;
    }
    
    public JSONObject checkExistingEmail() throws SQLException, GuanzonException {
        poJSON = clientDuplicateChecks().checkExistingEmail();
        return poJSON;
    }
    
    public JSONObject checkExistingSocMed() throws SQLException, GuanzonException {
        poJSON = clientDuplicateChecks().checkExistingSocMed();
        return poJSON;
    }
    
    public JSONObject checkExistingContactPerson(String fsClientId) throws SQLException, GuanzonException {
        poJSON = clientDuplicateChecks().checkExistingContactPerson(fsClientId);
        return poJSON;
    }
    
    public JSONObject checkExistingCPSupplier(String fsClientId) throws SQLException, GuanzonException {
        poJSON = clientDuplicateChecks().checkExistingCPSupplier(fsClientId);
        return poJSON;
    }

    @Override
    protected JSONObject initFields() throws SQLException, GuanzonException{        
        poMobile.initialize();
        poMobile.newRecord();
        
        poAddress.initialize();
        poAddress.newRecord();
        
        poMail.initialize();
        poMail.newRecord();
        
        poSocMed.initialize();
        poSocMed.newRecord();
        
        poContact.initialize();
        poContact.newRecord();
        
        poClientEmployment = new ClientModels(poGRider).ClientEmployment();
        poClientEmployment.initialize();
        poClientEmployment.newRecord();
        
        paMobile = new ArrayList<>();
        paMobile.add(poMobile);
        
        paAddress = new ArrayList<>();
        paAddress.add(poAddress);
        
        paMail = new ArrayList<>();
        paMail.add(poMail);
        
        paSocMed = new ArrayList<>();
        paSocMed.add(poSocMed);
        
        paContact = new ArrayList<>();
        paContact.add(poContact);
        
        poJSON = new JSONObject();
        poJSON.put("result", "success");
        
        return poJSON;
    }
    
    @Override
    protected JSONObject willSave() throws SQLException, GuanzonException{
        
        if (getEditMode() == EditMode.ADDNEW || getEditMode() == EditMode.UPDATE){
            
            //assign master client id (INDIVIDUAL OR INSTITUTION)
            if (getEditMode() == EditMode.ADDNEW){
                poClient.setClientId(MiscUtil.getNextCode(poClient.getTable(), "sClientID", true, poGRider.getGConnection().getConnection(), poGRider.getBranchCode()));
            }
            
            //assign client ids to details
            int lnCtr;
            
            //CONTACT ADDRESS
            Model_Client_Address loAddress;
            int lnPrimaryAddr = 0;
            
            for (lnCtr = 0; lnCtr <= paAddress.size() - 1; lnCtr++){
                
                loAddress = paAddress.get(lnCtr);
                if (loAddress.getAddress().isEmpty() && loAddress.getTownId().isEmpty()) {
                    paAddress.remove(lnCtr);
                    break;
                }
                loAddress.setClientId(poClient.getClientId());
                
                //if (paAddress.size() == 1) loAddress.isPrimaryAddress(true);
                if (loAddress.isPrimaryAddress()) lnPrimaryAddr += 1;
            }
            
            if (lnPrimaryAddr > 1) {
                poJSON = new JSONObject();
                poJSON.put("result", "error");
                poJSON.put("message", "Only one address should be primary!\nPlease check address.");
                return poJSON;
            }
            if (lnPrimaryAddr <= 0) {
                poJSON = new JSONObject();
                poJSON.put("result", "error");
                poJSON.put("message", "Please select atleast one primary address!");
                return poJSON;
            }
           
            //initialize contact person for supplier account or individual contact entry
            if (getModel().getClientType().equals(ClientType.INSTITUTION)){
                
                Model_Client_Institution_Contact loContact;
                int lnPrimaryContact = 0;
                
                for (lnCtr = 0; lnCtr <= paContact.size() - 1; lnCtr++){
                    loContact = paContact.get(lnCtr);

                    //remove row if empty
                    if (loContact.getContactPersonName().isEmpty()) {
                        paContact.remove(lnCtr);
                        break;
                    }
                    
                    /**
                     see method openContactRecord()
                     initialization of primary ids are moved here by searched individual client
                     GUILLIER 2026/03/10
                     **/
                    
                    if (loContact.isPrimaryContactPersion()) lnPrimaryContact += 1;
                }

                if (lnPrimaryContact > 1) {
                    poJSON = new JSONObject();
                    poJSON.put("result", "error");
                    poJSON.put("message", "Only one contact person should be primary active!\nPlease check contact details.");
                    return poJSON;
                }

                if (lnPrimaryContact <= 0) {
                    poJSON = new JSONObject();
                    poJSON.put("result", "error");
                    poJSON.put("message", "Please select atleast one primary contact!");
                    return poJSON;
                 }

            }else{
                
                //MOBILE NUMBER
                Model_Client_Mobile loMobile;
                int lnPrimaryMobile = 0;

                for (lnCtr = 0; lnCtr <= paMobile.size() - 1; lnCtr++){
                    loMobile = paMobile.get(lnCtr);

                    if (loMobile.getMobileNo().isEmpty()) {
                        paMobile.remove(lnCtr);
                        break;
                    }

                    loMobile.setClientId(poClient.getClientId());
                    loMobile.setMobileNetwork(CommonUtils.classifyNetwork(loMobile.getMobileNo()));

                    //get primary mobile
                    if (loMobile.isPrimaryMobile()) lnPrimaryMobile += 1;
                }

                if (lnPrimaryMobile > 1) {
                    poJSON = new JSONObject();
                    poJSON.put("result", "error");
                    poJSON.put("message", "Only one mobile should be primary!\nPlease check address.");
                    return poJSON;
                }
                if (lnPrimaryMobile <= 0) {
                    poJSON = new JSONObject();
                    poJSON.put("result", "error");
                    poJSON.put("message", "Please select atleast one primary mobile!");
                    return poJSON;
                }
                
                //CONTACT EMAIL
                Model_Client_Mail loMail;
                int lnPrimaryMail = 0;

                for (lnCtr = 0; lnCtr <= paMail.size() - 1; lnCtr++){
                    loMail = paMail.get(lnCtr);

                    if (loMail.getMailAddress().isEmpty()) {
                        paMail.remove(lnCtr);
                        break;
                    }
                    loMail.setClientId(poClient.getClientId());

                    if (loMail.isPrimaryEmail()) lnPrimaryMail += 1;
                }

                if (lnPrimaryMail > 1) {
                    poJSON = new JSONObject();
                    poJSON.put("result", "error");
                    poJSON.put("message", "Only one email should be primary!\nPlease check address.");
                    return poJSON;
                }
                if (lnPrimaryMail <= 0) {
                    poJSON = new JSONObject();
                    poJSON.put("result", "error");
                    poJSON.put("message", "Please select atleast one primary email!");
                    return poJSON;
                }

                //CONTACT SOCIAL MEDIA
                Model_Client_Social_Media loSocMed;
                for (lnCtr = 0; lnCtr <= paSocMed.size() - 1; lnCtr++){
                    loSocMed = paSocMed.get(lnCtr);

                    if (loSocMed.getAccount().isEmpty()) {
                        paSocMed.remove(lnCtr);
                        break;
                    }
                    loSocMed.setClientId(poClient.getClientId());
                }
                
            }
            
            //Validate Client Employment
            boolean lbHasClientEmp = poClientEmployment.getEmployerName() != null && !"".equals(poClientEmployment.getEmployerName());
            if(lbHasClientEmp){
                if(poClientEmployment.getBusinessAddress() == null || "".equals(poClientEmployment.getBusinessAddress())){
                    poJSON = new JSONObject();
                    poJSON.put("result", "error");
                    poJSON.put("message", "Employer / Business address cannot be empty.");
                    return poJSON;
                }
            } else {
                lbHasClientEmp =  poClientEmployment.getBusinessAddress() != null && !"".equals(poClientEmployment.getBusinessAddress());
                if(lbHasClientEmp){
                    if(poClientEmployment.getEmployerName() == null || "".equals(poClientEmployment.getEmployerName())){
                        poJSON = new JSONObject();
                        poJSON.put("result", "error");
                        poJSON.put("message", "Employer / Business name cannot be empty.");
                        return poJSON;
                    }
                }
            }
            
            if(lbHasClientEmp){
                if(poClientEmployment.getPosition() == null || "".equals(poClientEmployment.getPosition())){
                    poJSON = new JSONObject();
                    poJSON.put("result", "error");
                    poJSON.put("message", "Position cannot be empty.");
                    return poJSON;
                }
                if(poClientEmployment.getWorkYears() <= 0){
                    poJSON = new JSONObject();
                    poJSON.put("result", "error");
                    poJSON.put("message", "Work years cannot be empty.");
                    return poJSON;
                }
            }
        }
        
        poJSON = new JSONObject();
        poJSON.put("result", "success");
        poJSON.put("message", "Record has been saved");
        return poJSON;
    }
    
    @Override
    protected JSONObject saveOthers() throws SQLException, GuanzonException{     
        Model_Client_Mobile loMobile;
        Model_Client_Address loAddress;
        Model_Client_Mail loMail;
        Model_Client_Social_Media loSocMed;
        Model_Client_Institution_Contact loContact;
        
        int lnCtr;
        
        if (!paAddress.isEmpty()){
            for (lnCtr = 0; lnCtr <= paAddress.size() - 1; lnCtr++){
                loAddress = paAddress.get(lnCtr);

                if (loAddress.getEditMode() == EditMode.ADDNEW){
                    loAddress.setModifiedDate(poGRider.getServerDate());
                    poJSON = loAddress.saveRecord();
                    if (!"success".equals((String) poJSON.get("result"))) return poJSON;
                } else {
                    //validate if record is modified
                    loAddress.updateRecord();
                    loAddress.setModifiedDate(poGRider.getServerDate());
                    loAddress.saveRecord();
                }
            }
        }
        
        //save contact via supplier entry or indiviual contact person
        if (getModel().getClientType().equals(ClientType.INSTITUTION)){
            
            if (!paContact.isEmpty()){
                
                //save record for current entries
                for (lnCtr = 0; lnCtr <= paContact.size() - 1; lnCtr++){
                    loContact = paContact.get(lnCtr);

                    if (loContact.getEditMode() == EditMode.ADDNEW){
                        loContact.setClientId(poClient.getClientId());
                        loContact.setModifiedDate(poGRider.getServerDate());
                        poJSON = loContact.saveRecord();
                        if (!"success".equals((String) poJSON.get("result"))) return poJSON;
                        
                    } else {
                        //validate if record is modified
                        poJSON = loContact.updateRecord();
                        if (!"success".equals((String) poJSON.get("result"))) return poJSON;
                        loContact.isPrimaryContactPersion(loContact.isPrimaryContactPersion());
                        loContact.setModifiedDate(poGRider.getServerDate());
                        poJSON = loContact.saveRecord();
                        if (!"success".equals((String) poJSON.get("result"))) return poJSON;
                    }
                }
            }
        }else {
            
            if (!paMobile.isEmpty()){
                for (lnCtr = 0; lnCtr <= paMobile.size() - 1; lnCtr++){
                    loMobile = paMobile.get(lnCtr);

                    if (loMobile.getEditMode() == EditMode.ADDNEW){
                        loMobile.setModifiedDate(poGRider.getServerDate());
                        poJSON = loMobile.saveRecord();
                        if (!"success".equals((String) poJSON.get("result"))) return poJSON;
                    } else {
                        //validate if record is modified
                        loMobile.updateRecord();
                        loMobile.setModifiedDate(poGRider.getServerDate());
                        loMobile.saveRecord();
                    }
                }
            }
            
            if (!paMail.isEmpty()){
                for (lnCtr = 0; lnCtr <= paMail.size() - 1; lnCtr++){
                    loMail = paMail.get(lnCtr);

                    if (loMail.getEditMode() == EditMode.ADDNEW){
                        loMail.setModifiedDate(poGRider.getServerDate());
                        poJSON = loMail.saveRecord();
                        if (!"success".equals((String) poJSON.get("result"))) return poJSON;
                    } else {
                        //validate if record is modified
                        loMail.updateRecord();
                        loMail.setModifiedDate(poGRider.getServerDate());
                        loMail.saveRecord();
                    }
                }
            }
            
            if (!paSocMed.isEmpty()){
                for (lnCtr = 0; lnCtr <= paSocMed.size() - 1; lnCtr++){
                    loSocMed = paSocMed.get(lnCtr);

                    if (loSocMed.getEditMode() == EditMode.ADDNEW){
                        loSocMed.setModifiedDate(poGRider.getServerDate());
                        poJSON = loSocMed.saveRecord();
                        if (!"success".equals((String) poJSON.get("result"))) return poJSON;
                    } else {
                        //validate if record is modified
                        loSocMed.updateRecord();
                        loSocMed.setModifiedDate(poGRider.getServerDate());
                        loSocMed.saveRecord();
                    }
                }
            }
            
            if(poClientEmployment != null){
                boolean lbHasClientEmp = true;
                if(poClientEmployment.getEditMode() == EditMode.ADDNEW){
                    lbHasClientEmp = poClientEmployment.getEmployerName() != null && !"".equals(poClientEmployment.getEmployerName());
                    if(!lbHasClientEmp){
                        lbHasClientEmp = poClientEmployment.getBusinessAddress() != null && !"".equals(poClientEmployment.getBusinessAddress());
                    }
                    if(!lbHasClientEmp){
                        lbHasClientEmp = poClientEmployment.getIncomeSource() != null && !"".equals(poClientEmployment.getIncomeSource());
                    }
                    if(!lbHasClientEmp){
                        lbHasClientEmp = poClientEmployment.getOfficeEmail() != null && !"".equals(poClientEmployment.getOfficeEmail());
                    }
                    if(!lbHasClientEmp){
                        lbHasClientEmp = poClientEmployment.getPosition() != null && !"".equals(poClientEmployment.getPosition());
                    }
                    if(!lbHasClientEmp){
                        lbHasClientEmp = poClientEmployment.getDependents() > 0;
                    }
                    if(!lbHasClientEmp){
                        lbHasClientEmp = poClientEmployment.getAddressYears() > 0;
                    }
                    if(!lbHasClientEmp){
                        lbHasClientEmp = poClientEmployment.getWorkYears() > 0;
                    }
                }
                
                if(lbHasClientEmp){
                    if(poClientEmployment.getEditMode() == EditMode.ADDNEW) {
                        poClientEmployment.setClientId(poClient.getClientId());//save
                        poJSON = poClientEmployment.saveRecord();
                        if (!"success".equals((String) poJSON.get("result"))) {
                            return poJSON;
                        }
                    } else {
                        poClientEmployment.updateRecord();
                        poJSON = poClientEmployment.saveRecord();
                        if (!"success".equals((String) poJSON.get("result"))) {
                            return poJSON;
                        }
                    }
                }
            }
            
        }
        
        poJSON = new JSONObject();
        poJSON.put("result", "success");
        poJSON.put("message", "Record has been saved");
        return poJSON;
    }
   
    @Override
    public JSONObject searchRecord(String value, boolean byCode) throws SQLException, GuanzonException{
        try{
            
            String lsSQL = getSQ_Browse();
        
            poJSON = ShowDialogFX.Search(poGRider,
                    lsSQL,
                    value,
                    "Birthday»Name»Mobile»Email",
                    "dBirthDte»xFullName»xMobileNo»xEMailAdd",
                    "a.dBirthDte»TRIM(CONCAT(a.sLastName, ', ', a.sFrstName, IF(a.sSuffixNm <> '', CONCAT(' ', a.sSuffixNm, ''), ''), ' ', a.sMiddName))»IFNULL(c.sMobileNo, '')»IFNULL(d.sEMailAdd, '')",
                    byCode ? 0 : 1);

            if (poJSON != null) {
                return poClient.openRecord((String) poJSON.get("sClientID"));
            } else {
                poJSON = new JSONObject();
                poJSON.put("result", "error");
                poJSON.put("message", "No record loaded.");
                return poJSON;
            }

        }catch(Exception e){
            logwrapr.severe(e.getMessage());
            
            poJSON = new JSONObject();
            poJSON.put("result", "error");
            poJSON.put("message", e.getMessage());
            return poJSON;
        }
    }
    
    @Override
    public String getSQ_Browse(){
        String lsCondition = "";

        if (psRecdStat.length() > 1) {
            for (int lnCtr = 0; lnCtr <= psRecdStat.length() - 1; lnCtr++) {
                lsCondition += ", " + SQLUtil.toSQL(Character.toString(psRecdStat.charAt(lnCtr)));
            }

            lsCondition = "a.cRecdStat IN (" + lsCondition.substring(2) + ")";
        } else {
            lsCondition = "a.cRecdStat = " + SQLUtil.toSQL(psRecdStat);
        }               
        
        String lsSQL = "SELECT" +
                            "  a.sClientID" +
                            ", a.cClientTp" +
                            ", a.sLastName" +
                            ", a.sFrstName" +
                            ", a.sMiddName" +
                            ", a.sSuffixNm" +
                            ", a.sMaidenNm" +
                            ", a.sCompnyNm xFullName" +
                            ", a.cGenderCd" +
                            ", a.cCvilStat" +
                            ", a.sCitizenx" +
                            ", a.dBirthDte" +
                            ", a.sBirthPlc" +
                            ", a.sAddlInfo" +
                            ", a.sSpouseID" +
                            ", a.sTaxIDNox" +
                            ", a.sLTOIDxxx" +
                            ", a.sPHBNIDxx" +
                            ", a.cLRClient" +
                            ", a.cMCClient" +
                            ", a.cSCClient" +
                            ", a.cSPClient" +
                            ", a.cCPClient" +
                            ", a.cRecdStat" +
                            ", a.sModified" +
                            ", a.dModified" +
                            ", TRIM(CONCAT(a.sLastName, ', ', a.sFrstName, IF(a.sSuffixNm <> '', CONCAT(' ', a.sSuffixNm, ''), ''), ' ', a.sMiddName)) xFullName " +
                            ", IFNULL(c.sMobileNo, '') xMobileNo" +
                            ", IFNULL(d.sEMailAdd, '') xEMailAdd" +
                        " FROM Client_Master a" +
                            " LEFT JOIN Client_Mobile c ON a.sClientID = c.sClientID AND c.cPrimaryx = '1'" +
                            " LEFT JOIN Client_eMail_Address d ON a.sClientID = d.sClientID AND d.cPrimaryx = '1'" ;
        
        lsSQL = MiscUtil.addCondition(lsSQL, lsCondition);
        
        if (psClientTp.length() > 1) {
            for (int lnCtr = 0; lnCtr <= psClientTp.length() - 1; lnCtr++) {
                lsCondition += ", " + SQLUtil.toSQL(Character.toString(psClientTp.charAt(lnCtr)));
            }

            lsCondition = "a.cClientTp IN (" + lsCondition.substring(2) + ")";
        } else {
            lsCondition = "a.cClientTp = " + SQLUtil.toSQL(psClientTp);
        }      
        
        lsSQL = MiscUtil.addCondition(lsSQL, lsCondition);
        
        return MiscUtil.addCondition(lsSQL, lsCondition);
    }
}
