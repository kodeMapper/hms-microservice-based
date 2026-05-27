import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { loginUser, registerUser } from '../services/api';

export default function Login() {
  const [isLogin, setIsLogin] = useState(true);
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [email, setEmail] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  
  const navigate = useNavigate();
  const { login } = useAuth();

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      if (isLogin) {
        const token = await loginUser(username, password);
        login(token, username);
        navigate('/');
      } else {
        await registerUser({ name: username, email, password, role: 'USER' });
        // After register, auto login
        const token = await loginUser(username, password);
        login(token, username);
        navigate('/');
      }
    } catch (err) {
      console.error(err);
      setError(isLogin ? 'Invalid username or password.' : 'Failed to register. Username might exist.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-surface-off-white flex flex-col justify-center py-12 sm:px-6 lg:px-8 relative overflow-hidden">
      {/* Background decoration */}
      <div className="absolute top-[-10%] left-[-10%] w-96 h-96 bg-primary-fixed rounded-full blur-3xl opacity-50"></div>
      <div className="absolute bottom-[-10%] right-[-10%] w-96 h-96 bg-secondary-fixed rounded-full blur-3xl opacity-50"></div>
      
      <div className="sm:mx-auto sm:w-full sm:max-w-md relative z-10">
        <div className="text-center mb-8">
          <div className="inline-flex items-center justify-center w-16 h-16 rounded-full bg-white shadow-md border border-outline-variant/20 text-secondary mb-4">
            <span className="material-symbols-outlined text-4xl">local_hospital</span>
          </div>
          <h2 className="text-center font-display-lg text-display-lg text-on-surface">Dholakpur Hospital</h2>
          <p className="mt-2 text-center font-body-md text-slate-muted">Sign in to manage your workspace</p>
        </div>

        <div className="bg-white/80 backdrop-blur-xl py-8 px-4 shadow-[0_8px_30px_rgb(0,0,0,0.04)] sm:rounded-2xl sm:px-10 border border-outline-variant/30">
          <form className="space-y-6" onSubmit={handleSubmit}>
            {error && (
              <div className="bg-error-container/50 border border-error/20 text-error px-4 py-3 rounded-lg font-label-md flex items-start gap-2">
                <span className="material-symbols-outlined text-[18px]">error</span>
                <span>{error}</span>
              </div>
            )}

            <div>
              <label className="block font-label-md font-semibold text-on-surface mb-2">
                Username
              </label>
              <div className="relative">
                <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                  <span className="material-symbols-outlined text-slate-muted text-[20px]">person</span>
                </div>
                <input
                  type="text"
                  required
                  className="appearance-none block w-full pl-10 pr-3 py-3 border border-outline-variant/60 rounded-xl placeholder-slate-muted focus:outline-none focus:ring-2 focus:ring-secondary/20 focus:border-secondary bg-surface-off-white/50 transition-all font-body-md"
                  placeholder="Enter your username"
                  value={username}
                  onChange={(e) => setUsername(e.target.value)}
                />
              </div>
            </div>

            {!isLogin && (
              <div>
                <label className="block font-label-md font-semibold text-on-surface mb-2">
                  Email
                </label>
                <div className="relative">
                  <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                    <span className="material-symbols-outlined text-slate-muted text-[20px]">mail</span>
                  </div>
                  <input
                    type="email"
                    required
                    className="appearance-none block w-full pl-10 pr-3 py-3 border border-outline-variant/60 rounded-xl placeholder-slate-muted focus:outline-none focus:ring-2 focus:ring-secondary/20 focus:border-secondary bg-surface-off-white/50 transition-all font-body-md"
                    placeholder="you@hospital.com"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                  />
                </div>
              </div>
            )}

            <div>
              <label className="block font-label-md font-semibold text-on-surface mb-2">
                Password
              </label>
              <div className="relative">
                <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                  <span className="material-symbols-outlined text-slate-muted text-[20px]">lock</span>
                </div>
                <input
                  type="password"
                  required
                  className="appearance-none block w-full pl-10 pr-3 py-3 border border-outline-variant/60 rounded-xl placeholder-slate-muted focus:outline-none focus:ring-2 focus:ring-secondary/20 focus:border-secondary bg-surface-off-white/50 transition-all font-body-md"
                  placeholder="••••••••"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                />
              </div>
            </div>

            <div className="flex items-center justify-between">
              {isLogin && (
                <div className="text-sm">
                  <a href="#" className="font-label-md font-semibold text-secondary hover:text-secondary-container transition-colors">
                    Forgot your password?
                  </a>
                </div>
              )}
            </div>

            <div>
              <button
                type="submit"
                disabled={loading}
                className="w-full flex justify-center items-center py-3 px-4 border border-transparent rounded-xl shadow-sm font-label-md font-semibold text-white bg-secondary hover:bg-secondary-container focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-secondary transition-all disabled:opacity-70 disabled:cursor-not-allowed"
              >
                {loading ? (
                  <span className="material-symbols-outlined animate-spin mr-2">autorenew</span>
                ) : null}
                {isLogin ? 'Sign in' : 'Create account'}
              </button>
            </div>
          </form>

          <div className="mt-8 relative">
            <div className="absolute inset-0 flex items-center" aria-hidden="true">
              <div className="w-full border-t border-outline-variant/30" />
            </div>
            <div className="relative flex justify-center text-sm">
              <span className="px-2 bg-white text-slate-muted font-label-md">
                {isLogin ? 'New to Dholakpur?' : 'Already have an account?'}
              </span>
            </div>
          </div>

          <div className="mt-6 text-center">
            <button
              onClick={() => {
                setIsLogin(!isLogin);
                setError('');
              }}
              className="font-label-md font-semibold text-primary hover:text-primary-fixed-variant transition-colors"
            >
              {isLogin ? 'Create an account' : 'Sign in to existing account'}
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
