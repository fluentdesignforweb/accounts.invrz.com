import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';

import "./App.css";
import "patterns-ui/styles/main.css";

import Login from './routes/login/page';
import Home from './routes/home/page';
import Signup from './routes/signup/page';
import TwoFa from './routes/twofa/page';
import VerifyTwoFa from './routes/verifytwofa/page';

const App = () => {
  return (
    <Router>
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/app" element={<Home />} />
        <Route path="/login" element={<Login />} />
        <Route path="/signup" element={<Signup />} />
        <Route path="/twofa/:emailid" element={<TwoFa />} />
        <Route path="/verifytwofa/:token" element={<VerifyTwoFa />} />
        <Route path="/verifytwofa/:token/:referer" element={<VerifyTwoFa />} />
      </Routes>
    </Router>
  );
};

export default App;
