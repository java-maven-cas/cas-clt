package ph.com.guanzongroup.cas.clt.services;

import org.junit.Test;

public class FactoriesTest {

    @Test(expected = IllegalStateException.class)
    public void modelsNeedTheDriver() {
        new ClientModels(null).ClientMaster();
    }

    @Test(expected = IllegalStateException.class)
    public void controllersNeedTheDriver() throws Exception {
        new ClientControllers(null, null).APClientMaster();
    }
}
