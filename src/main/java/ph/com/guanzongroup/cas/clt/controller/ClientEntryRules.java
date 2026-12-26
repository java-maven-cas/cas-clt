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
 * The entry rules of ClientInfo (split out of it; same code and messages):
 * required names, addresses, mobile numbers, e-mails, social media and contact
 * persons per client type, empty last rows removed, duplicates refused, and the
 * full name / modified-by set before saving.
 */
final class ClientEntryRules {

    private final ClientInfo c;
    private JSONObject poJSON;

    ClientEntryRules(ClientInfo foOwner) {
        c = foOwner;
    }

    private ph.com.guanzongroup.appdriver.base.GRiderCAS app() {
        return c.app();
    }

    JSONObject isEntryOkay() throws SQLException, GuanzonException, CloneNotSupportedException {
        poJSON = new JSONObject();

        //validate master                        
        if (c.getEditMode() == EditMode.ADDNEW || c.getEditMode() == EditMode.UPDATE) {
            
            poJSON = c.poClient.setClientType(c.psClientTp);
            
            //remove empty address
            if (!c.paAddress.isEmpty() && c.paAddress.get(c.paAddress.size() - 1).getAddress().isEmpty()
                && c.paAddress.get(c.paAddress.size() - 1).getTownId().isEmpty() ) {
                c.paAddress.remove(c.paAddress.size() - 1);
            }
            
            //validate address
            switch (c.paAddress.size()) {
                case 0:
                    c.addAddress();
                case 1:
                    //check last row's town id if set
                    if (c.paAddress.get(c.paAddress.size() - 1).getTownId().isEmpty()) {
                        poJSON.put("result", "error");
                        poJSON.put("message", "Town must have a value.");
                        return poJSON;
                    }
                    //check last row's address if set
                    if (c.paAddress.get(c.paAddress.size() - 1).getAddress().isEmpty()) {
                        poJSON.put("result", "error");
                        poJSON.put("message", "Address must have a value.");
                        return poJSON;
                    }
            }

            if (c.poClient.getClientType().equals(ClientType.INDIVIDUAL)) {
                
                if (c.poClient.getLastName().isEmpty()) {
                    poJSON.put("result", "error");
                    poJSON.put("message", "Last name must not be empty.");
                    return poJSON;
                }

                if (c.poClient.getFirstName().isEmpty()) {
                    poJSON.put("result", "error");
                    poJSON.put("message", "First name must not be empty.");
                    return poJSON;
                }
                
                String lsName = ClientInfo.formatFullName( c.poClient.getLastName(),c.poClient.getFirstName(),c.poClient.getSuffixName(),c.poClient.getMiddleName());
                lsName = lsName.trim();
            
                c.poClient.setCompanyName(lsName);
                
                //remove empty mobile
                if (!c.paMobile.isEmpty() && c.paMobile.get(c.paMobile.size() - 1).getMobileNo().isEmpty()) {
                    c.paMobile.remove(c.paMobile.size() - 1);
                }

                //validate mobile
                switch (c.paMobile.size()) {
                    case 0:
                        c.addMobile();
                    case 1:
                        //check last row's mobile if set
                        if (c.paMobile.get(c.paMobile.size() - 1).getMobileNo().isEmpty()) {
                            poJSON.put("result", "error");
                            poJSON.put("message", "Client must have a mobile number.");
                            return poJSON;
                        }
                }
                
                //remove empty email address
                if (!c.paMail.isEmpty() && c.paMail.get(c.paMail.size() - 1).getMailAddress().isEmpty()) {
                    c.paMail.remove(c.paMail.size() - 1);
                }
                
                //validate email address
                switch (c.paMail.size()) {
                   case 0:
                       c.addMail();
                   case 1:
                       //check last row's email address if set
                       if (c.Mail(c.paMail.size() - 1).getMailAddress().isEmpty()) {
                           poJSON.put("result", "error");
                           poJSON.put("message", "Email Address must have a value.");
                           return poJSON;
                       }
               }
                
                //remove empty social medias
                if (!c.paSocMed.isEmpty() && c.paSocMed.get(c.paSocMed.size() - 1).getAccount().isEmpty()) {
                    c.paSocMed.remove(c.paSocMed.size() - 1);
                }
                
                //validate social medias
                switch (c.paSocMed.size()) {
                   case 0:
                       c.addSocMed();
                   case 1:
                       //check last row's social media if set
                       if (c.SocMed(c.paSocMed.size() - 1).getAccount().isEmpty()) {
                           poJSON.put("result", "error");
                           poJSON.put("message", "Social Media must have a value.");
                           return poJSON;
                       }
               }
                    
            } else {
                
                c.poClient.setLastName("");
                c.poClient.setFirstName("");
                c.poClient.setMiddleName("");
                c.poClient.setSuffixName("");

                //check company name
                if (c.poClient.getCompanyName().isEmpty()) {
                    poJSON.put("result", "error");
                    poJSON.put("message", "Company name must not be empty.");
                    return poJSON;
                }
                
                //check category paramter value
                if (c.getCategory() == null || c.getCategory().isEmpty()) {
                    poJSON.put("result", "error");
                    poJSON.put("message", "Invalid category code!");
                    return poJSON;
                }
                
                //remove empty contact person
                if(c.paContact.size() > 0){
                    if (c.paContact.get(c.paContact.size() - 1).getContactPersonName().isEmpty() &&
                            c.paContact.get(c.paContact.size() - 1).getMobileNo().isEmpty() &&
                            c.paContact.size() > 1) {
                        c.paContact.remove(c.paContact.size() - 1);
                    }
                    
                    //check last row's full name and mobile no if set
                    if (c.InstiContact(c.paContact.size() - 1).getContactPersonName().isEmpty() &&
                            c.InstiContact(c.paContact.size() - 1).getMobileNo().isEmpty()) {
                        poJSON.put("result", "error");
                        poJSON.put("message", "Contact person name and mobile number must have a value.");
                        return poJSON;
                    }

                    //check last row's full name if set
                    if (c.InstiContact(c.paContact.size() - 1).getsRoleIDxx().isEmpty()) {
                        poJSON.put("result", "error");
                        poJSON.put("message", "Contact person role must have a value.");
                        return poJSON;
                    }
                } else {
                    poJSON.put("result", "error");
                    poJSON.put("message", "Please add atleast one primary contact!");
                    return poJSON;
                }
            }

            if ("error".equals((String) poJSON.get("result"))) {
                return poJSON;
            }
            
            //Check Duplicate
            //Added by Arsiela 05-26-2026 09:30 AM
            poJSON = c.checkExistingCompanyName();
            if ("error".equals((String) poJSON.get("result"))){
                return poJSON;
            }
            
            poJSON = c.checkExistingAddress();
            if ("error".equals((String) poJSON.get("result"))){
                return poJSON;
            }
            
            if(ClientType.INDIVIDUAL.equals(c.poClient.getClientType())){
                poJSON = c.checkExistingContact();
                if ("error".equals((String) poJSON.get("result"))){
                    return poJSON;
                }

                poJSON = c.checkExistingEmail();
                if ("error".equals((String) poJSON.get("result"))){
                    return poJSON;
                }

                poJSON = c.checkExistingSocMed();
                if ("error".equals((String) poJSON.get("result"))){
                    return poJSON;
                }
            } else if (ClientType.INSTITUTION.equals(c.poClient.getClientType())){
                poJSON = c.checkExistingContactPerson("");
                if ("error".equals((String) poJSON.get("result"))){
                    return poJSON;
                }
            }

            c.poClient.setModifyingId(app().Encrypt(app().getUserID()));
            c.poClient.setModifiedDate(app().getServerDate());
        }

        poJSON = new JSONObject();
        poJSON.put("result", "success");
        return poJSON;
    }
}
