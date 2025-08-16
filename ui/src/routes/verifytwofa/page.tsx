import { useState, useEffect } from "react";
import "./page.css";
import sls from "./page.sls";
import Hooks from "./page.hooks";
import checkLocalLanguageCode from "../../routine/checklocallangaugecode";

const VerifyTwoFa = () => {
  const [slsdata, setSlsData] = useState<any>({});
  const hooks = Hooks(slsdata);

  useEffect(() => {
    const languageCode = checkLocalLanguageCode();
    setSlsData(sls.languageCode(languageCode));
  }, []);

  return (
    <div className="page-view" id="twofa-page">
      <div className="grid-row col-width-15 col-height-10 row-center row-middle">
        <form id="twofa-form" className="form-container grid-row--vertical col-width-5 col-width-14-sm col-height-auto row-center row-middle border--solid border-body border--thin border--smoother">
          <div className="form-group">
            {hooks.status === "verifying" && <p>{slsdata.verifying}</p>}
            {hooks.status === "success" && <p>{slsdata.success}</p>}
            {hooks.status === "error" && <p className="text-error">{slsdata.error}</p>}
          </div>
        </form>
      </div>
    </div>
  );
};

export default VerifyTwoFa;
