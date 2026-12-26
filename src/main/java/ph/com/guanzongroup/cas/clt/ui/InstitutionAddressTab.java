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
 * The company address part of the institution client window (split out of
 * InstitutionNewController; same code): the address fields' keys and focus,
 * the address table, the row checkboxes and loading the selected row.
 */
final class InstitutionAddressTab {

    private InstitutionNewController v; //set first in the constructor; read only when an event fires

    InstitutionAddressTab(InstitutionNewController foScreen) {
        v = foScreen;
    }

    void txtAddress_KeyPressed(KeyEvent event) {
        TextField txtField = (TextField) event.getSource();
        int lnIndex = Integer.parseInt(txtField.getId().substring(10, 12));

        String lsValue = txtField.getText();

        try {
            if (event.getCode() == F3 || event.getCode() == ENTER) {
                switch (lnIndex) {

                    case 3: //province
                        v.poJSON = v.poClient.searchProvince(v.pnCompany, lsValue, false);

                        if ("success".equals((String) v.poJSON.get("result"))) {
                            txtField.setText(v.poClient.Address(v.pnCompany).Town().Province().getDescription());
                            loadRecordAddress();
                            CommonUtils.SetNextFocus(txtField);
                            event.consume();
                        }
                        break;
                    case 4: //town
                        v.poJSON = v.poClient.searchTown(v.pnCompany, lsValue, false);

                        if ("success".equals((String) v.poJSON.get("result"))) {
                            txtField.setText(v.poClient.Address(v.pnCompany).Town().getDescription());
                            v.txtAddress03.setText(v.poClient.Address(v.pnCompany).Town().Province().getDescription());
                            loadRecordAddress();
                            CommonUtils.SetNextFocus(txtField);
                            event.consume();
                        }
                        break;
                    case 5: //barangay
                        v.poJSON = v.poClient.searchBarangay(v.pnCompany, lsValue, false);

                        if ("success".equals((String) v.poJSON.get("result"))) {
                            txtField.setText(v.poClient.Address(v.pnCompany).Barangay().getBarangayName());
                            v.txtAddress04.setText(v.poClient.Address(v.pnCompany).Town().getDescription());
                            v.txtAddress03.setText(v.poClient.Address(v.pnCompany).Town().Province().getDescription());
                            loadRecordAddress();
                            CommonUtils.SetNextFocus(txtField);
                            event.consume();
                        }
                        break;
                }
            }
        } catch (SQLException | GuanzonException e) {
            ShowMessageFX.Error(v.getStage(), e.getMessage(), "Error", v.MODULE);
            v.getStage().close();
        }

        switch (event.getCode()) {
            case ENTER:
            case DOWN:
                CommonUtils.SetNextFocus(txtField);
                break;
            case UP:
                CommonUtils.SetPreviousFocus(txtField);
        }
    }

    final ChangeListener<? super Boolean> txtAddress_Focus = (o, ov, nv) -> {
        if (!v.pbLoaded) {
            return;
        }

        TextField txtField = (TextField) ((ReadOnlyBooleanPropertyBase) o).getBean();
        int lnIndex = Integer.parseInt(txtField.getId().substring(10, 12));

        String lsValue = txtField.getText();

        if (lsValue == null) {
            lsValue = "";
        }

        if (!nv) {//lost focus
            switch (lnIndex) {
                case 0: //company name
                    v.poJSON = v.poClient.getModel().setCompanyName(lsValue);

                    if (!"success".equals((String) v.poJSON.get("result"))) {
                        ShowMessageFX.Error(v.getStage(), (String) v.poJSON.get("message"), "Warning", v.MODULE);
                        return;
                    }

                    txtField.setText(v.poClient.getModel().getCompanyName());
                    v.txtField02.setText(v.poClient.getModel().getCompanyName());
                    break;

                case 6: //tax id number
                    String lsTinPattern = "^\\d{3}-\\d{3}-\\d{3}-\\d{3}$";
                    if (!lsValue.matches(lsTinPattern)) {
                        ShowMessageFX.Warning(v.getStage(), "TIN Number is invalid", "Warning", v.MODULE);
                        return;
                    }
                    v.poJSON = v.poClient.getModel().setTaxIdNumber(lsValue);
                    if (!"success".equals((String) v.poJSON.get("result"))) {
                        ShowMessageFX.Error(v.getStage(), (String) v.poJSON.get("message"), "Warning", v.MODULE);
                        return;
                    }
                    txtField.setText(v.poClient.getModel().getTaxIdNumber());
                    break;
                case 1: //house no
                    v.poJSON = v.poClient.Address(v.pnCompany).setHouseNo(lsValue);
                    if (!"success".equals((String) v.poJSON.get("result"))) {
                        ShowMessageFX.Error(v.getStage(), (String) v.poJSON.get("message"), "Warning", v.MODULE);
                        return;
                    }

                    txtField.setText(v.poClient.Address(v.pnCompany).getHouseNo());
                    break;
                case 2: //address
                    v.poJSON = v.poClient.Address(v.pnCompany).setAddress(lsValue);
                    if (!"success".equals((String) v.poJSON.get("result"))) {
                        ShowMessageFX.Error(v.getStage(), (String) v.poJSON.get("message"), "Warning", v.MODULE);
                        return;
                    }

                    txtField.setText(v.poClient.Address(v.pnCompany).getAddress());
                    break;
                case 3: //province
                    if (lsValue.isEmpty() && v.poClient.Address(v.pnCompany).getEditMode() == EditMode.ADDNEW) {
                        try {
                            v.poClient.Address(v.pnCompany).setTownId("");
                            v.poClient.Address(v.pnCompany).setBarangayId("");
                            //Reset town model
                            v.poClient.Address(v.pnCompany).Town().initialize();
                        } catch (SQLException | GuanzonException ex) {
                            Logger.getLogger(getClass().getName()).log(Level.SEVERE, MiscUtil.getException(ex), ex);
                        }
                    }
                    break;
                case 4: //town
                    if (lsValue.isEmpty() && v.poClient.Address(v.pnCompany).getEditMode() == EditMode.ADDNEW) {
                        try {
                            v.poClient.Address(v.pnCompany).setBarangayId("");
                            v.poClient.Address(v.pnCompany).setTownId("");
                            v.poClient.Address(v.pnCompany).Town().setTownId("");
                            v.poClient.Address(v.pnCompany).Town().setDescription("");
                        } catch (SQLException | GuanzonException ex) {
                            Logger.getLogger(getClass().getName()).log(Level.SEVERE, MiscUtil.getException(ex), ex);
                        }
                    }
                    break;
                case 5: //brgy
                    if (lsValue.isEmpty() && v.poClient.Address(v.pnCompany).getEditMode() == EditMode.ADDNEW) {
                        v.poClient.Address(v.pnCompany).setBarangayId("");
                    }
                    break;
            }

            loadRecordAddress();
        } else {//got focus
            txtField.selectAll();
        }
    };

    public void initCompanyGrid() {
        v.company_data.clear();

        v.indexAddress01.setStyle("-fx-alignment: CENTER;");
        v.indexAddress02.setStyle("-fx-alignment: CENTER-LEFT;-fx-padding: 0 0 0 5;");
        v.indexAddress03.setStyle("-fx-alignment: CENTER-LEFT;-fx-padding: 0 0 0 5;");
        v.indexAddress04.setStyle("-fx-alignment: CENTER-LEFT;-fx-padding: 0 0 0 5;");
        v.indexAddress05.setStyle("-fx-alignment: CENTER-LEFT;-fx-padding: 0 0 0 5;");

        v.indexAddress01.setCellValueFactory(new PropertyValueFactory<>("index01"));
        v.indexAddress02.setCellValueFactory(new PropertyValueFactory<>("index02"));
        v.indexAddress03.setCellValueFactory(new PropertyValueFactory<>("index03"));
        v.indexAddress04.setCellValueFactory(new PropertyValueFactory<>("index04"));
        v.indexAddress05.setCellValueFactory(new PropertyValueFactory<>("index05"));

        JFXUtil.keepColumnOrder(v.tblAddress);

        v.tblAddress.setItems(v.company_data);
        v.tblAddress.getSelectionModel().select(v.pnCompany + 1);
        v.tblAddress.autosize();
    }

    void loadRecordAddress() {
        try {

            int lnCtr;
            v.company_data.clear();

            if (v.poClient.getAddressCount() >= 0) {

                for (lnCtr = 0; lnCtr < v.poClient.getAddressCount(); lnCtr++) {

                    v.company_data.add(new ModelAddress(String.valueOf(lnCtr + 1),
                            (String) v.poClient.Address(lnCtr).getHouseNo(),
                            (String) v.poClient.Address(lnCtr).getAddress(),
                            (String) v.poClient.Address(lnCtr).Town().getDescription(),
                            (String) v.poClient.Address(lnCtr).Barangay().getBarangayName()));
                    
                    //comment aldrich 5/27/2026 , conflicting to if 1 remaining item is inactive, then its primary must be false
                    //set primary address the first item, only if size is 1
//                    if (poClient.getAddressCount() == 1 && lnCtr == 0) {
//                        poClient.Address(0).isPrimaryAddress(true);
//                    }
                }
            }
            loadMasterAddress();

            if (v.pnCompany < 0 || v.pnCompany >= v.company_data.size()) {

                if (!v.company_data.isEmpty()) {

                    /* FOCUS ON FIRST ROW */
                    v.tblAddress.getSelectionModel().select(0);
                    v.tblAddress.getFocusModel().focus(0);
                    v.pnCompany = v.tblAddress.getSelectionModel().getSelectedIndex();

                    getSelectedAddress();
                }
            } else {

                /* FOCUS ON THE ROW THAT pnRowDetail POINTS TO */
                v.tblAddress.getSelectionModel().select(v.pnCompany);
                v.tblAddress.getFocusModel().focus(v.pnCompany);

                getSelectedAddress();
            }
        } catch (SQLException | GuanzonException e) {
            e.printStackTrace();
        }
    }

    public void loadMasterAddress() throws SQLException, GuanzonException {
        String address;
        boolean primaryAddressExists = false;

        for (int i = 0; i < v.poClient.getAddressCount(); i++) {

            if (v.poClient.Address(i).isPrimaryAddress()) {

//                address = poClient.Address(i).getHouseNo() == null || poClient.Address(i).getHouseNo().isEmpty() ? "" : poClient.Address(i).getHouseNo() + " "
//                        + poClient.Address(i).getAddress() == null || poClient.Address(i).getAddress().isEmpty() ? "" : poClient.Address(i).getAddress() + " "
//                        + poClient.Address(i).Barangay().getBarangayName() == null || poClient.Address(i).Barangay().getBarangayName().isEmpty() ? "" : poClient.Address(i).Barangay().getBarangayName() + " "
//                        + poClient.Address(i).Town().getDescription() == null || poClient.Address(i).Town().getDescription().isEmpty() ? "" : poClient.Address(i).Town().getDescription() + ", "
//                        + poClient.Address(i).Town().Province().getDescription() == null || poClient.Address(i).Town().Province().getDescription().isEmpty() ? "" : poClient.Address(i).Town().Province().getDescription();
//
//                txtField03.setText(address.trim());
                v.txtField03.setText(v.poClient.getFullAddress(i));

                primaryAddressExists = true; // Mark as found
                break; // Exit the loop since a primary address is found
            }
        }

        if (!primaryAddressExists) {
            v.txtField03.setText("");
        }
    }

    void getSelectedAddress() {
        v.pbLoadingData = true;
        try {
            if (v.poClient.getAddressCount() > 0) {
                v.txtAddress01.setText(v.poClient.Address(v.pnCompany).getHouseNo());
                v.txtAddress02.setText(v.poClient.Address(v.pnCompany).getAddress());
                v.txtAddress03.setText(v.poClient.Address(v.pnCompany).Town().Province().getDescription());
                v.txtAddress04.setText(v.poClient.Address(v.pnCompany).Town().getDescription());
                v.txtAddress05.setText(v.poClient.Address(v.pnCompany).Barangay().getBarangayName());

                v.cbAddress01.setSelected(("1".equals((String) v.poClient.Address(v.pnCompany).getRecordStatus())));
                v.cbAddress02.setSelected(v.poClient.Address(v.pnCompany).isPrimaryAddress());
                v.cbAddress08.setSelected(v.poClient.Address(v.pnCompany).isLTMSAddress());
            }
        } catch (SQLException | GuanzonException e) {
            e.printStackTrace();
        }
        v.pbLoadingData = false;
    }

    void initCompanyCheckbox() {
        CheckBox[] cbAddressCheckboxes = {v.cbAddress01, v.cbAddress02, v.cbAddress08};

        for (CheckBox checkbox : cbAddressCheckboxes) {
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
                            case 1: // Active
                                loJSON = v.poClient.Address(v.pnCompany).setRecordStatus(newValue ? "1" : "0");
                                if ("error".equals((String) loJSON.get("result"))) {
                                    ShowMessageFX.Warning(null, "Client", (String) loJSON.get("message"));
                                } else {
                                    if (!checkbox.isSelected()) {
                                        v.poClient.Address(v.pnCompany).isPrimaryAddress(false);
                                    }
                                }
                                getSelectedAddress();
                                break;
                            case 2: // Primary Address || Restricted to 1 Primary Address
                                loJSON = v.poClient.Address(v.pnCompany).isPrimaryAddress(newValue);
                                if ("error".equals((String) loJSON.get("result"))) {
                                    ShowMessageFX.Warning(null, "Client", (String) loJSON.get("message"));
                                } else {
                                    if (checkbox.isSelected()) {
                                        v.poClient.Address(v.pnCompany).setRecordStatus("1");
                                    }
                                }
                                //initialize full primary address to client master
                                String lshouseno = v.poClient.Address(v.pnCompany).getHouseNo() == null || v.poClient.Address(v.pnCompany).getHouseNo().isEmpty() ? "" : v.poClient.Address(v.pnCompany).getHouseNo() + " ";
                                String lsaddress = v.poClient.Address(v.pnCompany).getAddress() == null || v.poClient.Address(v.pnCompany).getAddress().isEmpty() ? "" : v.poClient.Address(v.pnCompany).getAddress();
                                String lsbrgy = v.poClient.Address(v.pnCompany).Barangay().getBarangayName() == null || v.poClient.Address(v.pnCompany).Barangay().getBarangayName().isEmpty() ? "" : ", " + v.poClient.Address(v.pnCompany).Barangay().getBarangayName();
                                String lscity = v.poClient.Address(v.pnCompany).Town().getDescription() == null || v.poClient.Address(v.pnCompany).Town().getDescription().isEmpty() ? " " : ", " + v.poClient.Address(v.pnCompany).Town().getDescription();
                                String lsprovince = v.poClient.Address(v.pnCompany).Town().Province().getDescription() == null || v.poClient.Address(v.pnCompany).Town().Province().getDescription().isEmpty() ? " " : " " + v.poClient.Address(v.pnCompany).Town().Province().getDescription();

                                v.poClient.getModel().setAdditionalInfo(lshouseno + lsaddress + lsbrgy + lscity + lsprovince);

                                if (!v.pbLoadingData) {
                                    for (int in = 0; in < v.poClient.getAddressCount(); in++) {
                                        if (in != v.pnCompany) {
                                            v.poClient.Address(in).isPrimaryAddress(false);
                                        }
                                    }
                                }
                                loadRecordAddress();
                                break;

                            case 8: // LTMS
                                loJSON = v.poClient.Address(v.pnCompany).isLTMSAddress(newValue);
                                if ("error".equals((String) loJSON.get("result"))) {
                                    ShowMessageFX.Warning(null, "Client", (String) loJSON.get("message"));
                                }
                                break;
                            default:
                                break;
                        }
                    } catch (SQLException ex) {
                        Logger.getLogger(InstitutionNewController.class.getName()).log(Level.SEVERE, null, ex);
                    } catch (GuanzonException ex) {
                        Logger.getLogger(InstitutionNewController.class.getName()).log(Level.SEVERE, null, ex);
                    }
                }
            });
        }
    }
}
