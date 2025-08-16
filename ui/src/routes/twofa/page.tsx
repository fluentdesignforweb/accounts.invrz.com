import { useEffect, useState } from "react";
import sls from "./page.sls";
import Hooks from "./page.hooks";
import checkLocalLanguageCode from "../../routine/checklocallangaugecode";
import "./page.css";

const TwoFa = () => {
  const [slsdata, setSlsData] = useState<any>({});
  
  useEffect(() => {
    const lang = checkLocalLanguageCode();
    setSlsData(sls.languageCode(lang));
  }, []);

  const hooks = Hooks(slsdata);

  return (
    <div className="page-view" id="twofa-page">
      <div className="grid-row col-width-15 col-height-10 row-center row-middle">
        <form onSubmit={hooks.handleSubmit} id="twofa-form" className="form-container grid-row--vertical col-width-5 col-width-14-sm col-height-auto row-center row-middle border--solid border-body border--thin border--smoother">
          <div className="form-group col-width-8 col-width-12-sm">
            <h1 className="heading--h1">{slsdata.header}</h1>
            <p>{slsdata.subheader}</p>
          </div>
          <div className="form-group col-width-8 col-width-12-sm">
            <input
              type="email"
              value={hooks.email}
              onChange={(e) => hooks.setEmail(e.target.value)}
              placeholder={slsdata.inputPlaceholder}
              className="form-input col-width-15 border--solid border--thin border-body border--smooth padding--tiny"
              required
            />
            <label className="form-label">{slsdata.emailLabel}</label>
          </div>
          <div className="form-group col-width-8 col-width-12-sm">
            <button className="form-input bg-brand text-brand col-width-15 border--solid border--thin border-body border--smooth padding--tiny">
              {slsdata.submitButton}
            </button>
            {hooks.statusMessage && (
              <div
                className={`twofa-status ${
                  hooks.error ? "error" : "success"
                }`}
              >
                {hooks.statusMessage}
              </div>
            )}
          </div>
        </form>
      </div>
    </div>
  );
};

export default TwoFa;
