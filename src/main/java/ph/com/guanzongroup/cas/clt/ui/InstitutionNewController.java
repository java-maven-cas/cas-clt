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

public class InstitutionNewController implements Initializable {
    //the parts split out of this screen (same package)
    private InstitutionAddressTab poInstitutionAddressTab;

    InstitutionAddressTab addressTab() {
        if (poInstitutionAddressTab == null) {
            poInstitutionAddressTab = new InstitutionAddressTab(this);
        }
        return poInstitutionAddressTab;
    }

    private InstitutionContactTab poInstitutionContactTab;

    InstitutionContactTab contactTab() {
        if (poInstitutionContactTab == null) {
            poInstitutionContactTab = new InstitutionContactTab(this);
        }
        return poInstitutionContactTab;
    }



    @FXML
    AnchorPane AnchorMain;

    @FXML
    TextField txtField01;

    @FXML
    TextField txtField02;

    @FXML
    TextArea txtField03;

    @FXML
    TabPane TabPane;

    @FXML
    Tab Company;

    @FXML
    AnchorPane anchorAddress;
    @FXML
    GridPane gridAddress;

    @FXML
    TableView<ModelAddress> tblAddress;

    @FXML
    TableColumn<ModelAddress, String> indexAddress01;

    @FXML
    TableColumn<ModelAddress, String> indexAddress02;

    @FXML
    TableColumn<ModelAddress, String> indexAddress03;

    @FXML
    TableColumn<ModelAddress, String> indexAddress04;

    @FXML
    TableColumn<ModelAddress, String> indexAddress05;

    @FXML
    TextField txtAddress03;

    @FXML
    TextField txtAddress04;

    @FXML
    TextField txtAddress05;

    @FXML
    TextField txtAddress01;

    @FXML
    TextField txtAddress02;

    @FXML
    TextField txtAddress06;

    @FXML
    CheckBox cbAddress01;

    @FXML
    CheckBox cbAddress02;

    @FXML
    CheckBox cbAddress08;

    @FXML
    Button btnAddAddress;

    @FXML
    Label lblClientStatus;
    @FXML
    TextField txtAddress00;

    @FXML
    Tab Contact;

    @FXML
    AnchorPane anchorSocMed;
    @FXML
    GridPane gridSocMed;

    @FXML
    CheckBox cbContact01;

    @FXML
    CheckBox cbContact02;

    @FXML
    CheckBox cbContact00; //payee

    @FXML
    Button btnAddContact, btnAddClient, btnAddRole;

    @FXML
    TextField txtContact00; //fullname

    @FXML
    TextField txtContact01; //position

    @FXML
    TextField txtContact02; //mobile no

    @FXML
    TextField txtContact03; //landline

    @FXML
    TextField txtContact04; //fax no

    @FXML
    TextField txtContact05; //email

    @FXML
    TextField txtContact06; //job title

    @FXML
    TextField txtContact07; //department

    @FXML
    TextField txtContact08; //role

    @FXML
    TableView<ModelContactPerson> tblSocMed;

    @FXML
    TableColumn<ModelContactPerson, String> indexSocMed01; //index

    @FXML
    TableColumn<ModelContactPerson, String> indexSocMed02; //name

    @FXML
    TableColumn<ModelContactPerson, String> indexSocMed03; //role

    @FXML
    TableColumn<ModelContactPerson, String> indexSocMed04; //status

    @FXML
    HBox hbButtons;

    @FXML
    Button btnSave;

    @FXML
    Button btnCancel;

    @FXML
    AnchorPane draggablePane;

    @FXML
    Button btnExit;

    @FXML
    FontAwesomeIconView glyphExit;

    final String MODULE = "Institution Controller";
    GRiderCAS poGRider;
    LogWrapper poWrapper;

    ClientInfo poClient;
    String psClientID;

    int pnEditMode;
    int pnCompany;
    int pnContactPerson;

    ObservableList<ModelAddress> company_data = FXCollections.observableArrayList();
    ObservableList<ModelContactPerson> contactPerson_data = FXCollections.observableArrayList();

    JSONObject poJSON;
    boolean pbLoaded;
    boolean pbCancelled;
    boolean pbLoadingData;

    String psCategory;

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

    public boolean isCancelled() {
        return pbCancelled;
    }

    private boolean pbRequired;

    public void setRequiredPayeee(boolean requiredPayment) {
        pbRequired = requiredPayment;
    }

    public void setCategoryCode(String categoryCd) {
        psCategory = categoryCd;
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
            poClient.setClientType(ClientType.INSTITUTION);
            poClient.setCategory(psCategory);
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
                        poClient.setRequiredPayeee(pbRequired);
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

                    JSONObject addObjAddress;
                    addObjAddress = poClient.addAddress();

                    if ("error".equals((String) addObjAddress.get("result"))) {
                        ShowMessageFX.Information(getStage(), (String) addObjAddress.get("message"), "Computerized Acounting System", MODULE);
                        break;
                    } else {
                        poClient.Address(pnCompany).setClientId(poClient.getModel().getClientId());
                        pnCompany = poClient.getAddressCount() - 1;
                        tblAddress.getSelectionModel().select(pnCompany + 1);

                        addressTab().loadRecordAddress();

                        txtAddress03.requestFocus();
                    }
                    break;
                case "btnDelMobile":
                    break;
                case "btnAddClient":
                    contactTab().addContactPerson();
                    break;
                case "btnAddRole":
                    contactTab().addContactRole();
                    break;
                case "btnAddContact":

                    JSONObject addObj = poClient.addInstiContact();

                    if ("error".equals((String) addObj.get("result"))) {
                        ShowMessageFX.Information(getStage(), (String) addObj.get("message"), "Computerized Acounting System", MODULE);
                        break;
                    } else {

                        poClient.InstiContact(pnContactPerson).setCategoryCode(psCategory);
                        poClient.InstiContact(pnContactPerson).setClientId(poClient.getModel().getClientId());
                        pnContactPerson = poClient.getInstiContactCount() - 1;

                        tblSocMed.getSelectionModel().select(pnContactPerson + 1);

                        contactTab().loadContactPerson();

                        txtContact00.requestFocus();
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

    void company_Clicked(MouseEvent event) {
        pnCompany = tblAddress.getSelectionModel().getSelectedIndex();
        if (pnCompany >= 0) {
            addressTab().getSelectedAddress();
        }
    }

    void contactPerson_Clicked(MouseEvent event) {
        pnContactPerson = tblSocMed.getSelectionModel().getSelectedIndex();
        if (pnContactPerson >= 0) {
            contactTab().getSelectedContactPerson();
        }
    }







    void initFields() {
        applyMask("XXX-XXX-XXX-XXX", txtAddress06);
        txtAddress00.focusedProperty().addListener(addressTab().txtAddress_Focus);
        txtAddress01.focusedProperty().addListener(addressTab().txtAddress_Focus);
        txtAddress02.focusedProperty().addListener(addressTab().txtAddress_Focus);
        txtAddress03.focusedProperty().addListener(addressTab().txtAddress_Focus);
        txtAddress04.focusedProperty().addListener(addressTab().txtAddress_Focus);
        txtAddress05.focusedProperty().addListener(addressTab().txtAddress_Focus);
        txtAddress06.focusedProperty().addListener(addressTab().txtAddress_Focus);

        txtAddress01.setOnKeyPressed(addressTab()::txtAddress_KeyPressed);
        txtAddress02.setOnKeyPressed(addressTab()::txtAddress_KeyPressed);
        txtAddress03.setOnKeyPressed(addressTab()::txtAddress_KeyPressed);
        txtAddress04.setOnKeyPressed(addressTab()::txtAddress_KeyPressed);
        txtAddress05.setOnKeyPressed(addressTab()::txtAddress_KeyPressed);

        txtContact02.focusedProperty().addListener(contactTab().txtContactPerson_Focus);
        txtContact03.focusedProperty().addListener(contactTab().txtContactPerson_Focus);
        txtContact04.focusedProperty().addListener(contactTab().txtContactPerson_Focus);
        txtContact05.focusedProperty().addListener(contactTab().txtContactPerson_Focus);
        txtContact06.focusedProperty().addListener(contactTab().txtContactPerson_Focus);
        txtContact01.focusedProperty().addListener(contactTab().txtContactPerson_Focus);
        txtContact07.focusedProperty().addListener(contactTab().txtContactPerson_Focus);
        txtContact08.focusedProperty().addListener(contactTab().txtContactPerson_Focus);

        txtContact00.setOnKeyPressed(contactTab()::txtContactPerson_KeyPressed);
        txtContact02.setOnKeyPressed(contactTab()::txtContactPerson_KeyPressed);
        txtContact03.setOnKeyPressed(contactTab()::txtContactPerson_KeyPressed);
        txtContact04.setOnKeyPressed(contactTab()::txtContactPerson_KeyPressed);
        txtContact05.setOnKeyPressed(contactTab()::txtContactPerson_KeyPressed);
        txtContact06.setOnKeyPressed(contactTab()::txtContactPerson_KeyPressed);
        txtContact01.setOnKeyPressed(contactTab()::txtContactPerson_KeyPressed);
        txtContact07.setOnKeyPressed(contactTab()::txtContactPerson_KeyPressed);
        txtContact08.setOnKeyPressed(contactTab()::txtContactPerson_KeyPressed);

        btnExit.setOnAction(this::cmdButton_Click);
        btnCancel.setOnAction(this::cmdButton_Click);
        btnSave.setOnAction(this::cmdButton_Click);
        btnAddAddress.setOnAction(this::cmdButton_Click);
        btnAddContact.setOnAction(this::cmdButton_Click);
        btnAddClient.setOnAction(this::cmdButton_Click);
        btnAddRole.setOnAction(this::cmdButton_Click);

        tblAddress.setOnMouseClicked(this::company_Clicked);
        tblSocMed.setOnMouseClicked(this::contactPerson_Clicked);

        addressTab().initCompanyCheckbox();
        contactTab().initContactPersonCheckbox();

        clearfields();
    }

    void clearfields() {
        txtField01.setText("");
        txtField02.setText("");
        txtField03.setText("");

        txtAddress00.setText("");
        txtAddress01.setText("");
        txtAddress02.setText("");
        txtAddress03.setText("");
        txtAddress04.setText("");
        txtAddress05.setText("");
        txtAddress06.setText("");

        cbAddress01.selectedProperty().set(false);
        cbAddress02.selectedProperty().set(false);
        cbAddress08.selectedProperty().set(false);

        txtContact00.setText("");
        txtContact01.setText("");
        txtContact02.setText("");
        txtContact03.setText("");
        txtContact04.setText("");
        txtContact05.setText("");
        txtContact06.setText("");
        txtContact07.setText("");
        txtContact08.setText("");
        cbContact01.selectedProperty().set(false);
        cbContact02.selectedProperty().set(false);
        cbContact00.selectedProperty().set(false);

        pnCompany = 0;
        pnContactPerson = 0;

        addressTab().initCompanyGrid();
        contactTab().initContactPersonGrid();
    }

    void loadRecord() {
        try {

            if (psClientID.isEmpty()) {
                poJSON = poClient.newRecord();
                if (!"success".equals((String) poJSON.get("result"))) {
                    ShowMessageFX.Error(getStage(), (String) poJSON.get("message"), "Warning", MODULE);
                    return;
                }

                anchorAddress.setDisable(false);
                gridAddress.setDisable(false);
                anchorSocMed.setDisable(false);
                gridSocMed.setDisable(false);

//                poClient.getModel().setCompanyName(psClientID);
//                txtField02.setText(psClientID);
//                txtAddress00.setText(psClientID);
                lblClientStatus.setText("***NEW INSTITUTION");
            } else {
                poJSON = poClient.openClientRecord(psClientID);
                if (!"success".equals((String) poJSON.get("result"))) {
                    ShowMessageFX.Error(getStage(), (String) poJSON.get("message"), "Warning", MODULE);
                    return;
                }

                //for update record, add new row to avoid null pointer exception on missing records from old entries -Guillier 2026/03/24
                poJSON = poClient.updateRecord();
                if (!"success".equals((String) poJSON.get("result"))) {
                    ShowMessageFX.Error(getStage(), (String) poJSON.get("message"), "Warning", MODULE);
                    return;
                }
                pnEditMode = poClient.getEditMode();
                boolean lbShow = pnEditMode == EditMode.ADDNEW || pnEditMode == EditMode.UPDATE;//allow to modify contact on update
                anchorSocMed.setDisable(!lbShow);
                gridSocMed.setDisable(!lbShow);

                //allow to modify address on update
                anchorAddress.setDisable(!lbShow);
                gridAddress.setDisable(!lbShow);
                lblClientStatus.setText("***REPEAT INSTITUTION");
            }

            txtField01.setText(poClient.getModel().getClientId());
            txtField02.setText(poClient.getModel().getCompanyName());
            txtAddress00.setText(poClient.getModel().getCompanyName());
            txtAddress06.setText(poClient.getModel().getTaxIdNumber());
            txtField03.setText(""); //todo: put full address here      

            addressTab().loadRecordAddress();
            contactTab().loadContactPerson();

            if (pnEditMode == EditMode.ADDNEW || pnEditMode == EditMode.UPDATE) {
                txtAddress00.requestFocus();
                txtAddress00.selectAll();
            } else {
                btnSave.requestFocus();
            }
        } catch (SQLException | GuanzonException | CloneNotSupportedException e) {
            e.printStackTrace();
            ShowMessageFX.Error(getStage(), e.getMessage(), "Error", MODULE);
            getStage().close();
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
}
