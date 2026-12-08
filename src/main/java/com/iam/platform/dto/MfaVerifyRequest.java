
package com.iam.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class MfaVerifyRequest {

    @NotBlank(message = "Username бос болмауы керек")
    private String username;

    @NotBlank(message = "MFA коды міндетті")
    @Size(min = 6, max = 8, message = "MFA кодының ұзындығы қате")
    private String code;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
