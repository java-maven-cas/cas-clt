package ph.com.guanzongroup.cas.clt.ui;

import java.util.ArrayList;
import java.util.List;
import ph.com.guanzongroup.appdriver.agent.screen.ScreenAction;
import ph.com.guanzongroup.appdriver.agent.screen.ScreenEntry;
import ph.com.guanzongroup.appdriver.agent.screen.ScreenProvider;

/**
 * The client screens cas-app opens, by the integsys menu objects
 * (xxxSysMenuOthers.sObjectNm) of the screens they replace: accounts
 * accreditation (entry, confirmation, history) and the AP client (supplier
 * account) screen. The client entry windows (individual, institution, client
 * role) open from these screens through ClientGUI.
 */
public class ClientScreens implements ScreenProvider {

    private static final String INTEGSYS = "ph.com.guanzongroup.integsys.views.";
    private static final String FXML = "/ph/com/guanzongroup/cas/clt/ui/";

    //the buttons user access can allow or deny; each screen hides the denied ones with
    //ScreenAccess in initialize(). Keep the keys the same in both places.
    private static final ScreenAction NEW = ScreenAction.of("NEW", "New");
    private static final ScreenAction UPDATE = ScreenAction.of("UPDATE", "Update");
    private static final ScreenAction CONFIRM = ScreenAction.of("CONFIRM", "Confirm (accredit)");
    private static final ScreenAction VOID = ScreenAction.of("VOID", "Void");
    private static final ScreenAction ADDCLIENT = ScreenAction.of("ADDCLIENT", "Add a new client");
    private static final ScreenAction ATTACH = ScreenAction.of("ATTACH", "Add / remove attachments");

    @Override
    public String getModule() {
        return "cas-clt";
    }

    @Override
    public List<ScreenEntry> getScreens() {
        List<ScreenEntry> laScreens = new ArrayList<>();
        laScreens.add(ScreenEntry.of(AccountsAccreditation_EntryController.class,
                FXML + "AccountsAccreditation_Entry.fxml", INTEGSYS + "AccountsAccreditation_EntryController")
                .withActions(NEW, UPDATE, ADDCLIENT, ATTACH));
        laScreens.add(ScreenEntry.of(AccountsAccreditation_ConfirmationController.class,
                FXML + "AccountsAccreditation_Confirmation.fxml", INTEGSYS + "AccountsAccreditation_ConfirmationController")
                .withActions(UPDATE, CONFIRM, VOID, ADDCLIENT, ATTACH));
        laScreens.add(ScreenEntry.of(AccountsAccreditation_HistoryController.class,
                FXML + "AccountsAccreditation_History.fxml", INTEGSYS + "AccountsAccreditation_HistoryController"));
        laScreens.add(ScreenEntry.of(AccountsPayablexController.class,
                FXML + "AccountsPayablex.fxml", INTEGSYS + "AccountsPayablexController")
                .withActions(UPDATE, ATTACH));
        return laScreens;
    }
}
