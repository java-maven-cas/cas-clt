package ph.com.guanzongroup.cas.clt.ui;

import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import java.net.URL;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.UnaryOperator;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyBooleanPropertyBase;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import ph.com.guanzongroup.cas.clt.ui.utility.JFXUtil;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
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
import javafx.stage.Stage;
import ph.com.guanzongroup.appdriver.agent.ShowMessageFX;
import ph.com.guanzongroup.appdriver.base.CommonUtils;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.appdriver.base.GuanzonException;
import ph.com.guanzongroup.appdriver.base.LogWrapper;
import ph.com.guanzongroup.appdriver.base.StringHelper;
import ph.com.guanzongroup.appdriver.constant.ClientType;
import ph.com.guanzongroup.appdriver.constant.EditMode;
import ph.com.guanzongroup.cas.clt.controller.ClientInfo;
import ph.com.guanzongroup.cas.clt.services.ClientControllers;
import ph.com.guanzongroup.cas.clt.ui.model.ModelAddress;
import ph.com.guanzongroup.cas.clt.ui.model.ModelEmail;
import ph.com.guanzongroup.cas.clt.ui.model.ModelMobile;
import ph.com.guanzongroup.cas.clt.ui.model.ModelSocialMedia;
import ph.com.guanzongroup.cas.param.controller.Country;
import ph.com.guanzongroup.cas.param.controller.Province;
import ph.com.guanzongroup.cas.param.controller.TownCity;
import org.json.simple.JSONObject;
import javafx.util.StringConverter;
import ph.com.guanzongroup.appdriver.base.MiscUtil;
import ph.com.guanzongroup.appdriver.base.SQLUtil;

/**
 * The Address tab of the individual client window (split out of
 * IndividualNewController; same code): the address fields' keys and focus, the
 * address table, the row checkboxes and loading the selected row.
 */
final class IndividualAddressTab {

    private IndividualNewController v; //set first in the constructor; read only when an event fires

    IndividualAddressTab(IndividualNewController foScreen) {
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
                        v.poJSON = v.poClient.searchProvince(v.pnAddress, lsValue, false);

                        if ("success".equals((String) v.poJSON.get("result"))) {
                            txtField.setText(v.poClient.Address(v.pnAddress).Town().Province().getDescription());
                            loadRecordAddress();
                            CommonUtils.SetNextFocus(txtField);
                            event.consume();
                        }
                        break;
                    case 4: //town
                        v.poJSON = v.poClient.searchTown(v.pnAddress, lsValue, false);

                        if ("success".equals((String) v.poJSON.get("result"))) {
                            txtField.setText(v.poClient.Address(v.pnAddress).Town().getDescription());
                            v.txtAddress03.setText(v.poClient.Address(v.pnAddress).Town().Province().getDescription());
                            loadRecordAddress();
                            CommonUtils.SetNextFocus(txtField);
                            event.consume();
                        }
                        break;
                    case 5: //barangay
                        v.poJSON = v.poClient.searchBarangay(v.pnAddress, lsValue, false);

                        if ("success".equals((String) v.poJSON.get("result"))) {
                            txtField.setText(v.poClient.Address(v.pnAddress).Barangay().getBarangayName());
                            v.txtAddress04.setText(v.poClient.Address(v.pnAddress).Town().getDescription());
                            v.txtAddress03.setText(v.poClient.Address(v.pnAddress).Town().Province().getDescription());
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
            return;
        }

        if (!nv) {//lost focus
            switch (lnIndex) {
                case 1: //house no
                    v.poJSON = v.poClient.Address(v.pnAddress).setHouseNo(lsValue);

                    if (!"success".equals((String) v.poJSON.get("result"))) {
                        ShowMessageFX.Error(v.getStage(), (String) v.poJSON.get("message"), "Warning", v.MODULE);
                    }

                    txtField.setText(v.poClient.Address(v.pnAddress).getHouseNo());
                    break;
                case 2: //address
                    v.poJSON = v.poClient.Address(v.pnAddress).setAddress(lsValue);

                    if (!"success".equals((String) v.poJSON.get("result"))) {
                        ShowMessageFX.Error(v.getStage(), (String) v.poJSON.get("message"), "Warning", v.MODULE);
                    }

                    txtField.setText(v.poClient.Address(v.pnAddress).getAddress());
                    break;
                case 6: //latitude
                    if (!StringHelper.isNumeric(lsValue)) {
                        lsValue = "0.00";
                    }

                    v.poJSON = v.poClient.Address(v.pnAddress).setLatitude(lsValue);

                    if (!"success".equals((String) v.poJSON.get("result"))) {
                        ShowMessageFX.Error(v.getStage(), (String) v.poJSON.get("message"), "Warning", v.MODULE);
                    }

                    txtField.setText(String.valueOf(v.poClient.Address(v.pnAddress).getLatitude()));
                    break;
                case 7: //longitude
                    if (!StringHelper.isNumeric(lsValue)) {
                        lsValue = "0.00";
                    }

                    v.poJSON = v.poClient.Address(v.pnAddress).setLongitude(lsValue);

                    if (!"success".equals((String) v.poJSON.get("result"))) {
                        ShowMessageFX.Error(v.getStage(), (String) v.poJSON.get("message"), "Warning", v.MODULE);
                    }

                    txtField.setText(String.valueOf(v.poClient.Address(v.pnAddress).getLongitude()));
                    break;
                case 3: //province
                    if (lsValue.isEmpty() && v.poClient.Address(v.pnAddress).getEditMode() == EditMode.ADDNEW) {
                        try {
                            v.poClient.Address(v.pnAddress).setTownId("");
                            v.poClient.Address(v.pnAddress).setBarangayId("");
                            //Reset town model
                            v.poClient.Address(v.pnAddress).Town().initialize();
                        } catch (SQLException | GuanzonException ex) {
                            Logger.getLogger(getClass().getName()).log(Level.SEVERE, MiscUtil.getException(ex), ex);
                        }
                    }
                    break;
                case 4: //town
                    if (lsValue.isEmpty() && v.poClient.Address(v.pnAddress).getEditMode() == EditMode.ADDNEW) {
                        try {
                            v.poClient.Address(v.pnAddress).setBarangayId("");
                            v.poClient.Address(v.pnAddress).setTownId("");
                            v.poClient.Address(v.pnAddress).Town().setTownId("");
                            v.poClient.Address(v.pnAddress).Town().setDescription("");
                        } catch (SQLException | GuanzonException ex) {
                            Logger.getLogger(getClass().getName()).log(Level.SEVERE, MiscUtil.getException(ex), ex);
                        }
                    }
                    break;
                case 5: //brgy
                    if (lsValue.isEmpty() && v.poClient.Address(v.pnAddress).getEditMode() == EditMode.ADDNEW) {
                        v.poClient.Address(v.pnAddress).setBarangayId("");
                    }
                    break;
            }

            loadRecordAddress();
        } else {//got focus
            txtField.selectAll();
        }
    };

    public void initAddressGrid() {
        v.address_data.clear();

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

        v.tblAddress.setItems(v.address_data);
        v.tblAddress.getSelectionModel().select(v.pnAddress + 1);
        v.tblAddress.autosize();
    }

    void loadRecordAddress() {
        try {
            loadMasterAddress();

            int lnCtr;
            v.address_data.clear();

            if (v.poClient.getAddressCount() >= 0) {
                for (lnCtr = 0; lnCtr < v.poClient.getAddressCount(); lnCtr++) {
                    v.address_data.add(new ModelAddress(String.valueOf(lnCtr + 1),
                            (String) v.poClient.Address(lnCtr).getValue("sHouseNox"),
                            (String) v.poClient.Address(lnCtr).getValue("sAddressx"),
                            (String) v.poClient.Address(lnCtr).Town().getDescription(),
                            (String) v.poClient.Address(lnCtr).Barangay().getBarangayName()));
                }
            }

            loadMasterAddress();

            if (v.pnAddress < 0 || v.pnAddress >= v.address_data.size()) {
                if (!v.address_data.isEmpty()) {
                    /* FOCUS ON FIRST ROW */
                    v.tblAddress.getSelectionModel().select(0);
                    v.tblAddress.getFocusModel().focus(0);
                    v.pnAddress = v.tblAddress.getSelectionModel().getSelectedIndex();
                    getSelectedAddress();
                }
            } else {
                /* FOCUS ON THE ROW THAT pnRowDetail POINTS TO */
                v.tblAddress.getSelectionModel().select(v.pnAddress);
                v.tblAddress.getFocusModel().focus(v.pnAddress);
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
//                address = poClient.Address(i).getHouseNo() + " "
//                        + poClient.Address(i).getAddress() + " "
//                        + poClient.Address(i).Barangay().getBarangayName() + " "
//                        + poClient.Address(i).Town().getDescription() + ", "
//                        + poClient.Address(i).Town().Province().getDescription();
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
                v.txtAddress01.setText(v.poClient.Address(v.pnAddress).getHouseNo());
                v.txtAddress02.setText(v.poClient.Address(v.pnAddress).getAddress());
                v.txtAddress03.setText(v.poClient.Address(v.pnAddress).Town().Province().getDescription());
                v.txtAddress04.setText(v.poClient.Address(v.pnAddress).Town().getDescription());
                v.txtAddress05.setText(v.poClient.Address(v.pnAddress).Barangay().getBarangayName());
                v.txtAddress06.setText(String.valueOf(v.poClient.Address(v.pnAddress).getLatitude()));
                v.txtAddress07.setText(String.valueOf(v.poClient.Address(v.pnAddress).getLongitude()));

                v.cbAddress01.setSelected(("1".equals((String) v.poClient.Address(v.pnAddress).getRecordStatus())));
                v.cbAddress02.setSelected(v.poClient.Address(v.pnAddress).isPrimaryAddress());
                v.cbAddress03.setSelected(v.poClient.Address(v.pnAddress).isOfficeAddress());
                v.cbAddress04.setSelected(v.poClient.Address(v.pnAddress).isProvinceAddress());
                v.cbAddress05.setSelected(v.poClient.Address(v.pnAddress).isBillingAddress());
                v.cbAddress06.setSelected(v.poClient.Address(v.pnAddress).isShippingAddress());
                v.cbAddress07.setSelected(v.poClient.Address(v.pnAddress).isCurrentAddress());
                v.cbAddress08.setSelected(v.poClient.Address(v.pnAddress).isLTMSAddress());
            }
        } catch (SQLException | GuanzonException e) {
            e.printStackTrace();
        }
        v.pbLoadingData = false;
    }

    void initAddressCheckbox() {
        CheckBox[] cbAddressCheckboxes = {v.cbAddress01, v.cbAddress02, v.cbAddress03, v.cbAddress04, v.cbAddress05, v.cbAddress06, v.cbAddress07, v.cbAddress08};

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
                                loJSON = v.poClient.Address(v.pnAddress).setRecordStatus(newValue ? "1" : "0");
                                if ("error".equals((String) loJSON.get("result"))) {
                                    ShowMessageFX.Warning(null, "Client", (String) loJSON.get("message"));
                                } else {
                                    if (!checkbox.isSelected()) {
                                        v.poClient.Address(v.pnAddress).isPrimaryAddress(false);
                                    }
                                }
                                getSelectedAddress();
                                break;
                            case 2: // Primary Address || Restricted to 1 Primary Address
                                loJSON = v.poClient.Address(v.pnAddress).isPrimaryAddress(newValue);
                                if ("error".equals((String) loJSON.get("result"))) {
                                    ShowMessageFX.Warning(null, "Client", (String) loJSON.get("message"));
                                } else {
                                    if (checkbox.isSelected()) {
                                        v.poClient.Address(v.pnAddress).setRecordStatus("1");
                                    }
                                }
                                if (!v.pbLoadingData) {
                                    for (int in = 0; in < v.poClient.getAddressCount(); in++) {
                                        if (in != v.pnAddress) {
                                            v.poClient.Address(in).isPrimaryAddress(false);
                                        }
                                    }
                                }

                                loadRecordAddress();
                                break;
                            case 3: //Office
                                loJSON = v.poClient.Address(v.pnAddress).isOfficeAddress(newValue);
                                if ("error".equals((String) loJSON.get("result"))) {
                                    ShowMessageFX.Warning(null, "Client", (String) loJSON.get("message"));
                                }
                                break;
                            case 4: // Province
                                loJSON = v.poClient.Address(v.pnAddress).isProvinceAddress(newValue);
                                if ("error".equals((String) loJSON.get("result"))) {
                                    ShowMessageFX.Warning(null, "Client", (String) loJSON.get("message"));
                                }
                                break;
                            case 5: // Billing
                                loJSON = v.poClient.Address(v.pnAddress).isBillingAddress(newValue);
                                if ("error".equals((String) loJSON.get("result"))) {
                                    ShowMessageFX.Warning(null, "Client", (String) loJSON.get("message"));
                                }
                                break;
                            case 6: // Shipping
                                loJSON = v.poClient.Address(v.pnAddress).isShippingAddress(newValue);
                                if ("error".equals((String) loJSON.get("result"))) {
                                    ShowMessageFX.Warning(null, "Client", (String) loJSON.get("message"));
                                }
                                break;
                            case 7: // Current
                                loJSON = v.poClient.Address(v.pnAddress).isCurrentAddress(newValue);
                                if ("error".equals((String) loJSON.get("result"))) {
                                    ShowMessageFX.Warning(null, "Client", (String) loJSON.get("message"));
                                }
                                break;
                            case 8: // LTMS
                                loJSON = v.poClient.Address(v.pnAddress).isLTMSAddress(newValue);
                                if ("error".equals((String) loJSON.get("result"))) {
                                    ShowMessageFX.Warning(null, "Client", (String) loJSON.get("message"));
                                }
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
}
