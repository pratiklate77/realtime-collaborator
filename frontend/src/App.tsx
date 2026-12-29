import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import Login from "./componets/Login";
import Register from "./componets/Register";
import Dashboard from "./componets/Dashboard";

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Navigate to="/login" replace />} />
        <Route path="/login" element={<Login />} />
        <Route path="register" element={<Register />} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;
