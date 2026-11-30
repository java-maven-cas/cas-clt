package ph.com.guanzongroup.cas.clt.hook;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.json.simple.JSONObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class AccreditationListenersTest {

    private static final ClientAccreditationListener.AccreditedClient CLIENT = new ClientAccreditationListener.AccreditedClient(
            "C001", "Acme Supplies", Arrays.asList(new ClientAccreditationListener.PayeeContact("P001", "Juan Cruz")));

    @SuppressWarnings("unchecked")
    private static JSONObject result(String result, String message) {
        JSONObject json = new JSONObject();
        json.put("result", result);
        if (message != null) {
            json.put("message", message);
        }
        return json;
    }

    @Test
    public void noListenerIsFine() {
        //cas-clt works without cas-fund: no payee rows, accreditation still closes
        assertEquals("success", AccreditationListeners.notify(Collections.emptyList(), null, CLIENT).get("result"));
        assertTrue(AccreditationListeners.registered().isEmpty());
    }

    @Test
    public void everyListenerIsToldInOrder() {
        List<String> told = new ArrayList<>();
        ClientAccreditationListener first = (app, client) -> {
            told.add("first:" + client.getClientId() + ":" + client.getPayeeContacts().get(0).getName());
            return result("success", null);
        };
        ClientAccreditationListener second = (app, client) -> {
            told.add("second");
            return result("success", null);
        };
        assertEquals("success", AccreditationListeners.notify(Arrays.asList(first, second), null, CLIENT).get("result"));
        assertEquals(Arrays.asList("first:C001:Juan Cruz", "second"), told);
    }

    @Test
    public void anErrorStopsAndIsReturned() {
        List<String> told = new ArrayList<>();
        ClientAccreditationListener failing = (app, client) -> result("error", "Payee exists.");
        ClientAccreditationListener after = (app, client) -> {
            told.add("after");
            return result("success", null);
        };
        assertEquals("Payee exists.", AccreditationListeners.notify(Arrays.asList(failing, after), null, CLIENT).get("message"));
        assertTrue(told.isEmpty());
    }

    @Test
    public void exceptionsAndNoResultAreErrors() {
        ClientAccreditationListener throwing = (app, client) -> {
            throw new IllegalStateException("database down");
        };
        assertTrue(((String) AccreditationListeners.notify(Arrays.asList(throwing), null, CLIENT).get("message")).endsWith("database down"));
        ClientAccreditationListener silent = (app, client) -> null;
        assertEquals("error", AccreditationListeners.notify(Arrays.asList(silent), null, CLIENT).get("result"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void payeeListCannotBeChanged() {
        CLIENT.getPayeeContacts().clear();
    }
}
