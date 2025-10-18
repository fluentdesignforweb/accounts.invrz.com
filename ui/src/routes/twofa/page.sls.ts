type LanguageEntries = {
  [key: string]: {};
};

const languageEntries: LanguageEntries = {
  en: {
    header: "Invrz Guard",
    subheader: "Secure two factor authentication",
    inputPlaceholder: "XXXXXX",
    submitButton: "Authenticate via OTP",
    userLabel: "6 Digit OTP received via Email/SMS",
    successMessage: "OTP verified successfully! Redirecting...",
    errorMessage: "OTP is invalid or has expired.",
    mockVerifyMagicLink: "Verify Magic Link (Mocked)",
    openLinkInNewTab: "If you prefer, open the magic link you received via email/sms in a new tab. Or, proceed by verifying the OTP you got in the same email/sms.",
  },
  jp: {
    header: "マジックリンク",
    subheader: "セキュアなログインまたは認証",
    inputPlaceholder: "メールアドレスを入力してください",
    submitButton: "マジックリンクを送信",
    userLabel: "メール",
    successMessage: "マジックリンクを送信しました。メールを確認してください。",
    errorMessage: "マジックリンクの送信に失敗しました。もう一度お試しください。",
  },
};

export default {
  languageCode: (langCode: string) => {
    return languageEntries[langCode] || languageEntries["en"];
  },
};
