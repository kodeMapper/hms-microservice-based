let API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';
if (!API_BASE_URL.startsWith('http')) API_BASE_URL = 'http://' + API_BASE_URL;
if (API_BASE_URL.endsWith('/')) API_BASE_URL = API_BASE_URL.slice(0, -1);

// Helper for authenticated requests
const authFetch = async (endpoint: string, options: RequestInit = {}) => {
  const token = localStorage.getItem('token');
  const headers = {
    'Content-Type': 'application/json',
    ...(token ? { 'Authorization': `Bearer ${token}` } : {}),
    ...options.headers,
  };

  const response = await fetch(`${API_BASE_URL}${endpoint}`, { ...options, headers });
  
  if (response.status === 401 || response.status === 403) {
    // If unauthorized, clear token and redirect to login
    localStorage.removeItem('token');
    localStorage.removeItem('username');
    localStorage.removeItem('role');
    window.location.href = '/login';
    throw new Error('Unauthorized');
  }

  if (!response.ok) {
    const errorText = await response.text();
    throw new Error(errorText || 'API request failed');
  }

  // Handle empty responses
  const text = await response.text();
  return text ? JSON.parse(text) : null;
};

// --- AUTH ENDPOINTS ---

export const loginUser = async (username: string, password: string): Promise<string> => {
  const response = await fetch(`${API_BASE_URL}/auth/token`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username, password })
  });
  if (!response.ok) throw new Error('Login failed');
  return response.text(); // Auth service returns plain text token
};

export const registerUser = async (userData: any) => {
  const response = await fetch(`${API_BASE_URL}/auth/register`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(userData)
  });
  if (!response.ok) throw new Error('Registration failed');
  return response.text();
};


// --- DASHBOARD ENDPOINTS ---

export const fetchDashboardMetrics = async () => {
    return authFetch('/dashboard/metrics');
};

// --- PATIENT ENDPOINTS ---

export const fetchPatients = async () => {
    return authFetch('/patients');
};

export const createPatient = async (patientData: any) => {
    return authFetch('/patients', {
        method: 'POST',
        body: JSON.stringify(patientData)
    });
};

// --- DOCTOR ENDPOINTS ---

export const fetchDoctors = async () => {
    return authFetch('/doctors');
};

export const createDoctor = async (doctorData: any) => {
    return authFetch('/doctors', {
        method: 'POST',
        body: JSON.stringify(doctorData)
    });
};

// --- DEPARTMENT ENDPOINTS ---

export const fetchDepartments = async () => {
    return authFetch('/departments');
};

// --- APPOINTMENT ENDPOINTS ---

export const fetchAppointments = async () => {
    return authFetch('/appointments');
};

export const createAppointment = async (appointmentData: any) => {
    return authFetch('/appointments', {
        method: 'POST',
        body: JSON.stringify(appointmentData)
    });
};
