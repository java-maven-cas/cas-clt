package ph.com.guanzongroup.cas.clt.validator;

import ph.com.guanzongroup.appdriver.iface.GValidator;

/** The supplier account rules for an industry: the same for all (the nine cas-client copies were identical). */
public final class APClientValidatorFactory {

    private APClientValidatorFactory() {
    }

    /** Always the shared rules (cas-client returned null for an unknown industry code). */
    public static GValidator make(String fsIndustryId) {
        return new APClientValidator();
    }
}
