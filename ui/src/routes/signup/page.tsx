import { useEffect, useState } from "react";

import sls from "./page.sls";
import "./page.css";
import Hooks from "./page.hooks"; // new hooks file for signup

import checkLocalLanguageCode from "../../routine/checklocallangaugecode";
import checkUserLoggedIn from "../../routine/checkuserloggedin";

const Signup = () => {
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
    <div className="page-view" id="signup-page" data-testid="signup-page">
      <div className="grid-row col-width-15 col-height-10 row-center row-middle">
        <form onSubmit={(e) => hooks.handleSubmit(e)} id="signup-form" className="form-container grid-row--vertical col-width-5 col-width-14-sm col-height-auto row-center row-middle border--solid border-body border--thin border--smoother">

          <div className="form-group col-width-8 col-width-12-sm">
            <h1 className="heading--h1 text-align--left">{slsdata.signupheader || "Sign up for Invrz"}</h1>
            <p className="form-label text-align--left">{slsdata.signupSubheader || "Create your account"}</p>
            <hr className="form-group-seperator border--solid border--thin border--body" />
          </div>

          {/* Name */}
          <div className="form-group col-width-8 col-width-12-sm">
            <input type="text" required placeholder="your full name" onChange={(e) => hooks.setName(e.target.value)} className="form-input col-width-15 border--solid border--thin border-body border--smooth padding--tiny" />
            <label className="form-label">Name</label>
          </div>

          {/* Email */}
          <div className="form-group col-width-8 col-width-12-sm">
            <input type="email" required placeholder="your email address" onChange={(e) => hooks.setEmail(e.target.value)} className="form-input col-width-15 border--solid border--thin border-body border--smooth padding--tiny" />
            <label className="form-label">Email</label>
          </div>

          {/* Phone */}
          <div className="form-group col-width-8 col-width-12-sm">
            <input type="tel" placeholder="10 digit phone number" pattern="^[0-9]{10,15}$" onChange={(e) => hooks.setPhone(e.target.value)} className="form-input col-width-15 border--solid border--thin border-body border--smooth padding--tiny" />
            <label className="form-label">Phone</label>
          </div>

          {/* Password */}
          <div className="form-group col-width-8 col-width-12-sm">
            <input type="password" required placeholder="some safe password or passphrase" minLength={8} onChange={(e) => hooks.setPassword(e.target.value)} className="form-input col-width-15 border--solid border--thin border-body border--smooth padding--tiny" />
            <label className="form-label">Password</label>
          </div>

          {/* Confirm Password */}
          <div className="form-group col-width-8 col-width-12-sm">
            <input type="password" required placeholder="repeat password" onChange={(e) => hooks.setConfirmPassword(e.target.value)} className="form-input col-width-15 border--solid border--thin border-body border--smooth padding--tiny" />
            <label className="form-label">Confirm Password</label>
          </div>

          {/* Age */}
          <div className="form-group col-width-8 col-width-12-sm">
            <input type="number" required min={13} placeholder="you need to be over 13 to signup" onChange={(e) => hooks.setAge(e.target.value)} className="form-input col-width-15 border--solid border--thin border-body border--smooth padding--tiny" />
            <label className="form-label">Age</label>
          </div>

          {/* Terms and Conditions */}
          <div className="form-group col-width-8 col-width-12-sm">
            <input
              type="checkbox"
              id="terms-checkbox"
              required
              onChange={(e) => hooks.setAgreedToTerms(e.target.checked)}
              className="margin--right--tiny"
            />
            <label htmlFor="terms-checkbox" className="form-label">
              I agree to the{" "}
              <a
                href="/users/signup/terms"
                target="_blank"
                rel="noopener noreferrer"
                onClick={(e) => {
                  e.preventDefault();
                  window.open("/users/signup/terms", "termsPopup", "width=600,height=600");
                }}
                className="text-url text--no-decoration"
              >
                Terms and Conditions
              </a>
            </label>
          </div>


          <div className="form-group col-width-8 col-width-12-sm">
            <button className="form-input bg-brand text-brand col-width-15 border--solid border--thin border-body border--smooth padding--tiny">
              Sign Up
            </button>
            <br/>
            <a className="form-label text-align--left text--no-decoration text-url"
              href="/login">already have an account? log in now.
            </a>
          </div>
        </form>
      </div>
    </div>
  );
};

export default Signup;
