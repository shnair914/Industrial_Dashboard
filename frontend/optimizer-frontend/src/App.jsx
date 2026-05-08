import { useState } from "react"
import LoginPage from "./pages/LoginPage"
import Dashboard from "./pages/Dashboard"
import Register from "./pages/Register";
import ProtectedRoutes from './components/ProtectedRoutes'
import { BrowserRouter, Routes, Route } from "react-router-dom";

function App() {


  return  (
    <BrowserRouter>
      <Routes>

        <Route
          path="/"
          element={<LoginPage/>}
        />

        <Route
          path="/register"
          element={<Register/>}
        />

        <Route
          path="/dashboard"
          element={
          <ProtectedRoutes>
            <Dashboard/>
          </ProtectedRoutes>}
        />

      </Routes>
    </BrowserRouter>
  );
}

export default App
