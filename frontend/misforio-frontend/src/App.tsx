import {BrowserRouter, Route, Routes } from "react-router-dom";
import { Navigate } from "react-router-dom";
import UPage from "./pages/UPage";
import PPage from "./pages/PPage";
import TPage from "./pages/TPage";
import Layout from "./components/Layout";
import Dashboard from "./pages/Dashboard";
import PDetails from "./pages/PDetails";
import ProtectedRoute from "./routes/ProtectRoute"
import ProfilePage from "./pages/ProfilePage";
import AuthPage from "./pages/AuthPage";
import { ProjectProvider } from "./context/ProjectContext";
import { RoleProvider } from "./context/ProjectRoleContext";
import { useEffect } from "react";
import '../src/styles/components.css';
import '../src/styles/dashboard.css';
import '../src/styles/forms.css';
import '../src/styles/layout.css';
import '../src/styles/kanban.css'
import '../src/styles/auth.css';
import '../src/styles/animations.css';
import VerifyPage from "./pages/VerifyPage";
import ResetPassPage from "./pages/ResetPassPage";
function App() 
{

  useEffect(() => 
    {
      const interval = setInterval(() => 
      {
        fetch("/api/users/activity", {
        method: "POST",
        headers: 
        {
          Authorization: "Bearer " + localStorage.getItem("token")
        }
      });
  }, 60000);

  return () => clearInterval(interval);
}, []);
  return (
    <ProjectProvider>
      <RoleProvider>
        <BrowserRouter>
          <Routes>
            <Route path="/auth" element={<AuthPage />} />
            <Route path="verify" element={<VerifyPage/>}/>
            <Route path="reset-password" element={<ResetPassPage/>}/>
            <Route
              element=
              {
                <ProtectedRoute>
                  <Layout />
                </ProtectedRoute>
              }
            >

              <Route path="/dashboard" element={<Dashboard />} />
              <Route path="/profile" element={<ProfilePage />} />
              <Route path="/users" element={<UPage />} />
              <Route path="/projects" element={<PPage />} />
              <Route path="/projects/:id" element={<PDetails />} />
              <Route path="/tasks" element={<TPage />} />
            </Route>
            <Route
              path="/"
              element={
                localStorage.getItem("token")
                  ? <Navigate to="/dashboard" />
                  : <Navigate to="/auth" />
              }
            />
            <Route
              path="*"
              element={
                localStorage.getItem("token")
                  ? <Navigate to="/dashboard" />
                  : <Navigate to="/auth" />
              }
            />
          </Routes> 
        </BrowserRouter>
      </RoleProvider>
    </ProjectProvider>
  );
}

export default App;