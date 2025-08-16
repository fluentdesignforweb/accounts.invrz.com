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
      <div className="page-view" id="home-page" data-testid="home-page">
        <div className="grid-row col-width-15 col-height-10 row-center row-middle">
            <h1 className="col-width-15 heading--h1 text-align--center">{slsdata.header}</h1>
            <p className="col-width-15 text-align--center">{slsdata.headertext}<br/><br/></p>
            <button onClick={()=>hooks.logoutUser()}
              className="form-input bg-brand text-brand col-width-1 col-width-5-sm border--solid border--thin border-body border--smooth padding--tiny">
              logout
            </button>
        </div>
      </div>
    </>
  )
}

export default Home;
