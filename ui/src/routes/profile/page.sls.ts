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
        "changeBasicSettings": "Change Basic Info",
        "saveBasicSettings": "Save Basic Info",
        "passwordlessLogin": "Passwordless",
        "twoFactorAuth": "TwoFA",
        "logoutAllDevices": "Logout from all devices",
        "logout": "Logout",
        "rateLimit": "*All of the above can be changed only once a month per user",
        "logsOutOfAllDevices": "**Always log out of all devices after changing phone number or password",
        "howtochangewindowtitle": "How to Change Basic Settings",
        "howtochangewindowavatardesc": "To change your avatar, click on your avatar and select a new image.",
        "howtochangewindownamedesc": "To change your name, age or login mode tap/click on the field to open editor set new value.",
        "howtochangewindowfinalizechangesdesc": "After making changes, click on 'Save Basic Info' to apply the updates.",
        "changenamewindowtitle": "Change Name",
        "changenamewindowdesc": "Set your new name above and click 'Update' to update your name.",
        "changeagewindowtitle": "Change Age",
        "changeagewindowdesc": "Set your new age above and click 'Update' to update your name.",
        "changeloginmodewindowtitle": "Change Login Mode",
        "changeloginmodewindowdesc": "Toggle your login mode above and click 'Update' to update your login mode.",
        "saveName": "Update",
        "connectedapps": "Connected Apps"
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