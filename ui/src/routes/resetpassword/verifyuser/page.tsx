import { useEffect, useState } from "react";

import sls from "./page.sls";
import "./page.css";
import Hooks from "./page.hooks";

import checkLocalLanguageCode from "../../../common/checklocallangaugecode";
import checkUserLoggedIn from "../../../common/checkuserloggedin";

const Login = () => {
  const hooks = Hooks();
  const [slsdata, setSlsData] = useState<any>(sls);

  const setLocalizedLanguageTextData = () => {
    const languageCode = checkLocalLanguageCode();
    setSlsData(sls.languageCode(languageCode));
  };

  const handleUserLoggedInStatus = async () => {
    const isLoggedIn = await checkUserLoggedIn();
    if (isLoggedIn) {
      window.location.href = "/";
    }
  };

  useEffect(() => {
    setLocalizedLanguageTextData();
    handleUserLoggedInStatus();
  }, []);

  return (
    <>
      {/* Responsive Login Page Using Patterns-UI (https://invrz-patterns.netlify.app/) */}
      <div className="page-view" id="login-page" data-testid="login-page">
        <div className="grid-row col-width-15 col-height-10 row-center row-middle">
          <form onSubmit={(e) => hooks.handleSubmit(e)} id="login-form" className="form-container grid-row--vertical col-width-5 col-width-14-sm col-height-6 row-center row-middle border--solid border-body border--thin border--smoother">

            <div className="form-group col-width-8 col-width-12-sm">
              <h1 className="heading--h1 text-align--left">{slsdata.loginheader}</h1>
              <p className="form-label text-align--left">accounts sign on</p>
              <hr className="form-group-seperator border--solid border--thin border--body" />
            </div>
            <div className="form-group col-width-8 col-width-12-sm">
              <input onChange={(e) => hooks.setUsername(e.target.value)}
                name="username" autoComplete="username" type="text" placeholder="email address/phone number"
                className="form-input col-width-15 border--solid border--thin border-body border--smooth padding--tiny" /><br/>
              <label className="form-label">username</label>
              <br/><br/>
              <input onChange={(e) => hooks.setPassword(e.target.value)}
                name="password" autoComplete="password" type="password" placeholder="????????" 
                className="form-input col-width-15 border--solid border--thin border-body border--smooth padding--tiny" /><br/>
              <label className="form-label">password</label>
              {
                hooks.failedAttempts > 2 && (
                  <>
                    <br />
                    <a className="form-label text-align--left text--no-decoration text-url"
                      href="/forgot-password">forgot password? reset here.
                    </a>
                  </>
                )
              }
            </div>
            <div className="form-group col-width-8 col-width-12-sm">
              <button id="loginformbutton" className="form-input bg-brand text-brand col-width-15 border--solid border--thin border-body border--smooth padding--tiny">
                login
              </button>
              <br/>
              <a className="form-label text-align--left text--no-decoration text-url"
               href="/signup">don't have an account? sign up now.
              </a>
            </div>
          </form>
        </div>
      </div>
    </>
  )
}

export default Login;
