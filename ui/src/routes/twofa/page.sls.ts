type LanguageEntries = {
  [key: string]: {};
};

const languageEntries: LanguageEntries = {
  en: {
    header: "Magic Link",
    subheader: "Secure two factor authentication",
    inputPlaceholder: "Enter your email address or phone number",
    submitButton: "Send Magic Link",
    userLabel: "Email/Phone Number",
    successMessage: "Magic link sent! Please check your inbox.",
    errorMessage: "Failed to send magic link. Please try again.",
    mockVerifyMagicLink: "Verify Magic Link (Mocked)"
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
