import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import Login from './routes/login/page';
import Home from './routes/_home/page';

import "./App.css";
import "patterns-ui/styles/main.css";

const App = () => {
  return (
    <Router>
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/login" element={<Login />} />
      </Routes>
    </Router>
  );
};

export default App;
