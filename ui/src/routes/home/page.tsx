import { useEffect, useState } from "react";

import sls from "./page.sls";
import "./page.css";
import Hooks from "./page.hooks";

import checkLocalLanguageCode from "../../routine/checklocallangaugecode";
import checkedUserLoggedIn from "../../routine/checkuserloggedin";

const Home = () => {
  const hooks = Hooks();
  const [slsdata, setSlsData] = useState<any>(sls);

  const setLocalizedLanguageTextData = () => {
    const languageCode = checkLocalLanguageCode();
    setSlsData(sls.languageCode(languageCode));
  };

  const handleUserLoggedInStatus = async () => {
    const isLoggedIn = await checkedUserLoggedIn();
    if (!isLoggedIn) {
      window.location.href = "/login";
    }
  };

  useEffect(() => {
    setLocalizedLanguageTextData();
    handleUserLoggedInStatus();
  }, []);

  return (
    <>
      <div className="page-view bg-body text-body" id="home-page" data-testid="home-page">
        {/* Header Bar */}
        <div className="grid-row col-width-15 col-height-1 padding--medium">
          <div className="col-width-12">
            <p className="text--regular">{slsdata.header}</p>
          </div>
          <div className="col-width-3 text-align--right">
            <img
              src={hooks.avatarUrl || '/default-avatar.png'}
              alt="av"
              onClick={hooks.handleAvatarChange}
              className="border--circular border--solid border--medium border-brand cursor--pointer"
              style={{ width: '36px', height: '36px', objectFit: 'cover' }}
            />
          </div>
        </div>

        <div className="grid-row col-width-15 col-height-9 row-left padding--medium">
          <div className="col-width-8 col-width-12-md col-width-15-sm">

            <div className="grid-row col-width-15">
              <div className="col-width-15">
                <h2 className="heading--h2 text-body margin--tiny">{slsdata.accountSettings}</h2>

                <input
                  type="text"
                  placeholder="Name"
                  value={hooks.name}
                  onChange={(e) => {hooks.setName(e.target.value)}}
                  className="form-input border--solid border--thin border-body border--smooth padding--tiny margin--tiny col-width-10 col-width-12-sm"
                />
                <button onClick={hooks.handlePasswordChange}
                  className="form-input bg-brand text-brand border--solid border--thin border-body border--smooth padding--tiny margin--tiny col-width-4 col-width-12-sm">
                  {slsdata.changeName}
                </button>
                
                <input
                  type="email"
                  placeholder="New Email Address"
                  value={hooks.newEmail}
                  onChange={(e) => {hooks.setNewEmail(e.target.value)}}
                  className="form-input border--solid border--thin border-body border--smooth padding--tiny margin--tiny col-width-10 col-width-12-sm"
                />
                <button onClick={hooks.handleEmailChange}
                  className="form-input bg-brand text-brand border--solid border--thin border-body border--smooth padding--tiny margin--tiny col-width-4 col-width-12-sm">
                  {slsdata.changeEmail}
                </button>

                <input
                  type="password"
                  placeholder="New Password"
                  value={hooks.newPassword}
                  onChange={(e) => {hooks.setNewPassword(e.target.value)}}
                  className="form-input border--solid border--thin border-body border--smooth padding--tiny margin--tiny col-width-10 col-width-12-sm"
                />
                <button onClick={hooks.handlePasswordChange}
                  className="form-input bg-brand text-brand border--solid border--thin border-body border--smooth padding--tiny margin--tiny col-width-4 col-width-12-sm">
                  {slsdata.changePassword}
                </button>

                <input
                  type="text"
                  placeholder="Phone Number"
                  value={hooks.phoneNum}
                  onChange={(e) => {hooks.setPhoneNum(e.target.value)}}
                  className="form-input border--solid border--thin border-body border--smooth padding--tiny margin--tiny col-width-10 col-width-12-sm"
                />
                <button onClick={hooks.handlePasswordChange}
                  className="form-input bg-brand text-brand border--solid border--thin border-body border--smooth padding--tiny margin--tiny col-width-4 col-width-12-sm">
                  {slsdata.changePhoneNum}
                </button>

                <input
                  type="date"
                  placeholder="Date Of Birth"
                  value={hooks.dob}
                  onChange={(e) => {hooks.setDob(e.target.value)}}
                  className="form-input border--solid border--thin border-body border--smooth padding--tiny margin--tiny col-width-10 col-width-12-sm"
                />
                <button onClick={hooks.saveDateOfBirth}
                  className="form-input bg-brand text-brand border--solid border--thin border-body border--smooth padding--tiny margin--tiny col-width-4 col-width-12-sm">
                  {slsdata.changeDob}
                </button>

                <p className="text-body text--small text--bold margin--tiny">
                  {slsdata.rateLimit}<br/>
                  {slsdata.logsOutOfAllDevices}
                </p>

              </div>

              <div className="grid-row col-width-15">
                <h2 className="heading--h2 text-body margin--tiny col-width-15">{slsdata.security}</h2>
                <div className="col-width-12 col-width-12-sm padding--tiny">
                  <label className="text-body">
                    Login mode -<span className="col-width-0-ld col-width-0-sq"><br/></span> {hooks.isPasswordLess ? slsdata.passwordlessLogin : slsdata.twoFactorAuth}
                  </label>
                </div>

                <div className="col-width-3 col-width-12-sm padding--tiny">
                  <div className="switch">
                    <input
                      type="checkbox"
                      checked={hooks.isPasswordLess}
                      onChange={(e)=> {hooks.handleAuthMethodToggle(e.target.checked)}}
                    />
                    <span className="slider"></span>
                  </div>
                </div>

                <button onClick={hooks.logoutUser}
                  className="form-input bg-error-light text-error border--solid border--thin border-body border--smooth padding--tiny col-width-7 margin--tiny col-width-12-sm">
                  {slsdata.logout}
                </button>
                <button onClick={hooks.handleLogoutAllDevices}
                  className="form-input bg-error-dark text-error border--solid border--thin border-body border--smooth padding--tiny col-width-7 margin--tiny col-width-12-sm">
                  {slsdata.logoutAllDevices}
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </>
  )
}

export default Home;
