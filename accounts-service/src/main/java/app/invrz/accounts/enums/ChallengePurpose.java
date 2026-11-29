package app.invrz.accounts.enums;

public enum ChallengePurpose {
    SIGNUP,
    LOGIN,
    VERIFY_EMAIL,
    VERIFY_PHONE,
    RESET_PASSWORD,
    TENANT_LOGIN,      // SSO tenant login
    UPDATE_EMAIL,      // internal flow example
    UPDATE_PHONE
}
