const checkLocalLanguageCode = (): string => {
  const storedLang = localStorage.getItem('invrzLanguageCode') ?? '';
  
  if (!storedLang) {
    localStorage.setItem('invrzLanguageCode', 'en');
    return 'en';
  }
  
  return storedLang;
};

export default checkLocalLanguageCode;
