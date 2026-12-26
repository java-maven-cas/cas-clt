package ph.com.guanzongroup.cas.clt.ui;

import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.beans.property.ReadOnlyBooleanPropertyBase;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import ph.com.guanzongroup.cas.clt.ui.utility.JFXUtil;
import javafx.fxml.Initializable;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyCode;
import static javafx.scene.input.KeyCode.DOWN;
import static javafx.scene.input.KeyCode.ENTER;
import static javafx.scene.input.KeyCode.F3;
import static javafx.scene.input.KeyCode.UP;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Screen;
import javafx.stage.Stage;
import ph.com.guanzongroup.appdriver.agent.ShowMessageFX;
import ph.com.guanzongroup.appdriver.base.CommonUtils;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.appdriver.base.GuanzonException;
import ph.com.guanzongroup.appdriver.base.LogWrapper;
import ph.com.guanzongroup.appdriver.base.MiscUtil;
import ph.com.guanzongroup.appdriver.constant.ClientType;
import ph.com.guanzongroup.appdriver.constant.EditMode;
import ph.com.guanzongroup.cas.clt.ui.ClientGUI;
import ph.com.guanzongroup.cas.clt.controller.ClientInfo;
import ph.com.guanzongroup.cas.clt.services.ClientControllers;
import ph.com.guanzongroup.cas.clt.ui.model.ModelAddress;
import org.json.simple.JSONObject;
import ph.com.guanzongroup.cas.clt.ui.model.ModelContactPerson;

/**
 * The Contact Person tab of the institution client window (split out of
 * InstitutionNewController; same code): the contact fields' keys and focus,
 * the contact table and checkboxes, and searching / adding a contact person
 * and a contact role.
 */
final class InstitutionContactTab {

    private InstitutionNewController v; //set first in the constructor; read only when an event fires

    InstitutionContactTab(InstitutionNewController foScreen) {
        v = foScreen;
    }

    void txtContactPerson_KeyPressed(KeyEvent event) {
        TextField txtField = (TextField) event.getSource();

        String lsValue = txtField.getText() == null ? "" : txtField.getText();
        int lnIndex = Integer.parseInt(txtField.getId().substring(10, 12));

        switch (event.getCode()) {
            case ENTER:
            case DOWN:
                CommonUtils.SetNextFocus(txtField);
                break;
            case UP:
                CommonUtils.SetPreviousFocus(txtField);
                break;
            case F3:
                
                try {

                switch (lnIndex) {
                    case 0: //client name

                        if (v.poClient.getInstiContactCount() <= 0) {
                            ShowMessageFX.Error(v.getStage(), "Please add row before proceeding!", v.MODULE, null);
                            return;
                        }
                        searchContactPerson(lsValue);
                        break;
                    case 8: //contact role

                        if (v.poClient.getInstiContactCount() <= 0) {
                            ShowMessageFX.Error(v.getStage(), "Please add row before proceeding!", v.MODULE, null);
                            return;
                        }
                        searchContactRole(lsValue);
                        break;
                }
            } catch (Exception e) {
                v.poWrapper.severe(e.getMessage());
            }
            break;
        }
    }

    final ChangeListener<? super Boolean> txtContactPerson_Focus = (o, ov, nv) -> {
        if (!v.pbLoaded) {
            return;
        }

        TextField txtField = (TextField) ((ReadOnlyBooleanPropertyBase) o).getBean();
        int lnIndex = Integer.parseInt(txtField.getId().substring(10, 12));

        String lsValue = txtField.getText();

        if (lsValue == null) {
            return;
        }

        if (!nv) {//lost focus

            switch (lnIndex) {
                case 1: //Position
                    v.poJSON = v.poClient.InstiContact(v.pnContactPerson).setContactPersonPosition(lsValue);

                    if (!"success".equals((String) v.poJSON.get("result"))) {
                        ShowMessageFX.Error(v.getStage(), (String) v.poJSON.get("message"), "Warning", v.MODULE);
                    }

                    txtField.setText(v.poClient.InstiContact(v.pnContactPerson).getContactPersonPosition());
                    break;
                case 6: //Job Title
                    v.poJSON = v.poClient.InstiContact(v.pnContactPerson).setContactJobTitle(lsValue);

                    if (!"success".equals((String) v.poJSON.get("result"))) {
                        ShowMessageFX.Error(v.getStage(), (String) v.poJSON.get("message"), "Warning", v.MODULE);
                    }

                    txtField.setText(v.poClient.InstiContact(v.pnContactPerson).getContactJobTitle());
                    break;
                case 7: //Department
                    v.poJSON = v.poClient.InstiContact(v.pnContactPerson).setsDeprtmnt(lsValue);

                    if (!"success".equals((String) v.poJSON.get("result"))) {
                        ShowMessageFX.Error(v.getStage(), (String) v.poJSON.get("message"), "Warning", v.MODULE);
                    }

                    txtField.setText(v.poClient.InstiContact(v.pnContactPerson).getsDeprtmnt());
                    break;
                case 8: //Role
                    if (lsValue == null || "".equals(lsValue)) {
                        v.poJSON = v.poClient.InstiContact(v.pnContactPerson).setsRoleIDxx(lsValue);
                        if (!"success".equals((String) v.poJSON.get("result"))) {
                            ShowMessageFX.Error(v.getStage(), (String) v.poJSON.get("message"), "Warning", v.MODULE);
                        }
                        v.txtContact08.setText("");
                    }

                    break;

            }

            loadContactPerson();
        } else {//got focus
            txtField.selectAll();
        }
    };

    void initContactPersonGrid() {
        v.contactPerson_data.clear();

        v.indexSocMed01.setStyle("-fx-alignment: CENTER;");
        v.indexSocMed02.setStyle("-fx-alignment: CENTER-LEFT;-fx-padding: 0 0 0 5;");
        v.indexSocMed03.setStyle("-fx-alignment: CENTER-LEFT;-fx-padding: 0 0 0 5;");
        v.indexSocMed04.setStyle("-fx-alignment: CENTER-LEFT;-fx-padding: 0 0 0 5;");

        v.indexSocMed01.setCellValueFactory(new PropertyValueFactory<>("index01"));
        v.indexSocMed02.setCellValueFactory(new PropertyValueFactory<>("index02"));
        v.indexSocMed03.setCellValueFactory(new PropertyValueFactory<>("index03"));
        v.indexSocMed04.setCellValueFactory(new PropertyValueFactory<>("index04"));

        JFXUtil.keepColumnOrder(v.tblSocMed);
        v.tblSocMed.setItems(v.contactPerson_data);
        v.tblSocMed.autosize();
    }

    void loadContactPerson() {

        try {

            v.contactPerson_data.clear();

            if (v.poClient.getInstiContactCount() > 0) {
                for (int lnCtr = 0; lnCtr < v.poClient.getInstiContactCount(); lnCtr++) {

                    v.contactPerson_data.add(new ModelContactPerson(
                            String.valueOf(lnCtr + 1),
                            v.poClient.InstiContact(lnCtr).getContactPersonName(),
                            v.poClient.InstiContact(lnCtr).ContactRole().getsRoleDesc(),
                            v.poClient.InstiContact(lnCtr).getRecordStatus().equalsIgnoreCase("0") ? "Inactive" : "Active"
                    ));
                    //comment aldrich 5/27/2026 , conflicting to if 1 remaining item is inactive, then its primary must be false
                    //set primary contact the first item, only if size is 1
//                    if (poClient.getInstiContactCount() == 1 && lnCtr == 0) {
//                        poClient.InstiContact(0).isPrimaryContactPersion(true);
//                    }
                }
            }
            if (v.pnContactPerson < 0 || v.pnContactPerson >= v.contactPerson_data.size()) {

                if (!v.contactPerson_data.isEmpty()) {
                    /* FOCUS ON FIRST ROW */
                    v.tblSocMed.getSelectionModel().select(v.pnContactPerson);
                    v.tblSocMed.getFocusModel().focus(v.pnContactPerson);
                    v.pnContactPerson = v.tblSocMed.getSelectionModel().getSelectedIndex();
                }
                getSelectedContactPerson();
            } else {
                /* FOCUS ON THE ROW THAT pnRowDetail POINTS TO */
                v.tblSocMed.getSelectionModel().select(v.pnContactPerson);
                v.tblSocMed.getFocusModel().focus(v.pnContactPerson);

                getSelectedContactPerson();
            }

        } catch (SQLException e) {
            v.poWrapper.severe(e.getMessage());
        } catch (GuanzonException e) {
            v.poWrapper.severe(e.getMessage());
        }
    }

    void getSelectedContactPerson() {

        try {

            v.pbLoadingData = true;

            if (v.poClient.getInstiContactCount() > 0) {
                if (v.poClient.InstiContact(v.pnContactPerson).getEditMode() == EditMode.READY || v.poClient.InstiContact(v.pnContactPerson).getEditMode() == EditMode.UPDATE) {
                    v.txtContact00.setDisable(true);
                } else {
                    v.txtContact00.setDisable(false);
                }
                v.txtContact00.setText(v.poClient.InstiContact(v.pnContactPerson).getContactPersonName().trim());
                v.txtContact01.setText(v.poClient.InstiContact(v.pnContactPerson).getContactPersonPosition());
                v.txtContact02.setText(v.poClient.InstiContact(v.pnContactPerson).getMobileNo());
                v.txtContact03.setText(v.poClient.InstiContact(v.pnContactPerson).getLandlineNo());
                v.txtContact04.setText(v.poClient.InstiContact(v.pnContactPerson).getFaxNo());
                v.txtContact05.setText(v.poClient.InstiContact(v.pnContactPerson).getMailAddress());

                v.txtContact06.setText(v.poClient.InstiContact(v.pnContactPerson).getContactJobTitle());
                v.txtContact07.setText(v.poClient.InstiContact(v.pnContactPerson).getsDeprtmnt());

                v.cbContact01.setSelected(("1".equals(v.poClient.InstiContact(v.pnContactPerson).getRecordStatus())));
                v.cbContact02.setSelected(v.poClient.InstiContact(v.pnContactPerson).isPrimaryContactPersion());
                v.cbContact00.setSelected(v.poClient.InstiContact(v.pnContactPerson).getcPayeexxx().equalsIgnoreCase("1"));

                if (v.poClient.InstiContact(v.pnContactPerson).getsRoleIDxx() == null || v.poClient.InstiContact(v.pnContactPerson).getsRoleIDxx().isEmpty()) {
                    v.txtContact08.clear();
                    v.pbLoadingData = false;
                    return;
                }

                v.poJSON = v.poClient.Role().searchRecord(v.poClient.InstiContact(v.pnContactPerson).getsRoleIDxx(), true);
                if (v.poJSON != null) {
                    if ("success".equals((String) v.poJSON.get("result"))) {
                        v.txtContact08.setText(v.poClient.Role().getModel().getsRoleDesc());
                    } else {
                        v.txtContact08.clear();
                        System.out.print(v.poJSON.get("message"));
                    }
                } else {
                    v.txtContact08.clear();
                    System.out.print("No record loaded");
                }

            }
            v.pbLoadingData = false;

        } catch (Exception e) {
            v.poWrapper.severe(e.getMessage());
        }
    }

    void initContactPersonCheckbox() {

        CheckBox[] cbMobileCheckboxes = {v.cbContact01, v.cbContact02, v.cbContact00};

        for (CheckBox checkbox : cbMobileCheckboxes) {

            // Capture the current checkbox
            checkbox.selectedProperty().addListener(new ChangeListener<Boolean>() {
                @Override
                public void changed(ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) {
                    if (!v.pbLoaded) {
                        return;
                    }

                    JSONObject loJSON;
                    String id = checkbox.getId();
                    String numberPart = id.substring(id.length() - 2);

                    try {
                        int number = Integer.parseInt(numberPart);
                        switch (number) {
                            case 0: //Payee
                                loJSON = v.poClient.InstiContact(v.pnContactPerson).setcPayeexxx(checkbox.isSelected() ? "1" : "0");
                                if ("error".equals((String) loJSON.get("result"))) {
                                    ShowMessageFX.Warning(null, "Client", (String) loJSON.get("message"));
                                }
                                break;

                            case 1: // Active
                                loJSON = v.poClient.InstiContact(v.pnContactPerson).setRecordStatus(checkbox.isSelected() ? "1" : "0");
                                if ("error".equals((String) loJSON.get("result"))) {
                                    ShowMessageFX.Warning(null, "Client", (String) loJSON.get("message"));
                                } else {
                                    if (!checkbox.isSelected()) {
                                        v.poClient.InstiContact(v.pnContactPerson).isPrimaryContactPersion(false);
                                    }
                                }
                                loadContactPerson();
                                break;

                            case 2: // Primary
                                loJSON = v.poClient.InstiContact(v.pnContactPerson).isPrimaryContactPersion(checkbox.isSelected() ? true : false);
                                if ("error".equals((String) loJSON.get("result"))) {
                                    ShowMessageFX.Warning(null, "Client", (String) loJSON.get("message"));
                                } else {
                                    if (checkbox.isSelected()) {
                                        v.poClient.InstiContact(v.pnContactPerson).setRecordStatus("1");
                                    }
                                }

                                if (!v.pbLoadingData) {
                                    for (int in = 0; in < v.poClient.getInstiContactCount(); in++) {
                                        if (in != v.pnContactPerson) {
                                            v.poClient.InstiContact(in).isPrimaryContactPersion(false);
                                        }
                                    }
                                }
                                loadContactPerson();
                                break;

                            default:
                                break;
                        }
                    } catch (NumberFormatException e) {
                    }
                }
            });
        }
    }

    void searchContactPerson(String lsValue) throws Exception {

        //change client type temporary for searching client individual
        v.poClient.setClientType(ClientType.INDIVIDUAL);

        v.poJSON = v.poClient.searchContactPerson(lsValue, false);
        if (v.poJSON == null) {
            ShowMessageFX.Warning(v.getStage(), "No record to load", v.MODULE, "");
            return;
        }

        if ("success".equalsIgnoreCase(v.poJSON.get("result").toString())) {
            if (v.poClient.ContactPerson().getModel().getClientId() == null || v.poClient.ContactPerson().getModel().getClientId().isEmpty()) {
                ShowMessageFX.Warning(v.getStage(), "No record loaded", v.MODULE, "");
                return;
            }

            v.poClient.openContactRecord(v.poClient.ContactPerson().getModel().getClientId(), v.pnContactPerson);

            loadContactPerson();
        } else {
            ShowMessageFX.Warning(v.getStage(), (String) v.poJSON.get("message"), v.MODULE, "");
        }

        //change back to institution
        v.poClient.setClientType(ClientType.INSTITUTION);

    }

    void addContactPerson() throws Exception {
        String lsClientId = v.poClient.InstiContact(v.pnContactPerson).getcCPrsonID();

        //initialize Client GUI
        ClientGUI loClient = new ClientGUI();

        loClient.setGRider(v.poGRider);
        loClient.setLogWrapper(null);
        loClient.setCategoryCode((String) v.psCategory);

        //filter client type 
        loClient.setClientType(ClientType.INDIVIDUAL);

        //set search by code
        loClient.setByCode(false);

        //initialize empty client to create new entry, else, load client id
        loClient.setClientId(lsClientId);

        // Get screen bounds
        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();

        //re align current form to left
        v.getStage().setX((v.getStage().getWidth() / 5));

        //show second form to right side
        loClient.setStagePosition((screenBounds.getMaxX() - (v.getStage().getX() + v.getStage().getWidth())), v.getStage().getY());

        //load record
        CommonUtils.showModal(loClient);

        //load if button 
        if (!loClient.isCancelled()) {

            //if closed, re center form
            v.getStage().centerOnScreen();

            v.poClient.openContactRecord(loClient.getClient().getModel().getClientId(), v.pnContactPerson);

            loadContactPerson();
            return;
        } else {

        }

        //if closed, re center form
        v.getStage().centerOnScreen();

    }

    void searchContactRole(String lsValue) throws Exception {

        v.poJSON = v.poClient.Role().searchRecord(lsValue, false);
        if (v.poJSON == null) {
            ShowMessageFX.Warning(v.getStage(), "No record to load", "Search Role", null);
            return;
        }
        if ("error".equalsIgnoreCase((String) v.poJSON.get("result"))) {
            ShowMessageFX.Warning(v.getStage(), v.poJSON.get("message").toString(), "Search Role", null);
            return;
        }

        if (v.poClient.Role().getModel().getRoleIDxx() == null || v.poClient.Role().getModel().getRoleIDxx().isEmpty()) {
            ShowMessageFX.Warning(v.getStage(), "No record loaded", "Search Role", null);
            return;
        }

        v.poClient.InstiContact(v.pnContactPerson).setsRoleIDxx(v.poClient.Role().getModel().getRoleIDxx());

        loadContactPerson();

    }

    void addContactRole() throws Exception {
        String lsRoleId = v.poClient.InstiContact(v.pnContactPerson).getsRoleIDxx();
        v.txtContact08.setText("");
        //initialize Client GUI
        ClientGUI loClient = new ClientGUI();

        loClient.setGRider(v.poGRider);
        loClient.setLogWrapper(null);
        loClient.setCategoryCode((String) v.psCategory);

        //Opens Contact Role Entry Form
        loClient.setClientType("2");

        //set search by code
        loClient.setByCode(false);

        //initialize empty role to create new entry, else, load role id
        loClient.setRoleID("");

        // Get screen bounds
        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();

        //re align current form to left
        v.getStage().setX((v.getStage().getWidth() / 5));

        //show second form to right side
        loClient.setStagePosition((screenBounds.getMaxX() - (v.getStage().getX() + v.getStage().getWidth())), (screenBounds.getMaxY() - (v.getStage().getY() + v.getStage().getHeight())));

        //load record
        CommonUtils.showModal(loClient);

        //load if button 
        if (!loClient.isCancelled()) {

            //if closed, re center form
            v.getStage().centerOnScreen();
            v.poClient.InstiContact(v.pnContactPerson).setsRoleIDxx(loClient.getRole().getModel().getRoleIDxx());

            loadContactPerson();
            return;
        } else {
            v.poClient.InstiContact(v.pnContactPerson).setsRoleIDxx(lsRoleId);
            loadContactPerson();
        }

        //if closed, re center form
        v.getStage().centerOnScreen();

    }
}
