
package com.iam.platform.dto;

public class MfaSetupResponse {

    private String secret;
    private String qrCodeUrl;

    public MfaSetupResponse() {
    }

    public MfaSetupResponse(String secret, String qrCodeUrl) {
        this.secret = secret;
        this.qrCodeUrl = qrCodeUrl;
    }

    public String getSecret() {
        return secret;
    }

    public String getQrCodeUrl() {
        return qrCodeUrl;
    }
}
