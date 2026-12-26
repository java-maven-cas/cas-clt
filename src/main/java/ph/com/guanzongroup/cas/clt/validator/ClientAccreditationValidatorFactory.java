package ph.com.guanzongroup.cas.clt.validator;

import ph.com.guanzongroup.appdriver.iface.GValidator;

/** The accreditation rules for an industry: the same for all (the nine cas-client copies were identical). */
public final class ClientAccreditationValidatorFactory {

    private ClientAccreditationValidatorFactory() {
    }

    /**
     * Always the shared rules; cas-client returned null for an unknown
     * industry code, which failed later with a NullPointerException.
     */
    public static GValidator make(String fsIndustryId) {
        return new ClientAccreditationValidator();
    }
}
