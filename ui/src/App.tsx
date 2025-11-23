import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';

import "./App.css";
import "patterns-ui/styles/main.css";

import Login from './routes/login/page';
import Home from './routes/profile/page';
import Signup from './routes/signup/page';
import TwoFa from './routes/twofa/page';
import VerifyTwoFa from './routes/verifytwofa/page';
import SetPassword from './routes/setpassword/page';
import PasswordLessLogin from './routes/pwdlesslogin/page';

const App = () => {
  return (
    <Router>
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/app" element={<Home />} />
        <Route path="/profile" element={<Home />} />
        <Route path="/profile/setpassword" element={<SetPassword />} />
        <Route path="/login" element={<Login />} />
        <Route path="/passwordless-login" element={<PasswordLessLogin />} />
        <Route path="/passwordless-login/:referer" element={<PasswordLessLogin />} />
        <Route path="/signup" element={<Signup />} />
        <Route path="/twofa/:userid" element={<TwoFa />} />
        <Route path="/twofa/:userid/:referer" element={<TwoFa />} />
        <Route path="/verifytwofa/:token" element={<VerifyTwoFa />} />
        <Route path="/verifytwofa/:token/:referer" element={<VerifyTwoFa />} />
      </Routes>
    </Router>
  );
};

export default App;
