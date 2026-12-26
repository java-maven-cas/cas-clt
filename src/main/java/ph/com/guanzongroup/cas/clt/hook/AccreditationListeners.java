package ph.com.guanzongroup.cas.clt.hook;

import java.util.ArrayList;
import java.util.List;
import java.util.ServiceLoader;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import org.json.simple.JSONObject;

/** Calls every registered ClientAccreditationListener (ServiceLoader). */
public final class AccreditationListeners {

    private AccreditationListeners() {
    }

    /** The registered listeners (tests may pass their own to {@link #notify(List, GRiderCAS, ClientAccreditationListener.AccreditedClient)}). */
    public static List<ClientAccreditationListener> registered() {
        List<ClientAccreditationListener> laListeners = new ArrayList<>();
        for (ClientAccreditationListener loListener : ServiceLoader.load(ClientAccreditationListener.class)) {
            laListeners.add(loListener);
        }
        return laListeners;
    }

    /** Tells each listener in turn; stops at the first error and returns it. No listener: success. */
    @SuppressWarnings("unchecked")
    public static JSONObject notify(List<ClientAccreditationListener> faListeners, GRiderCAS foApp,
            ClientAccreditationListener.AccreditedClient foClient) {
        for (ClientAccreditationListener loListener : faListeners) {
            JSONObject loJSON;
            try {
                loJSON = loListener.onAccredited(foApp, foClient);
            } catch (Exception ex) {
                loJSON = new JSONObject();
                loJSON.put("result", "error");
                loJSON.put("message", loListener.getClass().getSimpleName() + ": " + ex.getMessage());
            }
            if (loJSON == null || !"success".equals(loJSON.get("result"))) {
                if (loJSON == null) {
                    loJSON = new JSONObject();
                    loJSON.put("result", "error");
                    loJSON.put("message", loListener.getClass().getSimpleName() + " gave no result.");
                }
                return loJSON;
            }
        }
        JSONObject loJSON = new JSONObject();
        loJSON.put("result", "success");
        return loJSON;
    }
}
