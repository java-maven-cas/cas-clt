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

public class IndividualNewController implements Initializable {
    //the parts split out of this screen (same package)
    private IndividualAddressTab poIndividualAddressTab;

    IndividualAddressTab addressTab() {
        if (poIndividualAddressTab == null) {
            poIndividualAddressTab = new IndividualAddressTab(this);
        }
        return poIndividualAddressTab;
    }

    private IndividualContactTabs poIndividualContactTabs;

    IndividualContactTabs contactTabs() {
        if (poIndividualContactTabs == null) {
            poIndividualContactTabs = new IndividualContactTabs(this);
        }
        return poIndividualContactTabs;
    }



    @FXML
    AnchorPane AnchorMain, anchorPersonal, anchorAddress, anchorMobile, anchorEmail, anchorSocMed, draggablePane;
    @FXML
    TextField txtField01, txtField02, txtPersonal02, txtPersonal03, txtPersonal04, txtPersonal05, txtPersonal06, txtPersonal08, txtPersonal11, txtPersonal12, txtPersonal13, txtPersonal15, txtPersonal14, txtPersonal16, txtPersonal21, txtPersonal19, txtPersonal17, txtPersonal20, txtPersonal18, txtPersonal22, txtPersonal23, txtPersonal24, txtPersonal25, txtPersonal26, txtAddress03, txtAddress04, txtAddress05, txtAddress01, txtAddress02, txtAddress06, txtAddress07, txtMobile01, txtEmail01, txtSocial01;
    @FXML
    TextArea txtField03, txtSocial02;
    @FXML
    Label lblClientStatus;
    @FXML
    TabPane TabPane;
    @FXML
    Tab PersonalInfo, Address, Mobile, Email, SocialMedia;
    @FXML
    DatePicker txtPersonal07;
    @FXML
    ComboBox cmbPersonal09, cmbPersonal10, cmbMobile01, cmbMobile02, cmbEmail01, cmbSocMed01;
    @FXML
    TableView tblAddress, tblMobile, tblEmail, tblSocMed;
    @FXML
    TableColumn indexAddress01, indexAddress02, indexAddress03, indexAddress04, indexAddress05, indexMobileNo01, indexMobileNo02, indexMobileNo03, indexMobileNo04, indexEmail01, indexEmail02, indexEmail03, indexSocMed01, indexSocMed02, indexSocMed03, indexSocMed04;
    @FXML
    GridPane gridAddress, gridMobile, gridEmail, gridSocMed;
    @FXML
    CheckBox cbAddress01, cbAddress02, cbAddress07, cbAddress03, cbAddress04, cbAddress06, cbAddress05, cbAddress08, cbMobileNo01, cbMobileNo02, cbEmail01, cbEmail02, cbSocMed01;
    @FXML
    Button btnAddAddress, btnAddMobile, btnAddEmail, btnAddSocMed, btnSave, btnCancel, btnExit;
    @FXML
    HBox hbButtons;
    @FXML
    FontAwesomeIconView glyphExit;

    final String MODULE = "Client Controller";
    GRiderCAS poGRider;
    LogWrapper poWrapper;

    ClientInfo poClient;
    String psClientID;
    String psCategorycode;

    int pnEditMode;
    int pnAddress;
    int pnMobile;
    int pnEmail;
    int pnSocmed;

    ObservableList<ModelAddress> address_data = FXCollections.observableArrayList();
    ObservableList<ModelMobile> mobile_data = FXCollections.observableArrayList();
    ObservableList<ModelEmail> email_data = FXCollections.observableArrayList();
    ObservableList<ModelSocialMedia> socialmedia_data = FXCollections.observableArrayList();

    JSONObject poJSON;
    boolean pbLoaded;
    boolean pbCancelled;
    boolean pbLoadingData;

    ObservableList<String> gender = FXCollections.observableArrayList("Male", "Female");
    ObservableList<String> civilstatus = FXCollections.observableArrayList("Single", "Married", "Separated", "Widowed", "Single Parent", "Single Parent w/ Live-in Partner");

    ObservableList<String> mobileOwn = ModelMobile.mobileOwn;
    ObservableList<String> mobileType = ModelMobile.mobileType;
    ObservableList<String> emailOwn = ModelEmail.emailOwn;
    ObservableList<String> socialTyp = ModelSocialMedia.socialTyp;

    public void setGRider(GRiderCAS griderCAS) {
        poGRider = griderCAS;
    }

    public void setLogWrapper(LogWrapper wrapper) {
        poWrapper = wrapper;
    }

    public void setClientId(String clientId) {
        psClientID = clientId;
    }

    public String getClientId() {
        return psClientID;
    }

    public ClientInfo getClient() {
        return poClient;
    }

    public void setCategory(String categorycode) {
        psCategorycode = categorycode;
    }

    public String getCategory() {
        return psCategorycode;
    }

    public boolean isCancelled() {
        return pbCancelled;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        try {
            if (poGRider == null) {
                ShowMessageFX.Warning(getStage(), "Application driver is not set.", "Warning", MODULE);
                getStage().close();
            }

            initFields();

            poClient = new ClientControllers(poGRider, poWrapper).ClientInfo();
            poClient.setClientType(ClientType.INDIVIDUAL);
            poClient.setRecordStatus("1");

            loadRecord();

            pbLoaded = true;
        } catch (SQLException | GuanzonException e) {
            ShowMessageFX.Error(getStage(), e.getMessage(), "Error", MODULE);
            getStage().close();
        }
    }

    void cmdButton_Click(ActionEvent event) {
        try {
            switch (((Button) event.getSource()).getId()) {
                case "btnExit":
                case "btnCancel":
                    psClientID = "";
                    pbCancelled = true;
                    getStage().close();
                    break;
                case "btnSave":
                    if (pnEditMode == EditMode.ADDNEW || pnEditMode == EditMode.UPDATE) {
                        poJSON = poClient.saveRecord();
                        if (!"success".equals((String) poJSON.get("result"))) {
                            ShowMessageFX.Warning(getStage(), (String) poJSON.get("message"), "Warning", MODULE);
                        } else {
                            ShowMessageFX.Information(getStage(), (String) poJSON.get("message"), "Success", MODULE);
                            psClientID = poClient.getModel().getClientId();
                            pbCancelled = false;
                            getStage().close();
                        }
                    }

                    break;
                case "btnAddAddress":
                    JSONObject addObjAddress = poClient.addAddress();
                    if ("error".equals((String) addObjAddress.get("result"))) {
                        ShowMessageFX.Information(getStage(), (String) addObjAddress.get("message"), "Computerized Acounting System", MODULE);
                        break;
                    } else {
                        poClient.Address(pnAddress).setClientId(poClient.getModel().getClientId());
                        pnAddress = poClient.getAddressCount() - 1;
                        tblAddress.getSelectionModel().select(pnAddress + 1);
                        addressTab().loadRecordAddress();

                        txtAddress03.requestFocus();
                    }
                    break;
                case "btnAddMobile":
                    JSONObject addObj = poClient.addMobile();
                    if ("error".equals((String) addObj.get("result"))) {
                        ShowMessageFX.Information(getStage(), (String) addObj.get("message"), "Computerized Acounting System", MODULE);
                        break;
                    } else {
                        poClient.Mobile(pnMobile).setClientId(poClient.getModel().getClientId());
                        pnMobile = poClient.getMobileCount() - 1;
                        tblMobile.getSelectionModel().select(pnMobile + 1);
                        contactTabs().loadRecordMobile();

                        txtMobile01.requestFocus();
                    }
                    break;
                case "btnAddEmail":
                    JSONObject addObjMail = poClient.addMail();

                    if ("error".equals((String) addObjMail.get("result"))) {
                        ShowMessageFX.Information(getStage(), (String) addObjMail.get("message"), "Computerized Acounting System", MODULE);
                        break;
                    } else {
                        poClient.Mail(pnEmail).setClientId(poClient.getModel().getClientId());
                        pnEmail = poClient.getMailCount() - 1;
                        tblEmail.getSelectionModel().select(pnEmail + 1);
                        contactTabs().loadRecordEmail();

                        txtEmail01.requestFocus();
                    }
                    break;
                case "btnAddSocMed":
                    JSONObject addSocMed = poClient.addSocMed();

                    if ("error".equals((String) addSocMed.get("result"))) {
                        ShowMessageFX.Information(getStage(), (String) addSocMed.get("message"), "Computerized Acounting System", MODULE);
                        break;
                    } else {
                        poClient.SocMed(pnSocmed).setClientId(poClient.getModel().getClientId());
                        pnSocmed = poClient.getSocMedCount() - 1;

                        tblSocMed.getSelectionModel().select(pnSocmed + 1);
                        contactTabs().loadRecordSocialMedia();

                        txtSocial01.requestFocus();
                    }
                    break;
            }
        } catch (CloneNotSupportedException | SQLException ex) {
            Logger.getLogger(getClass().getName()).log(Level.SEVERE, MiscUtil.getException(ex), ex);
            ShowMessageFX.Error(getStage(), MiscUtil.getException(ex), "Warning", MODULE);
        } catch (Exception e) {
            Logger.getLogger(getClass().getName()).log(Level.SEVERE, MiscUtil.getException(e), e);
            ShowMessageFX.Error(getStage(), MiscUtil.getException(e), "Warning", MODULE);
        }
    }

    void address_Clicked(MouseEvent event) {
        pnAddress = tblAddress.getSelectionModel().getSelectedIndex();

        if (pnAddress >= 0) {
            addressTab().getSelectedAddress();
        }
    }

    void mobile_Clicked(MouseEvent event) {
        pnMobile = tblMobile.getSelectionModel().getSelectedIndex();

        if (pnMobile >= 0) {
            contactTabs().getSelectedMobile();
        }
    }

    void email_Clicked(MouseEvent event) {
        pnEmail = tblEmail.getSelectionModel().getSelectedIndex();

        if (pnEmail >= 0) {
            contactTabs().getSelectedEmail();
        }
    }

    void socmed_Clicked(MouseEvent event) {
        pnSocmed = tblSocMed.getSelectionModel().getSelectedIndex();

        if (pnSocmed >= 0) {
            contactTabs().getSelectedSocialMedia();
        }
    }

    void txtPersonal_KeyPressed(KeyEvent event) {
        TextField txtField = (TextField) event.getSource();
        int lnIndex = Integer.parseInt(txtField.getId().substring(11, 13));

        String lsValue = txtField.getText();

        try {
            if (event.getCode() == F3 || event.getCode() == ENTER) {
                switch (lnIndex) {
                    case 6: //citizenship
                        poJSON = poClient.searcbNationality(lsValue, false);
                        if ("success".equals((String) poJSON.get("result"))) {
                            txtField.setText(poClient.getModel().Citizenship().getNationality());
                            CommonUtils.SetNextFocus(txtField);
                            event.consume();
                        }
                        break;
                    case 8: //birthplace
                        poJSON = poClient.searchBirthPlace(lsValue);
                        if ("success".equals((String) poJSON.get("result"))) {
                            txtField.setText(poClient.getModel().BirthTown().getDescription());
                            CommonUtils.SetNextFocus(txtField);
                            event.consume();
                        }
                        break;
                    case 11: //spouse
                        poJSON = poClient.searchSpouse(lsValue);
                        if ("success".equals((String) poJSON.get("result"))) {
                            txtField.setText(poClient.getSpouseName());
                            CommonUtils.SetNextFocus(txtField);
                            event.consume();
                        }
                        break;
                }
            }
        } catch (SQLException | GuanzonException e) {
            ShowMessageFX.Error(getStage(), e.getMessage(), "Error", MODULE);
            getStage().close();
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






    final ChangeListener<? super Boolean> txtPersonal_Focus = (o, ov, nv) -> {
        if (!pbLoaded) {
            return;
        }

        TextField txtField = (TextField) ((ReadOnlyBooleanPropertyBase) o).getBean();
        int lnIndex = Integer.parseInt(txtField.getId().substring(11, 13));

        String lsValue = txtField.getText();

//        if (lsValue == null || lsValue.isEmpty()) return;
        if (!nv) {//lost focus
            if (lnIndex == 2 || lnIndex == 3 || lnIndex == 4 || lnIndex == 5) {
                if (!lsValue.isEmpty()) {
                    lsValue = CommonUtils.TitleCase(lsValue);
                }
            }

            switch (lnIndex) {
                case 2:
                    poJSON = poClient.getModel().setLastName(lsValue);

                    if (!"success".equals((String) poJSON.get("result"))) {
                        ShowMessageFX.Error(getStage(), (String) poJSON.get("message"), "Warning", MODULE);
                    }

                    txtField.setText(poClient.getModel().getLastName());
                    txtField02.setText(formatFullName(poClient.getModel().getLastName(), poClient.getModel().getFirstName(), poClient.getModel().getSuffixName(), poClient.getModel().getMiddleName()));
                    break;
                case 3:
                    poJSON = poClient.getModel().setFirstName(lsValue);

                    if (!"success".equals((String) poJSON.get("result"))) {
                        ShowMessageFX.Error(getStage(), (String) poJSON.get("message"), "Warning", MODULE);
                    }

                    txtField.setText(poClient.getModel().getFirstName());
                    txtField02.setText(formatFullName(poClient.getModel().getLastName(), poClient.getModel().getFirstName(), poClient.getModel().getSuffixName(), poClient.getModel().getMiddleName()));
                    break;
                case 4:
                    poJSON = poClient.getModel().setMiddleName(lsValue);

                    if (!"success".equals((String) poJSON.get("result"))) {
                        ShowMessageFX.Error(getStage(), (String) poJSON.get("message"), "Warning", MODULE);
                    }

                    txtField.setText(poClient.getModel().getMiddleName());
                    txtField02.setText(formatFullName(poClient.getModel().getLastName(), poClient.getModel().getFirstName(), poClient.getModel().getSuffixName(), poClient.getModel().getMiddleName()));
                    break;
                case 5:
                    poJSON = poClient.getModel().setSuffixName(lsValue);

                    if (!"success".equals((String) poJSON.get("result"))) {
                        ShowMessageFX.Error(getStage(), (String) poJSON.get("message"), "Warning", MODULE);
                    }

                    txtField.setText(poClient.getModel().getSuffixName());
                    txtField02.setText(formatFullName(poClient.getModel().getLastName(), poClient.getModel().getFirstName(), poClient.getModel().getSuffixName(), poClient.getModel().getMiddleName()));
                    break;
                case 11: //Spouse
                    if (lsValue.isEmpty()) {
                        poJSON = poClient.getModel().setSpouseId(lsValue);
                        if (!"success".equals((String) poJSON.get("result"))) {
                            ShowMessageFX.Error(getStage(), (String) poJSON.get("message"), "Warning", MODULE);
                        }

                        txtField.setText("");
                    }
                    break;
                case 12:
                    poJSON = poClient.getModel().setMothersMaidenName(lsValue);

                    if (!"success".equals((String) poJSON.get("result"))) {
                        ShowMessageFX.Error(getStage(), (String) poJSON.get("message"), "Warning", MODULE);
                    }

                    txtField.setText(poClient.getModel().getMothersMaidenName());
                    break;
                case 13:
                    String lsTinPattern = "^\\d{3}-\\d{3}-\\d{3}$";
                    String lsTinPattern1 = "^\\d{3}-\\d{3}-\\d{3}-\\d{3}$";
                    if (!lsValue.matches(lsTinPattern) && !lsValue.matches(lsTinPattern1)) {
                        ShowMessageFX.Warning(getStage(), "TIN Number is invalid", "Warning", MODULE);
                        return;
                    }
                    poJSON = poClient.getModel().setTaxIdNumber(lsValue);
                    if (!"success".equals((String) poJSON.get("result"))) {
                        ShowMessageFX.Error(getStage(), (String) poJSON.get("message"), "Warning", MODULE);
                        return;
                    }

                    txtField.setText(poClient.getModel().getTaxIdNumber());
                    break;
                case 14:
                    poJSON = poClient.getModel().setLTOClientId(lsValue);

                    if (!"success".equals((String) poJSON.get("result"))) {
                        ShowMessageFX.Error(getStage(), (String) poJSON.get("message"), "Warning", MODULE);
                    }

                    txtField.setText(poClient.getModel().getLTOClientId());
                    break;
                case 15:
                    String lsNatlIDPattern = "^\\d{3}-\\d{2}-\\d{6}$";
                    if (!lsValue.matches(lsNatlIDPattern)) {
                        ShowMessageFX.Warning(getStage(), "National ID is invalid", "Warning", MODULE);
                        return;
                    }

                    poJSON = poClient.getModel().setPhNationalId(lsValue);
                    if (!"success".equals((String) poJSON.get("result"))) {
                        ShowMessageFX.Error(getStage(), (String) poJSON.get("message"), "Warning", MODULE);
                    }

                    txtField.setText(poClient.getModel().getPhNationalId());
                    break;
                case 16:
                    lsValue = removeComma(lsValue);
                    poJSON = poClient.ClientEmployment().setAddressYears(Double.parseDouble(lsValue));
                    if (!"success".equals((String) poJSON.get("result"))) {
                        ShowMessageFX.Error(getStage(), (String) poJSON.get("message"), "Warning", MODULE);
                    }
                    txtField.setText(String.valueOf(poClient.ClientEmployment().getAddressYears()));
                    break;
                case 17:
                    poJSON = poClient.ClientEmployment().setIncomeSource(lsValue);
                    if (!"success".equals((String) poJSON.get("result"))) {
                        ShowMessageFX.Error(getStage(), (String) poJSON.get("message"), "Warning", MODULE);
                    }
                    txtField.setText(String.valueOf(poClient.ClientEmployment().getIncomeSource()));
                    break;
                case 18:
                    poJSON = poClient.ClientEmployment().setPosition(lsValue);
                    if (!"success".equals((String) poJSON.get("result"))) {
                        ShowMessageFX.Error(getStage(), (String) poJSON.get("message"), "Warning", MODULE);
                    }
                    txtField.setText(String.valueOf(poClient.ClientEmployment().getPosition()));
                    break;
                case 19:
                    lsValue = removeComma(lsValue);
                    poJSON = poClient.ClientEmployment().setDependents(Integer.parseInt(lsValue));
                    if (!"success".equals((String) poJSON.get("result"))) {
                        ShowMessageFX.Error(getStage(), (String) poJSON.get("message"), "Warning", MODULE);
                    }
                    txtField.setText(String.valueOf(poClient.ClientEmployment().getDependents()));
                    break;
                case 20:
                    poJSON = poClient.ClientEmployment().setEmployerName(lsValue);
                    if (!"success".equals((String) poJSON.get("result"))) {
                        ShowMessageFX.Error(getStage(), (String) poJSON.get("message"), "Warning", MODULE);
                    }
                    txtField.setText(String.valueOf(poClient.ClientEmployment().getEmployerName()));
                    break;
                case 21:
                    poJSON = poClient.ClientEmployment().setBusinessAddress(lsValue);
                    if (!"success".equals((String) poJSON.get("result"))) {
                        ShowMessageFX.Error(getStage(), (String) poJSON.get("message"), "Warning", MODULE);
                    }
                    txtField.setText(String.valueOf(poClient.ClientEmployment().getBusinessAddress()));
                    break;
                case 22:
                    if (!CommonUtils.isValidEmail(lsValue)) {
                        ShowMessageFX.Warning(getStage(), "Invalid E-mail", "Computerized Acounting System", MODULE);
                        poJSON = poClient.ClientEmployment().setOfficeEmail("");
                        break;
                    }
                    poJSON = poClient.ClientEmployment().setOfficeEmail(lsValue);
                    if (!"success".equals((String) poJSON.get("result"))) {
                        ShowMessageFX.Error(getStage(), (String) poJSON.get("message"), "Warning", MODULE);
                    }
                    txtField.setText(String.valueOf(poClient.ClientEmployment().getOfficeEmail()));
                    break;
                case 23:
                    lsValue = removeComma(lsValue);
                    poJSON = poClient.ClientEmployment().setWorkYears(Double.parseDouble(lsValue));
                    if (!"success".equals((String) poJSON.get("result"))) {
                        ShowMessageFX.Error(getStage(), (String) poJSON.get("message"), "Warning", MODULE);
                    }
                    txtField.setText(String.valueOf(poClient.ClientEmployment().getWorkYears()));
                    break;
                case 24:
                    lsValue = removeComma(lsValue);
                    poJSON = poClient.ClientEmployment().setGrossIncome(Double.parseDouble(lsValue));
                    if (!"success".equals((String) poJSON.get("result"))) {
                        ShowMessageFX.Error(getStage(), (String) poJSON.get("message"), "Warning", MODULE);
                    }
                    txtField.setText(String.valueOf(setIntegerValueToDecimalFormat(poClient.ClientEmployment().getGrossIncome(), false)));
                    break;
                case 25:
                    poJSON = poClient.getModel().setFatherName(lsValue);
                    if (!"success".equals((String) poJSON.get("result"))) {
                        ShowMessageFX.Error(getStage(), (String) poJSON.get("message"), "Warning", MODULE);
                    }
                    txtField.setText(poClient.getModel().getFatherName());
                    break;
                case 26:
                    poJSON = poClient.getModel().setMotherName(lsValue);
                    if (!"success".equals((String) poJSON.get("result"))) {
                        ShowMessageFX.Error(getStage(), (String) poJSON.get("message"), "Warning", MODULE);
                    }
                    txtField.setText(poClient.getModel().getMotherName());
                    break;
            }
        } else {//got focus
            txtField.selectAll();
        }
    };

    public static String setIntegerValueToDecimalFormat(Object foObject, boolean fbIs4Decimal) {
        String lsDecimalFormat = fbIs4Decimal ? "#,##0.0000" : "#,##0.00";
        DecimalFormat format = new DecimalFormat(lsDecimalFormat);
        try {
            if (foObject != null) {
                return format.format(Double.parseDouble(String.valueOf(foObject)));
            }
        } catch (NumberFormatException e) {
            System.err.println("Error: Invalid number format for input - " + foObject);
        } catch (Exception e) {
            System.err.println("An unexpected error occurred: " + e.getMessage());
        }
        return fbIs4Decimal ? "0.0000" : "0.00";
    }

    public static String removeComma(String numberStr) {
        if (numberStr == null || numberStr.isEmpty()) {
            return "0";
        }

        // Remove commas
        String clean = numberStr.replace(",", "");

        // Check if it's exactly negative zero
        if (clean.matches("-0+(\\.0+)?")) {
            return "0";
        }

        return clean.isEmpty() ? "0" : clean;
    }









    static class CommaFormater {

        boolean isUpdating;
        AtomicBoolean isAdjusting;
        int newCaretPos;
    }

    public static void setCommaFormatter(TextField... textFields) {

        DecimalFormat finalFormat = (DecimalFormat) NumberFormat.getNumberInstance(Locale.US);
        finalFormat.setGroupingUsed(true);
        finalFormat.setMinimumFractionDigits(2);
        finalFormat.setMaximumFractionDigits(2);

        for (TextField textField : textFields) {
            final CommaFormater data = new CommaFormater();
            data.isUpdating = false;
            data.isAdjusting = new AtomicBoolean(false);
            data.newCaretPos = 0;
            // Disables other character
            UnaryOperator<TextFormatter.Change> filter = change -> {
                String newText = change.getControlNewText();
                if (!newText.matches("[\\d,\\.]*")) {
                    return null;
                }

                long dotCount = newText.chars().filter(c -> c == '.').count();
                if (dotCount > 1) {
                    return null;
                }

                return change;
            };
            textField.setTextFormatter(new TextFormatter<>(filter));
            // Real-time formatting
            textField.textProperty().addListener((obs, oldValue, newValue) -> {
                if (data.isAdjusting.get() == true) {
                    return;
                }
                try {
                    if (data.isUpdating) {
                        return;
                    }
                    data.isUpdating = true;
                    String clean = newValue.replaceAll(",", "");
                    if (clean.isEmpty() || clean.equals(".") || clean.matches("0*\\.0*")) {
                        data.isUpdating = false;
                        return;
                    }
                    try {
                        String integerPart = clean;
                        String decimalPart = "";
                        int dotIndex = clean.indexOf(".");
                        if (dotIndex >= 0) {
                            integerPart = clean.substring(0, dotIndex);
                            decimalPart = clean.substring(dotIndex);
                        }
                        long integerVal = integerPart.isEmpty() ? 0 : Long.parseLong(integerPart);
                        String formattedInteger = NumberFormat.getIntegerInstance(Locale.US).format(integerVal);
                        String formatted = formattedInteger + decimalPart;
                        Platform.runLater(() -> {
                            data.isAdjusting.set(true);
                            int originalCaretPos = textField.getCaretPosition();
                            textField.setText(formatted);
                            int offset = formatted.length() - newValue.length();
                            data.newCaretPos = originalCaretPos + offset;
                            data.newCaretPos = Math.max(0, Math.min(formatted.length(), data.newCaretPos));
                            data.isAdjusting.set(false);
                        });
                        Platform.runLater(() -> {
                            textField.positionCaret(data.newCaretPos);
                        });
                    } catch (Exception e) {
                    }
                    data.isUpdating = false;
                } catch (Exception e) {
                    data.isUpdating = false;
                }

            });
        }
    }

    void initFields() {
        applyMask("XXX-XXX-XXX-XXX", txtPersonal13); //Default mask
        applyMask("XXX-XX-XXXXXX", txtPersonal15);

        setCommaFormatter(txtPersonal16, txtPersonal19, txtPersonal23, txtPersonal24);

        txtPersonal02.focusedProperty().addListener(txtPersonal_Focus);
        txtPersonal03.focusedProperty().addListener(txtPersonal_Focus);
        txtPersonal04.focusedProperty().addListener(txtPersonal_Focus);
        txtPersonal05.focusedProperty().addListener(txtPersonal_Focus);
        txtPersonal06.focusedProperty().addListener(txtPersonal_Focus);
        txtPersonal08.focusedProperty().addListener(txtPersonal_Focus);
        txtPersonal11.focusedProperty().addListener(txtPersonal_Focus);
        txtPersonal12.focusedProperty().addListener(txtPersonal_Focus);
        txtPersonal13.focusedProperty().addListener(txtPersonal_Focus);
        txtPersonal14.focusedProperty().addListener(txtPersonal_Focus);
        txtPersonal15.focusedProperty().addListener(txtPersonal_Focus);
        txtPersonal16.focusedProperty().addListener(txtPersonal_Focus);
        txtPersonal17.focusedProperty().addListener(txtPersonal_Focus);
        txtPersonal18.focusedProperty().addListener(txtPersonal_Focus);
        txtPersonal19.focusedProperty().addListener(txtPersonal_Focus);
        txtPersonal20.focusedProperty().addListener(txtPersonal_Focus);
        txtPersonal21.focusedProperty().addListener(txtPersonal_Focus);
        txtPersonal22.focusedProperty().addListener(txtPersonal_Focus);
        txtPersonal23.focusedProperty().addListener(txtPersonal_Focus);
        txtPersonal24.focusedProperty().addListener(txtPersonal_Focus);
        txtPersonal25.focusedProperty().addListener(txtPersonal_Focus);
        txtPersonal26.focusedProperty().addListener(txtPersonal_Focus);

        txtPersonal02.setOnKeyPressed(this::txtPersonal_KeyPressed);
        txtPersonal03.setOnKeyPressed(this::txtPersonal_KeyPressed);
        txtPersonal04.setOnKeyPressed(this::txtPersonal_KeyPressed);
        txtPersonal05.setOnKeyPressed(this::txtPersonal_KeyPressed);
        txtPersonal06.setOnKeyPressed(this::txtPersonal_KeyPressed);
        txtPersonal08.setOnKeyPressed(this::txtPersonal_KeyPressed);
        txtPersonal11.setOnKeyPressed(this::txtPersonal_KeyPressed);
        txtPersonal12.setOnKeyPressed(this::txtPersonal_KeyPressed);
        txtPersonal14.setOnKeyPressed(this::txtPersonal_KeyPressed);

        txtAddress01.focusedProperty().addListener(addressTab().txtAddress_Focus);
        txtAddress02.focusedProperty().addListener(addressTab().txtAddress_Focus);
        txtAddress03.focusedProperty().addListener(addressTab().txtAddress_Focus);
        txtAddress04.focusedProperty().addListener(addressTab().txtAddress_Focus);
        txtAddress05.focusedProperty().addListener(addressTab().txtAddress_Focus);
        txtAddress06.focusedProperty().addListener(addressTab().txtAddress_Focus);
        txtAddress07.focusedProperty().addListener(addressTab().txtAddress_Focus);

        txtAddress01.setOnKeyPressed(addressTab()::txtAddress_KeyPressed);
        txtAddress02.setOnKeyPressed(addressTab()::txtAddress_KeyPressed);
        txtAddress03.setOnKeyPressed(addressTab()::txtAddress_KeyPressed);
        txtAddress04.setOnKeyPressed(addressTab()::txtAddress_KeyPressed);
        txtAddress05.setOnKeyPressed(addressTab()::txtAddress_KeyPressed);
        txtAddress06.setOnKeyPressed(addressTab()::txtAddress_KeyPressed);
        txtAddress07.setOnKeyPressed(addressTab()::txtAddress_KeyPressed);

        txtMobile01.setOnKeyPressed(contactTabs()::txtMobile_KeyPressed);
        txtMobile01.focusedProperty().addListener(contactTabs().txtMobile_Focus);

        txtEmail01.setOnKeyPressed(contactTabs()::txtEmail_KeyPressed);
        txtEmail01.focusedProperty().addListener(contactTabs().txtEmail_Focus);

        txtSocial01.setOnKeyPressed(contactTabs()::txtSocMed_KeyPressed);
        txtSocial02.setOnKeyPressed(contactTabs()::txtAreaSocMed_KeyPressed);
        txtSocial01.focusedProperty().addListener(contactTabs().txtSocmed_Focus);
        txtSocial02.focusedProperty().addListener(contactTabs().txtAreaSocmed_Focus);

        btnExit.setOnAction(this::cmdButton_Click);
        btnCancel.setOnAction(this::cmdButton_Click);
        btnSave.setOnAction(this::cmdButton_Click);
        btnAddAddress.setOnAction(this::cmdButton_Click);
        btnAddMobile.setOnAction(this::cmdButton_Click);
        btnAddEmail.setOnAction(this::cmdButton_Click);
        btnAddSocMed.setOnAction(this::cmdButton_Click);

        tblAddress.setOnMouseClicked(this::address_Clicked);
        tblMobile.setOnMouseClicked(this::mobile_Clicked);
        tblEmail.setOnMouseClicked(this::email_Clicked);
        tblSocMed.setOnMouseClicked(this::socmed_Clicked);

        cmbPersonal09.setItems(gender);
        cmbPersonal10.setItems(civilstatus);
        cmbMobile01.setItems(mobileOwn);
        cmbMobile02.setItems(mobileType);
        cmbEmail01.setItems(emailOwn);
        cmbSocMed01.setItems(socialTyp);

        cmbPersonal09.setOnAction(event -> {
            poJSON = poClient.getModel().setGender(String.valueOf(cmbPersonal09.getSelectionModel().getSelectedIndex()));

            if (!"success".equals((String) poJSON.get("result"))) {
                ShowMessageFX.Error(getStage(), (String) poJSON.get("message"), "Warning", MODULE);
            }
        });

        cmbPersonal10.setOnAction(event -> {
            poJSON = poClient.getModel().setCivilStatus(String.valueOf(cmbPersonal10.getSelectionModel().getSelectedIndex()));
            if (!"success".equals((String) poJSON.get("result"))) {
                ShowMessageFX.Error(getStage(), (String) poJSON.get("message"), "Warning", MODULE);
            }
            if (Integer.parseInt(poClient.getModel().getCivilStatus()) != 1) {
                poClient.getModel().setSpouseId("");
                txtPersonal11.setText("");
                txtPersonal11.setDisable(true);
            } else {
                txtPersonal11.setDisable(false);
            }
        });

        cmbMobile01.setOnAction(event -> {
            poJSON = poClient.Mobile(pnMobile).setOwnershipType(String.valueOf(cmbMobile01.getSelectionModel().getSelectedIndex()));

            if (!"success".equals((String) poJSON.get("result"))) {
                ShowMessageFX.Error(getStage(), (String) poJSON.get("message"), "Warning", MODULE);
            }

            contactTabs().loadRecordMobile();
        });

        cmbMobile02.setOnAction(event -> {
            poJSON = poClient.Mobile(pnMobile).setMobileType(String.valueOf(cmbMobile02.getSelectionModel().getSelectedIndex()));

            if (!"success".equals((String) poJSON.get("result"))) {
                ShowMessageFX.Error(getStage(), (String) poJSON.get("message"), "Warning", MODULE);
            }

            contactTabs().loadRecordMobile();
        });

        cmbEmail01.setOnAction(event -> {
            poJSON = poClient.Mail(pnEmail).setOwnershipType(String.valueOf(cmbEmail01.getSelectionModel().getSelectedIndex()));

            if (!"success".equals((String) poJSON.get("result"))) {
                ShowMessageFX.Error(getStage(), (String) poJSON.get("message"), "Warning", MODULE);
            }

            contactTabs().loadRecordEmail();
        });

        cmbSocMed01.setOnAction(event -> {
            poJSON = poClient.SocMed(pnSocmed).setSocMedType(String.valueOf(cmbSocMed01.getSelectionModel().getSelectedIndex()));

            if (!"success".equals((String) poJSON.get("result"))) {
                ShowMessageFX.Error(getStage(), (String) poJSON.get("message"), "Warning", MODULE);
            }

            contactTabs().loadRecordSocialMedia();
        });

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        txtPersonal07.setConverter(new StringConverter<LocalDate>() {
            @Override
            public String toString(LocalDate date) {
                return (date != null) ? date.format(formatter) : "";
            }

            @Override
            public LocalDate fromString(String string) {
                return (string != null && !string.isEmpty()) ? LocalDate.parse(string, formatter) : null;
            }
        });

        txtPersonal07.focusedProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue) {
                try {
                    // Lost focus
                    LocalDate selectedDate = LocalDate.parse(txtPersonal07.getEditor().getText(), DateTimeFormatter.ofPattern(SQLUtil.FORMAT_SHORT_DATE));
                    SimpleDateFormat sdfFormat = new SimpleDateFormat(SQLUtil.FORMAT_SHORT_DATE);
                    String lsServerDate = sdfFormat.format(poGRider.getServerDate());
                    LocalDate currentDate = LocalDate.parse(lsServerDate, DateTimeFormatter.ofPattern(SQLUtil.FORMAT_SHORT_DATE));

                    String formattedDate = formatter.format(currentDate);
                    if (selectedDate.isAfter(currentDate)) { //if validated set to current
                        ShowMessageFX.Warning(getStage(), "Unable to input future date", "Warning", MODULE);
                        poClient.getModel().setBirthDate((SQLUtil.toDate(formattedDate, "yyyy-MM-dd")));
                        txtPersonal07.setValue(currentDate);
                        txtPersonal07.getEditor().setText(
                                txtPersonal07.getConverter().toString(currentDate)
                        );
                        return;
                    }
                    LocalDate localbdate = LocalDate.parse(selectedDate.toString(), formatter);
                    formattedDate = formatter.format(selectedDate);
                    poClient.getModel().setBirthDate((SQLUtil.toDate(formattedDate, "yyyy-MM-dd")));
                    txtPersonal07.setValue(localbdate);
                } catch (SQLException ex) {
                    Logger.getLogger(getClass().getName()).log(Level.SEVERE, null, ex);
                }
            }
        });

        addressTab().initAddressCheckbox();
        contactTabs().initMobileCheckbox();
        contactTabs().initEmailCheckbox();
        contactTabs().initSocialMediaCheckbox();

        clearfields();
    }

    void clearfields() {
        txtField01.setText("");
        txtField02.setText("");
        txtField03.setText("");

        txtPersonal02.setText("");
        txtPersonal03.setText("");
        txtPersonal04.setText("");
        txtPersonal05.setText("");
        txtPersonal06.setText("");
        txtPersonal07.setValue(LocalDate.now());
        txtPersonal08.setText("");
        txtPersonal11.setText("");
        txtPersonal12.setText("");
        txtPersonal13.setText("");
        txtPersonal14.setText("");
        txtPersonal15.setText("");
        txtPersonal16.setText("");
        txtPersonal17.setText("");
        txtPersonal18.setText("");
        txtPersonal19.setText("");
        txtPersonal20.setText("");
        txtPersonal21.setText("");
        txtPersonal22.setText("");
        txtPersonal23.setText("");
        txtPersonal24.setText("");
        txtPersonal25.setText("");
        txtPersonal26.setText("");

        txtAddress01.setText("");
        txtAddress02.setText("");
        txtAddress03.setText("");
        txtAddress04.setText("");
        txtAddress05.setText("");
        txtAddress06.setText("0.00");
        txtAddress07.setText("0.00");

        cbAddress01.selectedProperty().set(false);
        cbAddress02.selectedProperty().set(false);
        cbAddress03.selectedProperty().set(false);
        cbAddress04.selectedProperty().set(false);
        cbAddress05.selectedProperty().set(false);
        cbAddress06.selectedProperty().set(false);
        cbAddress07.selectedProperty().set(false);
        cbAddress08.selectedProperty().set(false);

        txtMobile01.setText("");
        cbMobileNo01.selectedProperty().set(false);
        cbMobileNo02.selectedProperty().set(false);

        txtEmail01.setText("");
        cbEmail01.selectedProperty().set(false);
        cbEmail02.selectedProperty().set(false);

        txtSocial01.setText("");
        txtSocial02.setText("");

        pnAddress = 0;
        pnMobile = 0;
        pnEmail = 0;
        pnSocmed = 0;

        addressTab().initAddressGrid();
        contactTabs().initMobileGrid();
        contactTabs().initEmailGrid();
        contactTabs().initSocialMediaGrid();
    }

    void loadRecord() {
        try {
            pnEditMode = psClientID.isEmpty() ? EditMode.ADDNEW : EditMode.UPDATE;

            if (pnEditMode == EditMode.ADDNEW) {
                poJSON = poClient.newRecord();
                if (!"success".equals((String) poJSON.get("result"))) {
                    ShowMessageFX.Error(getStage(), (String) poJSON.get("message"), "Error", MODULE);
                    getStage().close();
                }

                anchorPersonal.setDisable(false);
                gridAddress.setDisable(false);
                gridMobile.setDisable(false);
                gridEmail.setDisable(false);
                gridSocMed.setDisable(false);

                lblClientStatus.setText("***NEW CUSTOMER");
            } else {
                poJSON = poClient.openClientRecord(psClientID);
                if (!"success".equals((String) poJSON.get("result"))) {
                    ShowMessageFX.Error(getStage(), (String) poJSON.get("message"), "Error", MODULE);
                    getStage().close();
                }

                poJSON = poClient.updateRecord();
                if (!"success".equals((String) poJSON.get("result"))) {
                    ShowMessageFX.Error(getStage(), (String) poJSON.get("message"), "Error", MODULE);
                    getStage().close();
                }

//                anchorPersonal.setDisable(true);
//                gridAddress.setDisable(true);
//                gridMobile.setDisable(true);
//                gridEmail.setDisable(true);
//                gridSocMed.setDisable(true);
                lblClientStatus.setText("***REPEAT CUSTOMER");
            }

            txtField01.setText(poClient.getModel().getClientId());
            txtField02.setText(poClient.getModel().getCompanyName());
            txtField03.setText(""); //todo: put full address here      

            cmbPersonal09.getSelectionModel().selectFirst();
            poClient.getModel().setGender(String.valueOf(cmbPersonal09.getSelectionModel().getSelectedIndex()));

            cmbPersonal10.getSelectionModel().selectFirst();
            poClient.getModel().setCivilStatus(String.valueOf(cmbPersonal10.getSelectionModel().getSelectedIndex()));

            cmbMobile01.getSelectionModel().selectFirst();
            cmbMobile02.getSelectionModel().selectFirst();
            if (poClient.Mobile(pnMobile) != null) {
                poClient.Mobile(pnMobile).setOwnershipType(String.valueOf(cmbMobile01.getSelectionModel().getSelectedIndex()));
                poClient.Mobile(pnMobile).setMobileType(String.valueOf(cmbMobile02.getSelectionModel().getSelectedIndex()));
            }

            cmbEmail01.getSelectionModel().selectFirst();
            if (poClient.Mail(pnEmail) != null) {
                poClient.Mail(pnEmail).setOwnershipType(String.valueOf(cmbEmail01.getSelectionModel().getSelectedIndex()));
            }

            cmbSocMed01.getSelectionModel().selectFirst();
            if (poClient.SocMed(pnSocmed) != null) {
                poClient.SocMed(pnSocmed).setSocMedType(String.valueOf(cmbSocMed01.getSelectionModel().getSelectedIndex()));
            }

            loadRecordPersonalInfo();
            addressTab().loadRecordAddress();
            contactTabs().loadRecordMobile();
            contactTabs().loadRecordEmail();
            contactTabs().loadRecordSocialMedia();

            if (pnEditMode == EditMode.ADDNEW) {
                txtPersonal02.requestFocus();
                txtPersonal02.selectAll();
            } else {
                btnSave.requestFocus();
            }
        } catch (SQLException | GuanzonException | CloneNotSupportedException e) {
            e.printStackTrace();
            ShowMessageFX.Error(getStage(), e.getMessage(), "Error", MODULE);
            getStage().close();
        }
    }










    void loadRecordPersonalInfo() {
        try {
            txtPersonal02.setText(poClient.getModel().getLastName());
            txtPersonal03.setText(poClient.getModel().getFirstName());
            txtPersonal04.setText(poClient.getModel().getMiddleName());
            txtPersonal05.setText(poClient.getModel().getSuffixName());

            Country loCountry = new Country();
            loCountry.setApplicationDriver(poGRider);

            loCountry.setRecordStatus("1");
            loCountry.initialize();
            loCountry.openRecord(poClient.getModel().getCitizenshipId());
            txtPersonal06.setText(loCountry.getModel().getNationality());

            if (!poClient.getModel().getBirthDate().equals("")) {
                Object lobirthdate = poClient.getModel().getBirthDate();
                if (lobirthdate == null) {
                    txtPersonal07.setValue(LocalDate.now());
                } else if (lobirthdate instanceof Timestamp) {
                    Timestamp timestamp = (Timestamp) lobirthdate;
                    LocalDate localDate = timestamp.toLocalDateTime().toLocalDate();
                    txtPersonal07.setValue(localDate);
                } else if (lobirthdate instanceof Date) {
                    Date sqlDate = (Date) lobirthdate;
                    LocalDate localDate = sqlDate.toLocalDate();
                    txtPersonal07.setValue(localDate);
                } else {
                }
            }

            if (poClient.getModel().getBirthPlaceId() != null && !poClient.getModel().getBirthPlaceId().equals("")) {

                TownCity loTownCity = new TownCity();
                loTownCity.setApplicationDriver(poGRider);
                loTownCity.setRecordStatus("1");
                loTownCity.initialize();
                loTownCity.openRecord(poClient.getModel().getBirthPlaceId());

                Province loProvince = new Province();
                loProvince.setApplicationDriver(poGRider);
                loProvince.setRecordStatus("1");
                loProvince.initialize();
                loProvince.openRecord(loTownCity.getModel().getProvinceId());

                txtPersonal08.setText(loTownCity.getModel().getDescription() + ", " + loProvince.getModel().getDescription());
            }
            int lsGender = Integer.parseInt(poClient.getModel().getGender());
            cmbPersonal09.getSelectionModel().select(lsGender);

            int lsCivilStatus = Integer.parseInt(poClient.getModel().getCivilStatus());
            cmbPersonal10.getSelectionModel().select(lsCivilStatus);

            txtPersonal11.setDisable(lsCivilStatus != 1);
            txtPersonal11.setText(poClient.getSpouseName());
            txtPersonal12.setText(poClient.getModel().getMothersMaidenName());
            txtPersonal13.setText(poClient.getModel().getTaxIdNumber());
            txtPersonal14.setText(poClient.getModel().getLTOClientId());
            txtPersonal15.setText(poClient.getModel().getPhNationalId());
            txtPersonal16.setText(String.valueOf(poClient.ClientEmployment().getAddressYears()));
            txtPersonal17.setText(String.valueOf(poClient.ClientEmployment().getIncomeSource()));
            txtPersonal18.setText(String.valueOf(poClient.ClientEmployment().getPosition()));
            txtPersonal19.setText(String.valueOf(poClient.ClientEmployment().getDependents()));
            txtPersonal20.setText(String.valueOf(poClient.ClientEmployment().getEmployerName()));
            txtPersonal21.setText(String.valueOf(poClient.ClientEmployment().getBusinessAddress()));
            txtPersonal22.setText(String.valueOf(poClient.ClientEmployment().getOfficeEmail()));
            txtPersonal23.setText(String.valueOf(poClient.ClientEmployment().getWorkYears()));
            txtPersonal24.setText(String.valueOf(setIntegerValueToDecimalFormat(poClient.ClientEmployment().getGrossIncome(), false)));

            txtPersonal25.setText(poClient.getModel().getFatherName());
            txtPersonal26.setText(poClient.getModel().getMotherName());
        } catch (SQLException | GuanzonException e) {
            e.printStackTrace();
        }
    }





    public Stage getStage() {
        return (Stage) AnchorMain.getScene().getWindow();
    }

    public static void applyMask(final String format,
            final TextField textField) {

        final boolean[] isUpdating = {false};

        /*
     * Backspace handling
         */
        textField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.BACK_SPACE) {
                int caret = textField.getCaretPosition();
                String text = textField.getText();
                if (caret > 0 && caret <= text.length()) {
                    if (text.charAt(caret - 1) == '-') {
                        int newPos = caret - 1;
                        StringBuilder sb = new StringBuilder(text);
                        sb.deleteCharAt(caret - 1);
                        if (newPos - 1 >= 0) {
                            sb.deleteCharAt(newPos - 1);
                            newPos--;
                        }

                        isUpdating[0] = true;
                        textField.setText(formatText(sb.toString(), format));
                        textField.positionCaret(Math.max(newPos, 0));
                        isUpdating[0] = false;
                        event.consume();
                    }
                }
            }
        });

        /*
     * Realtime formatting
         */
        textField.textProperty().addListener((obs,
                oldValue,
                newValue) -> {

            if (isUpdating[0]) {
                return;
            }

            String formatted = formatText(newValue, format);

            if (!formatted.equals(newValue)) {
                int caret = textField.getCaretPosition();
                isUpdating[0] = true;
                textField.setText(formatted);

                if (caret > formatted.length()) {
                    caret = formatted.length();
                }

                textField.positionCaret(caret);

                isUpdating[0] = false;
            }
        });

        /*
     * Lost focus formatting
     * ONLY THIS TEXTFIELD WILL TRIGGER
         */
        textField.focusedProperty().addListener((obs,
                oldFocused,
                newFocused) -> {
            /*
         * Trigger only when THIS field lost focus
             */
            if (oldFocused && !newFocused) {
                String formatted = formatText(textField.getText(), format);
                isUpdating[0] = true;
                textField.setText(formatted);
                isUpdating[0] = false;
            }
        });
    }

    static String formatText(String value,
            String format) {

        String digitsOnly = value.replaceAll("[^0-9]", "");

        StringBuilder formatted = new StringBuilder();

        int digitIndex = 0;
        for (int i = 0; i < format.length(); i++) {
            char maskChar = format.charAt(i);
            if (maskChar == 'X') {
                if (digitIndex < digitsOnly.length()) {
                    formatted.append(digitsOnly.charAt(digitIndex));
                    digitIndex++;
                } else {
                    break;
                }

            } else if (maskChar == '-') {
                if (digitIndex > 0 && digitIndex < digitsOnly.length()) {
                    formatted.append("-");
                }
            }
        }
        return formatted.toString();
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

    static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    static String cap(String s) {
        if (isEmpty(s)) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (String word : s.trim().split("\\s+")) {
            sb.append(Character.toUpperCase(word.charAt(0)) + word.substring(1).toLowerCase()).append(" ");
        }
        return sb.toString().trim();
    }
}
