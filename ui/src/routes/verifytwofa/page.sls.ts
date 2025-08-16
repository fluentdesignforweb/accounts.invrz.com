type LanguageEntries = {
  [key: string]: {};
};

const languageEntries: LanguageEntries = {
  en: {
    verifying: "Verifying magic link...",
    success: "Login verified successfully! Redirecting...",
    error: "Magic link is invalid or expired.",
  },
  jp: {
    verifying: "マジックリンクを確認中...",
    success: "ログインが確認されました！リダイレクト中...",
    error: "マジックリンクが無効または期限切れです。",
  },
};

export default {
  languageCode: (langCode: string) => {
    return languageEntries[langCode] || languageEntries["en"];
  },
};
