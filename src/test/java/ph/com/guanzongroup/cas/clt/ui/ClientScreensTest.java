package ph.com.guanzongroup.cas.clt.ui;

import java.util.ServiceLoader;
import ph.com.guanzongroup.appdriver.agent.screen.ScreenEntry;
import ph.com.guanzongroup.appdriver.agent.screen.ScreenProvider;
import org.junit.Test;

import static org.junit.Assert.*;

public class ClientScreensTest {

    @Test
    public void providerIsRegistered() {
        boolean found = false;
        for (ScreenProvider provider : ServiceLoader.load(ScreenProvider.class)) {
            found |= provider instanceof ClientScreens;
        }
        assertTrue(found);
    }

    @Test
    public void everyScreenHasItsFxml() {
        ClientScreens screens = new ClientScreens();
        assertEquals("cas-clt", screens.getModule());
        assertEquals(4, screens.getScreens().size());
        for (ScreenEntry entry : screens.getScreens()) {
            assertNotNull(entry.getFxml(), ClientScreens.class.getResource(entry.getFxml()));
            assertTrue(entry.getKeys().get(entry.getKeys().size() - 1).startsWith("ph.com.guanzongroup.integsys.views."));
        }
    }

    @Test
    public void clientWindowsArePackaged() {
        for (String fxml : new String[]{"IndividualNew", "InstitutionNew", "ClientRole"}) {
            assertNotNull(fxml, ClientGUI.class.getResource("/ph/com/guanzongroup/cas/clt/ui/" + fxml + ".fxml"));
        }
        assertNotNull(ClientGUI.class.getResource("/ph/com/guanzongroup/cas/clt/css/StyleSheet.css"));
    }

    @Test
    public void actionsMatchWhatTheScreensHide() throws Exception {
        //the keys declared for user access are the ones each screen passes to ScreenAccess
        java.io.File loDir = new java.io.File(System.getProperty("clt.src", "src/main/java"), "ph/com/guanzongroup/cas/clt/ui");
        org.junit.Assume.assumeTrue("sources not found from " + new java.io.File(".").getAbsolutePath(), loDir.isDirectory());
        for (ScreenEntry entry : new ClientScreens().getScreens()) {
            String lsSource = new String(java.nio.file.Files.readAllBytes(
                    new java.io.File(loDir, entry.getControllerClass().getSimpleName() + ".java").toPath()), "UTF-8");
            java.util.Set<String> laDeclared = new java.util.TreeSet<>();
            for (ph.com.guanzongroup.appdriver.agent.screen.ScreenAction action : entry.getActions()) {
                laDeclared.add(action.getKey());
            }
            java.util.Set<String> laUsed = new java.util.TreeSet<>();
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\.action\\(\"([A-Z]+)\"").matcher(lsSource);
            while (m.find()) {
                laUsed.add(m.group(1));
            }
            assertEquals(entry.getControllerClass().getSimpleName(), laDeclared, laUsed);
        }
    }
}
