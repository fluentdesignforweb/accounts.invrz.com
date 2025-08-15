import { useEffect, useState } from "react";

import sls from "./page.sls";
import "./page.css";

const Login = () => {

  const handleSubmit = (e: { preventDefault: () => void; }) => {
    e.preventDefault();
    try{
      // handle login logic here
    } catch (err) {
      console.error("Login error:", err);
    }
  }

  const [slsdata, setSlsData] = useState<any>(sls);

  const setLocalizedLanguageTextData = () => {
    // check if langage code is set in localStorage else set en as default
    const invrzAccountsLocalLanguageCode:string = localStorage.getItem('invrzLanguageCode') ? localStorage.getItem('invrzLanguageCode')! : '';
    if (!invrzAccountsLocalLanguageCode || invrzAccountsLocalLanguageCode === null || invrzAccountsLocalLanguageCode === undefined || invrzAccountsLocalLanguageCode === '') {
      localStorage.setItem('invrzLanguageCode', 'en');
    }
    setSlsData(sls.languageCode(invrzAccountsLocalLanguageCode!));
  }

  useEffect(() => {
    setLocalizedLanguageTextData();
  }, []);

  return (
    <>
      {/* Responsive Login Page Using Patterns-UI (https://invrz-patterns.netlify.app/) */}
      <div className="page-view bg-brand">
        <div className="grid-row col-width-15 col-height-10 row-center row-middle">
          <form onSubmit={() => handleSubmit} id="login-form" className="form-container grid-row--vertical col-width-5 col-width-14-sm col-height-6 row-center row-middle border--solid border-body border--thin border--smoother">

            <div className="form-group col-width-8 col-width-12-sm">
              <h1 className="heading--h1 text-align--left">{slsdata.loginheader}</h1>
              <p className="form-label text-align--left">accounts sign on</p>
              <hr className="form-group-seperator border--solid border--thin border--body" />
            </div>
            <div className="form-group col-width-8 col-width-12-sm">
              <input name="username" autoComplete="username" type="text" placeholder="email address/phone number"
                className="form-input col-width-15 border--solid border--thin border-body border--smooth padding--tiny" /><br/>
              <label className="form-label">username</label>
              <br/><br/>
              <input name="password" autoComplete="password" type="text" placeholder="????????" 
                className="form-input col-width-15 border--solid border--thin border-body border--smooth padding--tiny" /><br/>
              <label className="form-label">password</label>
            </div>
            <div className="form-group col-width-8 col-width-12-sm">
              <button className="form-input bg-body col-width-15 border--solid border--thin border-body border--smooth padding--tiny">
                login
              </button>
              <br/>
            </div>
          </form>
        </div>
      </div>
    </>
  )
}

export default Login;
