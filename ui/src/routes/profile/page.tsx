import { useEffect, useState } from "react";

import sls from "./page.sls";
import "./page.css";
import Hooks from "./page.hooks";

import checkLocalLanguageCode from "../../common/checklocallangaugecode";
import checkedUserLoggedIn from "../../common/checkuserloggedin";

const verifiedUserSvg = (
  <svg style={{ width: "20px", marginBottom: "-4px" }} xmlns="http://www.w3.org/2000/svg" viewBox="0 0 640 640"><path fill="#21d1e8" d="M320 576C178.6 576 64 461.4 64 320C64 178.6 178.6 64 320 64C461.4 64 576 178.6 576 320C576 461.4 461.4 576 320 576zM438 209.7C427.3 201.9 412.3 204.3 404.5 215L285.1 379.2L233 327.1C223.6 317.7 208.4 317.7 199.1 327.1C189.8 336.5 189.7 351.7 199.1 361L271.1 433C276.1 438 282.9 440.5 289.9 440C296.9 439.5 303.3 435.9 307.4 430.2L443.3 243.2C451.1 232.5 448.7 217.5 438 209.7z" /></svg>
);
const unverifiedUserSvg = (
  <svg style={{ width: "20px", marginBottom: "-4px" }} xmlns="http://www.w3.org/2000/svg" viewBox="0 0 640 640"><path fill="#ff9900" d="M320 576C461.4 576 576 461.4 576 320C576 178.6 461.4 64 320 64C178.6 64 64 178.6 64 320C64 461.4 178.6 576 320 576zM231 231C240.4 221.6 255.6 221.6 264.9 231L319.9 286L374.9 231C384.3 221.6 399.5 221.6 408.8 231C418.1 240.4 418.2 255.6 408.8 264.9L353.8 319.9L408.8 374.9C418.2 384.3 418.2 399.5 408.8 408.8C399.4 418.1 384.2 418.2 374.9 408.8L319.9 353.8L264.9 408.8C255.5 418.2 240.3 418.2 231 408.8C221.7 399.4 221.6 384.2 231 374.9L286 319.9L231 264.9C221.6 255.5 221.6 240.3 231 231z" /></svg>
);

const toggleWindow = (id: string) => {
  const windowstyle = document.getElementById(id);
  if (windowstyle) {
    if (windowstyle.style.display == "block") {
      windowstyle.style.display = "none";
    }
    else {
      windowstyle.style.display = "block";
    }
  }
}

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
        {/* <div className="grid-row col-width-15 col-height-1 padding--medium">
          <div className="col-width-12">
            <p className="text--regular">{slsdata.header}</p>
          </div>
          <div className="col-width-3 text-align--right">
            <img
              src={hooks.avatarUrl || '/default-avatar.png'}
              alt="av"
              // onClick={hooks.handleAvatarChange}
              className="border--circular border--solid border--medium border-brand cursor--pointer"
              style={{ width: '36px', height: '36px', objectFit: 'cover' }}
            />
          </div>
        </div> */}

        <div className="grid-row col-width-15 col-height-10 row-center">
          <div className="col-width-10 col-width-12-md col-width-15-sm">

            <div className="grid-row col-width-15 row-center">

              <div className="grid-row col-width-15 margin--tiny">
                <h2 className="heading--h2 text-body margin--tiny col-width-12">
                  <span className="text--bold" onClick={hooks.goBack}>{"< "}</span>
                  {slsdata.accountSettings}
                </h2>
              </div>

              <div className="grid-row col-height-1 col-width-15"><br /><span style={{ color: "transparent" }}>.</span></div>
              <div className="grid-row row-center col-width-15">
                <img
                  src={hooks.avatarUrl || '/vite.svg'}
                  alt="av"
                  onClick={hooks.handleAvatarChange}
                  className="border--circular border--solid border--medium border-transparent cursor--pointer col-width-5"
                  style={{ objectFit: 'cover' }}
                />
              </div>

              <div id="grid-row row-center col-width-15 user-profile-view-area">
                <div className="form-row grid-row--vertical col-width-15 margin--tiny text-align--center">
                  <p className="text--regular text--bold">
                    {hooks.email}
                    {hooks.isVerified ? verifiedUserSvg : unverifiedUserSvg}
                  </p>
                  <p className="text--regular text--bold">
                    <span onClick={() => toggleWindow("changenamewindowviewid")}>{hooks.name}</span>
                  </p>
                  <p className="text--regular text--bold">
                    <span onClick={() => toggleWindow("changephonewindowviewid")}>
                      {hooks.phoneNum + " "}
                      {hooks.isPhoneVerified ? verifiedUserSvg : unverifiedUserSvg}
                    </span>
                  </p>
                  <p className="text--regular text--bold">
                    <span onClick={() => toggleWindow("changeagewindowviewid")}>{hooks.age}</span>, 
                    <span onClick={() => toggleWindow("changeloginmodewindowviewid")}>{hooks.isPasswordLess ? slsdata.passwordlessLogin : slsdata.twoFactorAuth}</span>
                  </p>
                </div>
              </div>

              <div className="grid-row--vertical col-width-15 row-center"><br />
                <hr className="col-width-13" />
                <span className="text--large" style={{ color: "transparent" }}>.</span>
              </div>

              <div className="grid-row col-width-15 row-center user-profile-edit-area">
                <div className="form-row grid-row--vertical col-width-13">
                  <a href="#" onClick={(hooks.respData != hooks.currData) ? hooks.handleBasicSettingsChange : () => toggleWindow("howtochangewindowviewid")}
                    className="form-input bg-body text-brand text--no-decoration text-align--left border--solid border--medium border-gray border--smoother padding--tiny grid-row col-width-15 margin-bottom--tiny">
                    <span className="col-width-14">{(hooks.respData != hooks.currData) ? slsdata.saveBasicSettings : slsdata.changeBasicSettings}</span>
                    <span style={{ marginTop: "-3px" }} className="text-body text-align--right"> {">"}</span>
                  </a>

                  <a href="/passwordless-login/reset-password"
                    className="form-input bg-body text-brand text--no-decoration text-align--left border--solid border--medium border-gray border--smoother padding--tiny grid-row col-width-15 margin-bottom--tiny">
                    <span className="col-width-14">{slsdata.changePassword}</span>
                    <span style={{ marginTop: "-3px" }} className="text-body text-align--right"> {">"}</span>
                  </a>

                  <a href="#"
                    className="form-input bg-body text-brand text--no-decoration text-align--left border--solid border--medium border-gray border--smoother padding--tiny grid-row col-width-15 margin-bottom--tiny">
                    <span className="col-width-14">{slsdata.connectedapps}</span>
                    <span style={{ marginTop: "-3px" }} className="text-body text-align--right"> {">"}</span>
                  </a>

                  <a href="#" onClick={hooks.logoutUser}
                    className="form-input bg-body text-brand text--no-decoration text-align--left border--solid border--thin border-error border--smoother padding--tiny grid-row col-width-15 margin-bottom--tiny">
                    <span className="col-width-14">{slsdata.logout}</span>
                    <span style={{ marginTop: "-3px" }} className="text-body text-align--right"> {">"}</span>
                  </a>

                  <a href="#" onClick={hooks.handleLogoutAllDevices}
                    className="form-input bg-body text-brand text--no-decoration text-align--left border--solid border--thin border-error border--smoother padding--tiny grid-row col-width-15 margin-bottom--tiny">
                    <span className="col-width-14">{slsdata.logoutAllDevices}</span>
                    <span style={{ marginTop: "-3px" }} className="text-body text-align--right"> {">"}</span>
                  </a>

                  <p className="text-body text--small text--bold margin--tiny">
                    {slsdata.rateLimit}<br />
                    {slsdata.logsOutOfAllDevices}
                  </p>
                </div>
              </div>

            </div>
            <div className="grid-row col-width-15 row-center windows-view-area">

              <div className="window-view padding--small row-middle" id="howtochangewindowviewid" style={{ display: "none" }}>
                <div className="window-title bg-muted-light text-muted">
                  <span className="window-title-text">{slsdata.howtochangewindowtitle}</span>
                  <button className="window-title-action bg-error border--none border--smooth" onClick={() => toggleWindow("howtochangewindowviewid")}>&nbsp;&nbsp; X &nbsp;&nbsp;</button>
                </div>
                <div className="window-content bg-body-dark text-body small-window">
                  <div className="content-view padding--small row-middle">
                    <p>{slsdata.howtochangewindowavatardesc}</p><br />
                    <p>{slsdata.howtochangewindownamedesc}</p><br />
                    <p>{slsdata.howtochangewindowfinalizechangesdesc}</p><br />
                  </div>
                </div>
              </div>

              <div className="window-view padding--small row-middle" id="changenamewindowviewid" style={{ display: "none" }}>
                <div className="window-title bg-muted-light text-muted">
                  <span className="window-title-text">{slsdata.changenamewindowtitle}</span>
                  <button className="window-title-action bg-error border--none border--smooth" onClick={() => toggleWindow("changenamewindowviewid")}>&nbsp;&nbsp; X &nbsp;&nbsp;</button>
                </div>
                <div className="window-content bg-body-dark text-body small-window">
                  <div className="content-view padding--small row-middle">
                    <input
                      name="Name"
                      type="text"
                      placeholder="Name"
                      value={hooks.name}
                      onChange={(e) => { hooks.handleNameChange(e.target.value) }}
                      className="form-input text-body border--solid border--medium border-transparent border--smooth padding--tiny col-width-15 bg-body"
                    /><br /><br />
                    <button onClick={() => toggleWindow("changenamewindowviewid")}
                      className="form-input bg-brand text-brand border--solid border--thin border-body border--smooth padding--tiny col-width-15">
                      {slsdata.saveName}
                    </button><br /><br />
                    {/* <p className="text-align--center">{slsdata.changenamewindowdesc}</p> */}
                  </div>
                </div>
              </div>

              <div className="window-view padding--small row-middle" id="changeagewindowviewid" style={{ display: "none" }}>
                <div className="window-title bg-muted-light text-muted">
                  <span className="window-title-text">{slsdata.changeagewindowtitle}</span>
                  <button className="window-title-action bg-error border--none border--smooth" onClick={() => toggleWindow("changeagewindowviewid")}>&nbsp;&nbsp; X &nbsp;&nbsp;</button>
                </div>
                <div className="window-content bg-body-dark text-body small-window">
                  <div className="content-view padding--small row-middle">
                    <input
                      name="Age"
                      type="text"
                      placeholder="Age"
                      value={hooks.age}
                      onChange={(e) => { hooks.handleAgeChange(e.target.value) }}
                      className="form-input text-body border--solid border--medium border-transparent border--smooth padding--tiny col-width-15 bg-body"
                    /><br /><br />
                    <button onClick={() => toggleWindow("changeagewindowviewid")}
                      className="form-input bg-brand text-brand border--solid border--thin border-body border--smooth padding--tiny col-width-15">
                      {slsdata.saveName}
                    </button><br /><br />
                    {/* <p className="text-align--center">{slsdata.changenamewindowdesc}</p> */}
                  </div>
                </div>
              </div>

              <div className="window-view padding--small row-middle" id="changephonewindowviewid" style={{ display: "none" }}>
                <div className="window-title bg-muted-light text-muted">
                  <span className="window-title-text">{slsdata.changephonewindowtitle}</span>
                  <button className="window-title-action bg-error border--none border--smooth" onClick={() => toggleWindow("changephonewindowviewid")}>&nbsp;&nbsp; X &nbsp;&nbsp;</button>
                </div>
                <div className="window-content bg-body-dark text-body small-window">
                  <div className="content-view padding--small row-middle">
                    <input
                      name="Phone"
                      type="number"
                      max={9999999999}
                      placeholder="Phone Number"
                      value={hooks.newPhone}
                      onChange={(e) => { hooks.handlePhoneNumChange(e.target.value) }}
                      className="form-input text-body border--solid border--medium border-transparent border--smooth padding--tiny col-width-15 bg-body"
                    /><br /><br />
                    <button onClick={hooks.verifyNewPhoneNumber} id="phonenumberupdatebutton" 
                      className="form-input bg-brand text-brand border--solid border--thin border-body border--smooth padding--tiny col-width-15">
                      {slsdata.saveName}
                    </button><br /><br />
                    {/* <p className="text-align--center">{slsdata.changenamewindowdesc}</p> */}
                  </div>
                </div>
              </div>

              <div className="window-view padding--small row-middle" id="changeloginmodewindowviewid" style={{ display: "none" }}>
                <div className="window-title bg-muted-light text-muted">
                  <span className="window-title-text">{slsdata.changeagewindowtitle}</span>
                  <button className="window-title-action bg-error border--none border--smooth" onClick={() => toggleWindow("changeloginmodewindowviewid")}>&nbsp;&nbsp; X &nbsp;&nbsp;</button>
                </div>
                <div className="window-content bg-body-dark text-body small-window">
                  <div className="content-view padding--small row-middle">

                    <div className="col-width-12 col-width-12-sm padding--tiny">
                      <label className="text-body">
                        Login mode {hooks.isPasswordLess ? slsdata.passwordlessLogin : slsdata.twoFactorAuth}
                      </label>
                    </div>
                    <div className="col-width-3 col-width-12-sm padding--tiny">
                      <div className="switch">
                        <input
                          type="checkbox"
                          checked={hooks.isPasswordLess}
                          onChange={(e) => { hooks.handleAuthMethodToggle(e.target.checked) }}
                        />
                        <span className="slider"></span>
                      </div>
                    </div>
                    <br /><br />
                    <button onClick={() => toggleWindow("changeloginmodewindowviewid")}
                      className="form-input bg-brand text-brand border--solid border--thin border-body border--smooth padding--tiny col-width-15">
                      {slsdata.saveName}
                    </button><br /><br />
                    {/* <p className="text-align--center">{slsdata.changeloginmodewindowdesc}</p> */}
                  </div>
                </div>
              </div>

            </div>
          </div>
        </div>
      </div>
    </>
  )
}

export default Home;
