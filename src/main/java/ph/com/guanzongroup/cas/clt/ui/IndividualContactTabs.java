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
 * The Mobile, Email and Social Media tabs of the individual client window
 * (split out of IndividualNewController; same code): their fields' keys and
 * focus, tables, row checkboxes and loading the selected row.
 */
final class IndividualContactTabs {

    private IndividualNewController v; //set first in the constructor; read only when an event fires

    IndividualContactTabs(IndividualNewController foScreen) {
        v = foScreen;
    }

    void txtMobile_KeyPressed(KeyEvent event) {
        TextField txtField = (TextField) event.getSource();

        switch (event.getCode()) {
            case ENTER:
            case DOWN:
                CommonUtils.SetNextFocus(txtField);
                break;
            case UP:
                CommonUtils.SetPreviousFocus(txtField);
        }
    }

    void txtEmail_KeyPressed(KeyEvent event) {
        TextField txtField = (TextField) event.getSource();

        switch (event.getCode()) {
            case ENTER:
            case DOWN:
                CommonUtils.SetNextFocus(txtField);
                break;
            case UP:
                CommonUtils.SetPreviousFocus(txtField);
        }
    }

    void txtSocMed_KeyPressed(KeyEvent event) {
        TextField txtField = (TextField) event.getSource();

        switch (event.getCode()) {
            case ENTER:
            case DOWN:
                CommonUtils.SetNextFocus(txtField);
                break;
            case UP:
                CommonUtils.SetPreviousFocus(txtField);
        }
    }

    void txtAreaSocMed_KeyPressed(KeyEvent event) {
        TextArea txtField = (TextArea) event.getSource();

        switch (event.getCode()) {
            case ENTER:
            case DOWN:
                CommonUtils.SetNextFocus(txtField);
                break;
            case UP:
                CommonUtils.SetPreviousFocus(txtField);
        }
    }

    final ChangeListener<? super Boolean> txtMobile_Focus = (o, ov, nv) -> {
        if (!v.pbLoaded) {
            return;
        }

        TextField txtField = (TextField) ((ReadOnlyBooleanPropertyBase) o).getBean();
        int lnIndex = Integer.parseInt(txtField.getId().substring(9, 11));

        String lsValue = txtField.getText();

        if (lsValue == null) {
            return;
        }
        if (!nv) { //lost focus
            switch (lnIndex) {
                case 1: //mobile

                    String lsContactNo = lsValue == null
                            ? ""
                            : lsValue.replaceAll("[\\s()-]", "").trim();
                    if (!StringHelper.isNumeric(lsContactNo) && !lsValue.isEmpty()) {
                        ShowMessageFX.Warning(v.getStage(), "Mobile must be numeric.", "Warning", v.MODULE);
                        return;
//                    } else if (!lsValue.trim().matches("^(09\\d{9}|\\+639\\d{9})$") && !lsValue.isEmpty()) {
//                        ShowMessageFX.Warning(getStage(), "Mobile number is invalid", "Warning", MODULE);
//                        return; //Replace by script below to accept contact number for telephone or fax
                    } else {
                        if (!lsContactNo.isEmpty()) {
                            boolean isValid = false;
                            String lsMessage = "";
                            switch (v.poClient.Mobile(v.pnMobile).getMobileType()) {
                                // Mobile Number
                                case "0":
                                    isValid = lsContactNo.matches("^(09\\d{9}|\\+639\\d{9})$");
                                    lsMessage = "Please enter a valid mobile number.";
                                    break;
                                // Telephone
                                case "1":
                                    isValid = lsContactNo.matches("^(\\+63|0)?\\d{1,3}\\d{6,8}$");
                                    lsMessage = "Please enter a valid telephone number.";
                                    break;
                                // Fax
                                case "2":
                                    isValid = lsContactNo.matches("^(\\+63|0)?\\d{1,3}\\d{6,8}$");
                                    lsMessage = "Please enter a valid fax number.";
                                    break;
                                default:
                                    lsMessage = "Invalid contact number.";
                                    ShowMessageFX.Warning(
                                            v.getStage(),
                                            "Unknown contact type.",
                                            "Warning",
                                            v.MODULE
                                    );
                                    return;
                            }

                            if (!isValid) {
                                ShowMessageFX.Warning(
                                        v.getStage(),
                                        lsMessage,
                                        "Warning",
                                        v.MODULE
                                );
                                return;
                            }
                        }

                        v.poJSON = v.poClient.Mobile(v.pnMobile).setMobileNo(lsValue);

                        if (!"success".equals((String) v.poJSON.get("result"))) {
                            ShowMessageFX.Error(v.getStage(), (String) v.poJSON.get("message"), "Warning", v.MODULE);
                            return;
                        }
                    }
                    txtField.setText(String.valueOf(v.poClient.Mobile(v.pnMobile).getMobileNo()));
            }

            loadRecordMobile();
        } else { //got focus
            txtField.selectAll();
        }
    };

    final ChangeListener<? super Boolean> txtEmail_Focus = (o, ov, nv) -> {
        if (!v.pbLoaded) {
            return;
        }

        TextField txtField = (TextField) ((ReadOnlyBooleanPropertyBase) o).getBean();
        int lnIndex = Integer.parseInt(txtField.getId().substring(8, 10));

        String lsValue = txtField.getText();

        if (lsValue == null) {
            return;
        }

        if (!nv) {//lost focus
            switch (lnIndex) {
                case 1: //email address
                    if (!CommonUtils.isValidEmail(lsValue)) {
                        ShowMessageFX.Warning(v.getStage(), "Invalid E-mail", "Computerized Acounting System", v.MODULE);
                        break;
                    }

                    v.poJSON = v.poClient.Mail(v.pnEmail).setMailAddress(lsValue);
                    if ("error".equalsIgnoreCase(v.poJSON.get("result").toString())) {
                        ShowMessageFX.Information(v.getStage(), (String) v.poJSON.get("message"), "Computerized Acounting System", v.MODULE);
                        return;
                    }
                    txtField.setText(String.valueOf(v.poClient.Mail(v.pnEmail).getMailAddress()));
                    break;
            }

            loadRecordEmail();
        } else {//got focus
            txtField.selectAll();
        }
    };

    final ChangeListener<? super Boolean> txtSocmed_Focus = (o, ov, nv) -> {
        if (!v.pbLoaded) {
            return;
        }

        TextField txtField = (TextField) ((ReadOnlyBooleanPropertyBase) o).getBean();
        int lnIndex = Integer.parseInt(txtField.getId().substring(9, 11));

        String lsValue = txtField.getText();

        if (lsValue == null) {
            return;
        }

        if (!nv) {//lost focus
            switch (lnIndex) {
                case 1:
                    if (lsValue.trim().isEmpty()) {
                        return;
                    }

                    v.poJSON = v.poClient.SocMed(v.pnSocmed).setAccount(lsValue);
                    if ("error".equals((String) v.poJSON.get("result"))) {
                        ShowMessageFX.Information(v.getStage(), (String) v.poJSON.get("message"), "Computerized Acounting System", v.MODULE);
                        return;
                    }
                    txtField.setText(String.valueOf(v.poClient.SocMed(v.pnSocmed).getAccount()));
                    break;
            }

            loadRecordSocialMedia();
        } else {//got focus
            txtField.selectAll();
        }
    };

    final ChangeListener<? super Boolean> txtAreaSocmed_Focus = (o, ov, nv) -> {
        if (!v.pbLoaded) {
            return;
        }

        TextArea txtField = (TextArea) ((ReadOnlyBooleanPropertyBase) o).getBean();
        int lnIndex = Integer.parseInt(txtField.getId().substring(9, 11));

        String lsValue = txtField.getText();

        if (lsValue == null) {
            return;
        }

        if (!nv) {//lost focus
            switch (lnIndex) {
                case 2:
                    if (lsValue.trim().isEmpty()) {
                        return;
                    }

                    v.poJSON = v.poClient.SocMed(v.pnSocmed).setRemarks(lsValue.trim());
                    if ("error".equals((String) v.poJSON.get("result"))) {
                        ShowMessageFX.Information(v.getStage(), (String) v.poJSON.get("message"), "Computerized Acounting System", v.MODULE);
                        return;
                    }
                    txtField.setText(String.valueOf(v.poClient.SocMed(v.pnSocmed).getRemarks()));
                    break;
            }

            loadRecordSocialMedia();
        } else {//got focus
            txtField.selectAll();
        }
    };

    void initMobileGrid() {
        v.mobile_data.clear();

        v.indexMobileNo01.setStyle("-fx-alignment: CENTER;");
        v.indexMobileNo02.setStyle("-fx-alignment: CENTER-LEFT;-fx-padding: 0 0 0 5;");
        v.indexMobileNo03.setStyle("-fx-alignment: CENTER-LEFT;-fx-padding: 0 0 0 5;");
        v.indexMobileNo04.setStyle("-fx-alignment: CENTER-LEFT;-fx-padding: 0 0 0 5;");

        v.indexMobileNo01.setCellValueFactory(new PropertyValueFactory<>("index01"));
        v.indexMobileNo02.setCellValueFactory(new PropertyValueFactory<>("index02"));
        v.indexMobileNo03.setCellValueFactory(new PropertyValueFactory<>("index03"));
        v.indexMobileNo04.setCellValueFactory(new PropertyValueFactory<>("index04"));

        JFXUtil.keepColumnOrder(v.tblMobile);
        v.tblMobile.setItems(v.mobile_data);
        v.tblMobile.autosize();
    }

    void initEmailGrid() {
        v.email_data.clear();

        v.indexEmail01.setStyle("-fx-alignment: CENTER;");
        v.indexEmail02.setStyle("-fx-alignment: CENTER-LEFT;-fx-padding: 0 0 0 5;");
        v.indexEmail03.setStyle("-fx-alignment: CENTER-LEFT;-fx-padding: 0 0 0 5;");

        v.indexEmail01.setCellValueFactory(new PropertyValueFactory<>("index01"));
        v.indexEmail02.setCellValueFactory(new PropertyValueFactory<>("index02"));
        v.indexEmail03.setCellValueFactory(new PropertyValueFactory<>("index03"));

        JFXUtil.keepColumnOrder(v.tblEmail);
        v.tblEmail.setItems(v.email_data);
        v.tblEmail.autosize();
    }

    void initSocialMediaGrid() {
        v.socialmedia_data.clear();

        v.indexSocMed01.setStyle("-fx-alignment: CENTER;");
        v.indexSocMed02.setStyle("-fx-alignment: CENTER-LEFT;-fx-padding: 0 0 0 5;");
        v.indexSocMed03.setStyle("-fx-alignment: CENTER-LEFT;-fx-padding: 0 0 0 5;");
        v.indexSocMed04.setStyle("-fx-alignment: CENTER-LEFT;-fx-padding: 0 0 0 5;");

        v.indexSocMed01.setCellValueFactory(new PropertyValueFactory<>("index01"));
        v.indexSocMed02.setCellValueFactory(new PropertyValueFactory<>("index02"));
        v.indexSocMed03.setCellValueFactory(new PropertyValueFactory<>("index03"));
        v.indexSocMed04.setCellValueFactory(new PropertyValueFactory<>("index04"));
        JFXUtil.keepColumnOrder(v.tblSocMed);
        v.tblSocMed.setItems(v.socialmedia_data);
        v.tblMobile.getSelectionModel().select(v.pnSocmed + 1);
        v.tblSocMed.autosize();
    }

    void loadRecordEmail() {
        int lnCtr2 = 0;
        v.email_data.clear();
        if (v.poClient.getMailCount() >= 0) {
            for (int lnCtr = 0; lnCtr < v.poClient.getMailCount(); lnCtr++) {
                v.email_data.add(new ModelEmail(String.valueOf(lnCtr + 1),
                        v.poClient.Mail(lnCtr2).getValue("cOwnerxxx").toString(),
                        v.poClient.Mail(lnCtr2).getValue("sEMailAdd").toString()
                ));
                lnCtr2 += 1;
            }
        }
        if (v.pnEmail < 0 || v.pnEmail
                >= v.email_data.size()) {
            if (!v.email_data.isEmpty()) {
                /* FOCUS ON FIRST ROW */
                v.tblEmail.getSelectionModel().select(0);
                v.tblEmail.getFocusModel().focus(0);
                v.pnEmail = 0;//tblEmail.getSelectionModel().getSelectedIndex();
            }
            getSelectedEmail();
        } else {
            /* FOCUS ON THE ROW THAT pnRowDetail POINTS TO */
            v.tblEmail.getSelectionModel().select(v.pnEmail);
            v.tblEmail.getFocusModel().focus(v.pnEmail);
            getSelectedEmail();
        }
    }

    void getSelectedEmail() {
        v.pbLoadingData = true;
        if (v.poClient.getMailCount() > 0) {
            v.txtEmail01.setText(v.poClient.Mail(v.pnEmail).getMailAddress());

            int lsOwnerType = 0;
            lsOwnerType = Integer.parseInt(v.poClient.Mail(v.pnEmail).getOwnershipType());
            v.cbEmail01.setSelected(("1".equals(v.poClient.Mail(v.pnEmail).getRecordStatus())));
            v.cbEmail02.setSelected(v.poClient.Mail(v.pnEmail).isPrimaryEmail());
            v.cmbEmail01.getSelectionModel().select(lsOwnerType);

        }
        v.pbLoadingData = false;
    }

    void loadRecordMobile() {
        int lnCtr2 = 0;
        v.mobile_data.clear();

        if (v.poClient.getMobileCount() >= 0) {
            for (int lnCtr = 0; lnCtr < v.poClient.getMobileCount(); lnCtr++) {
                v.mobile_data.add(new ModelMobile(String.valueOf(lnCtr + 1),
                        v.poClient.Mobile(lnCtr2).getValue("sMobileNo").toString(),
                        v.poClient.Mobile(lnCtr2).getValue("cOwnerxxx").toString(),
                        v.poClient.Mobile(lnCtr2).getValue("cMobileTp").toString()
                ));
                lnCtr2 += 1;
            }

        }

        if (v.pnMobile < 0 || v.pnMobile
                >= v.mobile_data.size()) {
            if (!v.mobile_data.isEmpty()) {
                /* FOCUS ON FIRST ROW */
                v.tblMobile.getSelectionModel().select(0);
                v.tblMobile.getFocusModel().focus(0);
                v.pnMobile = 0;
            }
            getSelectedMobile();
        } else {
            /* FOCUS ON THE ROW THAT pnRowDetail POINTS TO */
            v.tblMobile.getSelectionModel().select(v.pnMobile);
            v.tblMobile.getFocusModel().focus(v.pnMobile);
            getSelectedMobile();
        }
    }

    void getSelectedMobile() {
        v.pbLoadingData = true;
        if (v.poClient.getMobileCount() > 0) {
            try {
                v.txtMobile01.setText(v.poClient.Mobile(v.pnMobile).getMobileNo());

                int lsOwnerType = 0;
                int lsMobileType = 0;

                lsOwnerType = Integer.parseInt(v.poClient.Mobile(v.pnMobile).getOwnershipType());
                lsMobileType = Integer.parseInt(v.poClient.Mobile(v.pnMobile).getMobileType());

                v.cmbMobile01.getSelectionModel().select(lsOwnerType);
                v.cmbMobile02.getSelectionModel().select(lsMobileType);

                v.cbMobileNo01.setSelected(("1".equals((String) v.poClient.Mobile(v.pnMobile).getRecordStatus())));
                v.cbMobileNo02.setSelected(v.poClient.Mobile(v.pnMobile).isPrimaryMobile());
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
        }
        v.pbLoadingData = false;

    }

    void loadRecordSocialMedia() {
        int lnCtr2 = 0;
        v.socialmedia_data.clear();
        if (v.poClient.getSocMedCount() >= 0) {
            for (int lnCtr = 0; lnCtr < v.poClient.getSocMedCount(); lnCtr++) {
                v.socialmedia_data.add(new ModelSocialMedia(String.valueOf(lnCtr + 1),
                        v.poClient.SocMed(lnCtr2).getAccount(),
                        v.poClient.SocMed(lnCtr2).getSocMedType(),
                        v.poClient.SocMed(lnCtr2).getRemarks()
                ));
                lnCtr2 += 1;
            }
        }

        if (v.pnSocmed < 0 || v.pnSocmed
                >= v.socialmedia_data.size()) {
            if (!v.socialmedia_data.isEmpty()) {
                /* FOCUS ON FIRST ROW */
                v.tblSocMed.getSelectionModel().select(0);
                v.tblSocMed.getFocusModel().focus(0);
                v.pnSocmed = 0;//tblSocMed.getSelectionModel().getSelectedIndex();
            }
            getSelectedSocialMedia();
        } else {
            /* FOCUS ON THE ROW THAT pnRowDetail POINTS TO */
            v.tblSocMed.getSelectionModel().select(v.pnSocmed);
            v.tblSocMed.getFocusModel().focus(v.pnSocmed);
            getSelectedSocialMedia();
        }
    }

    void getSelectedSocialMedia() {
        v.pbLoadingData = true;

        if (v.poClient.getSocMedCount() > 0) {
            int lsSocMedType = Integer.parseInt(v.poClient.SocMed(v.pnSocmed).getSocMedType());
            v.cmbSocMed01.getSelectionModel().select(lsSocMedType);

            v.txtSocial01.setText(v.poClient.SocMed(v.pnSocmed).getAccount());
            v.txtSocial02.setText(v.poClient.SocMed(v.pnSocmed).getRemarks());
            v.cbSocMed01.setSelected("1".equals((String) v.poClient.SocMed(v.pnSocmed).getRecordStatus()));
        }

        v.pbLoadingData = false;
    }

    void initMobileCheckbox() {
        CheckBox[] cbMobileCheckboxes = {v.cbMobileNo01, v.cbMobileNo02};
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
                            case 1: // Active
                                loJSON = v.poClient.Mobile(v.pnMobile).setRecordStatus(checkbox.isSelected() ? "1" : "0");
                                if ("error".equals((String) loJSON.get("result"))) {
                                    ShowMessageFX.Warning(null, "Client", (String) loJSON.get("message"));
                                } else {
                                    if (!checkbox.isSelected()) {
                                        v.poClient.Mobile(v.pnMobile).isPrimaryMobile(false);
                                    }
                                }
                                loadRecordMobile();
                                break;
                            case 2: // Primary Address || Restricted to 1 Primary Address
                                loJSON = v.poClient.Mobile(v.pnMobile).isPrimaryMobile(newValue);
                                if ("error".equals((String) loJSON.get("result"))) {
                                    ShowMessageFX.Warning(null, "Client", (String) loJSON.get("message"));
                                } else {
                                    if (checkbox.isSelected()) {
                                        v.poClient.Mobile(v.pnMobile).setRecordStatus("1");
                                    }
                                }
                                if (!v.pbLoadingData) {
                                    for (int in = 0; in < v.poClient.getMobileCount(); in++) {
                                        if (in != v.pnMobile) {
                                            v.poClient.Mobile(in).isPrimaryMobile(false);
                                        }
                                    }
                                }
                                loadRecordMobile();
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

    void initEmailCheckbox() {
        CheckBox[] cbEmailCheckboxes = {v.cbEmail01, v.cbEmail02};

        for (CheckBox checkbox : cbEmailCheckboxes) {
            // Capture the current checkbox
            checkbox.selectedProperty().addListener(new ChangeListener<Boolean>() {
                @Override
                public void changed(ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) {
                    if (!v.pbLoaded) {
                        return;
                    }

                    String id = checkbox.getId();
                    String numberPart = id.substring(id.length() - 2);

                    try {
                        int number = Integer.parseInt(numberPart);

                        switch (number) {
                            case 1: //Active
                                v.poJSON = v.poClient.Mail(v.pnEmail).setRecordStatus(checkbox.isSelected() ? "1" : "0");
                                if ("error".equals((String) v.poJSON.get("result"))) {
                                    ShowMessageFX.Warning(null, "Client", (String) v.poJSON.get("message"));
                                } else {
                                    if (!checkbox.isSelected()) {
                                        v.poClient.Mail(v.pnEmail).isPrimaryEmail(false);
                                    }
                                }
                                loadRecordMobile();
                                break;
                            case 2: // Primary Email
                                v.poJSON = v.poClient.Mail(v.pnEmail).isPrimaryEmail(newValue);
                                if ("error".equals((String) v.poJSON.get("result"))) {
                                    ShowMessageFX.Warning(null, "Client", (String) v.poJSON.get("message"));
                                } else {
                                    if (checkbox.isSelected()) {
                                        v.poClient.Mail(v.pnEmail).setRecordStatus("1");
                                    }
                                }
                                if (!v.pbLoadingData) {
                                    for (int in = 0; in < v.poClient.getMailCount(); in++) {
                                        if (in != v.pnEmail) {
                                            v.poClient.Mail(in).isPrimaryEmail(false);
                                        }
                                    }
                                }
                                loadRecordMobile();
                                break;
                            default:
                                break;
                        }

                        getSelectedEmail();
                    } catch (NumberFormatException e) {
                    }
                }
            });
        }
    }

    void initSocialMediaCheckbox() {
        CheckBox[] cbSocMedCheckboxes = {v.cbSocMed01};
        for (CheckBox checkbox : cbSocMedCheckboxes) {
            checkbox.selectedProperty().addListener(new ChangeListener<Boolean>() {
                @Override
                public void changed(ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) {
                    if (!v.pbLoaded) {
                        return;
                    }

                    String id = checkbox.getId();

                    String numberPart = id.substring(id.length() - 2);
                    try {
                        int number = Integer.parseInt(numberPart);
                        switch (number) {
                            case 1:
                                v.poClient.SocMed(v.pnSocmed).setRecordStatus(checkbox.isSelected() ? "1" : "0");
                                break;
                            default:
                                break;
                        }
                        getSelectedSocialMedia();
                    } catch (NumberFormatException e) {
                    }
                }
            });
        }
    }
}
