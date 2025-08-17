type LanguageEntries = {
    [key: string]: {}
};

const languageEntries: LanguageEntries = {
    "en": {
        "header": "Account Dashboard",
        "accountSettings": "Account Settings",
        "security": "Security",
        "setAvatar": "Set Avatar",
        "changeEmail": "Change Email",
        "changePassword": "Change Password",
        "changeDob": "Change Date of Birth",
        "changeName": "Change Name",
        "changePhoneNum": "Change Phone Number",
        "passwordlessLogin": "Password less Login",
        "twoFactorAuth": "Two Factor Authentication",
        "logoutAllDevices": "Logout from all devices",
        "logout": "Logout",
        "rateLimit": "*All of the above can be changed only once a month per user",
        "logsOutOfAllDevices": "**Changing email id or password logs you out of all devices"
    },
};

const slsMeta = {
    "version": "1.0",
    "description": "standardized language support for parent route based on language code",
    "name": "Standardized Language Support",
    "author": "Invrz",
    "usage": "In languageEntries, add new language codes and their corresponding text data. Use the languageCode function to retrieve localized text based on the current language code set in localStorage."
};

export default {
    ...slsMeta,
    languageCode: (langCode: string) => {
        if (languageEntries[langCode]) {
            return languageEntries[langCode];
        } else {
            return languageEntries["en"]; // default to English if language code not found
        }
    }
};