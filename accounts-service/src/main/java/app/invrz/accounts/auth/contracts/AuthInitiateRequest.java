package app.invrz.accounts.auth.contracts;

import app.invrz.accounts.enums.AuthMethod;
import app.invrz.accounts.enums.ChallengePurpose;

public class AuthInitiateRequest {
    private String identifier; // email OR phone

    private AuthMethod authMethod; // optional (user choice)
    private ChallengePurpose purpose; // important for later

    private String clientId; // for SSO (important later)
    private String redirectUri;

    // Getters and Setters

    public String getIdentifier() { return identifier; }
    public void setIdentifier(String identifier) { this.identifier = identifier; }

    public AuthMethod getAuthMethod() { return authMethod; }
    public void setAuthMethod(AuthMethod authMethod) { this.authMethod = authMethod; }

    public ChallengePurpose getChallengePurpose() { return purpose; }
    public void setPurpose(ChallengePurpose purpose) { this.purpose = purpose; }

    public String getClientId() { return clientId; }
    public void setClientId(String clientId) { this.clientId = clientId; }

    public String getRedirectUri() { return redirectUri; }
    public void setRedirectUri(String redirectUri) { this.redirectUri = redirectUri; }

}
