import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import Layout from './components/Layout';
import Dashboard from './pages/Dashboard';
import PatientDirectory from './pages/PatientDirectory';
import DoctorDirectory from './pages/DoctorDirectory';
import Appointments from './pages/Appointments';
import Login from './pages/Login';
import ProtectedRoute from './components/ProtectedRoute';
import { AuthProvider } from './contexts/AuthContext';

function App() {
  return (
    <AuthProvider>
      <Router>
        <Routes>
          <Route path="/login" element={<Login />} />
          
          <Route element={<ProtectedRoute />}>
            <Route path="/" element={<Layout />}>
              <Route index element={<Dashboard />} />
              <Route path="patients" element={<PatientDirectory />} />
              <Route path="doctors" element={<DoctorDirectory />} />
              <Route path="appointments" element={<Appointments />} />
              <Route path="departments" element={<div className="p-8">Departments (Coming Soon)</div>} />
            </Route>
          </Route>
        </Routes>
      </Router>
    </AuthProvider>
  );
}

export default App;
