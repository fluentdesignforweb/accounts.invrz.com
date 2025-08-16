type LanguageEntries = {
    [key: string]: {}
};

const languageEntries: LanguageEntries = {
  "en": {
    "signupheader": "invrz",
    "signupSubheader": "accounts sign up"
  },
  "jp": {
    "signupheader": "インヴァーズ",
    "signupSubheader": "インヴァーズへのサインアップ"
  }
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