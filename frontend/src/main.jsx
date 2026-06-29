import React, { useEffect, useMemo, useState } from 'react';
import { createRoot } from 'react-dom/client';
import axios from 'axios';
import {
  Bell,
  ChevronDown,
  Clock3,
  Download,
  Expand,
  Heart,
  History,
  Home,
  Image as ImageIcon,
  ImagePlus,
  LogOut,
  Moon,
  MoreHorizontal,
  RefreshCw,
  Search,
  Settings,
  Sparkles,
  Trash2,
  UserRound,
  WandSparkles,
  XCircle
} from 'lucide-react';
import './styles.css';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

const styles = [
  ['REALISTIC', 'Realistic'],
  ['CARTOON', 'Cartoon'],
  ['ANIME', 'Anime'],
  ['THREE_D', '3D'],
  ['DIGITAL_ART', 'Digital Art'],
  ['CINEMATIC', 'Cinematic'],
  ['SKETCH', 'Sketch'],
  ['LANDSCAPE', 'Landscape'],
  ['PORTRAIT', 'Portrait'],
  ['FANTASY', 'Fantasy'],
  ['CUSTOM', 'Custom']
];

const sizes = ['512x512', '768x768', '1024x1024', '1024x768', '768x1024'];
const qualities = ['STANDARD', 'HIGH', 'ULTRA'];
const models = ['SDXL', 'OpenAI', 'Local'];

const navItems = [
  [Home, 'Generate', true],
  [Clock3, 'History'],
  [Heart, 'Favorites'],
  [ImageIcon, 'Gallery'],
  [Search, 'Explore'],
  [Sparkles, 'Models'],
  [UserRound, 'Profile'],
  [Settings, 'Settings']
];

function displayStyle(value) {
  return value.replaceAll('_', ' ').toLowerCase().replace(/\b\w/g, letter => letter.toUpperCase());
}

function aspectLabel(size) {
  if (size === '1024x768') return '4:3';
  if (size === '768x1024') return '3:4';
  return '1:1';
}

function App() {
  const [auth, setAuth] = useState(() => {
    const saved = localStorage.getItem('ai-image-auth');
    return saved ? JSON.parse(saved) : null;
  });
  const [mode, setMode] = useState('login');
  const [authForm, setAuthForm] = useState({ name: '', email: '', password: '' });
  const [profile, setProfile] = useState(null);
  const [history, setHistory] = useState([]);
  const [current, setCurrent] = useState(null);
  const [form, setForm] = useState({
    positivePrompt: 'a cute boy reading a book in mountains, cartoon style',
    negativePrompt: 'blurry, low quality, distorted, ugly, bad anatomy',
    style: 'CARTOON',
    size: '1024x1024',
    quality: 'HIGH'
  });
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState('');
  const [model, setModel] = useState('SDXL');

  const api = useMemo(() => axios.create({
    baseURL: API_BASE_URL,
    headers: auth ? { Authorization: `${auth.tokenType} ${auth.token}` } : {}
  }), [auth]);

  useEffect(() => {
    if (!auth) return;
    loadDashboard();
  }, [auth]);

  async function loadDashboard() {
    try {
      const [profileResponse, historyResponse] = await Promise.all([
        api.get('/users/me'),
        api.get('/images')
      ]);
      setProfile(profileResponse.data);
      setHistory(historyResponse.data);
      setCurrent(historyResponse.data[0] || null);
    } catch {
      setMessage('Could not load dashboard. Please login again.');
    }
  }

  async function submitAuth(event) {
    event.preventDefault();
    setLoading(true);
    setMessage('');
    try {
      const endpoint = mode === 'register' ? '/auth/register' : '/auth/login';
      const payload = mode === 'register'
        ? authForm
        : { email: authForm.email, password: authForm.password };
      const response = await axios.post(`${API_BASE_URL}${endpoint}`, payload);
      localStorage.setItem('ai-image-auth', JSON.stringify(response.data));
      setAuth(response.data);
    } catch (error) {
      setMessage(error.response?.data?.message || 'Authentication failed.');
    } finally {
      setLoading(false);
    }
  }

  async function generate(event) {
    event?.preventDefault();
    setLoading(true);
    setMessage('');
    try {
      const response = await api.post('/images/generate', form);
      setCurrent(response.data);
      await loadDashboard();
      setMessage('Image generated successfully.');
    } catch (error) {
      setMessage(error.response?.data?.message || 'Image generation failed.');
    } finally {
      setLoading(false);
    }
  }

  async function regenerate(image) {
    setLoading(true);
    setMessage('');
    try {
      const response = await api.post(`/images/${image.id}/regenerate`);
      setCurrent(response.data);
      await loadDashboard();
      setMessage('Image regenerated successfully.');
    } catch (error) {
      setMessage(error.response?.data?.message || 'Regeneration failed.');
    } finally {
      setLoading(false);
    }
  }

  async function removeImage(image) {
    setLoading(true);
    setMessage('');
    try {
      await api.delete(`/images/${image.id}`);
      await loadDashboard();
      setMessage('Image deleted.');
    } catch (error) {
      setMessage(error.response?.data?.message || 'Delete failed.');
    } finally {
      setLoading(false);
    }
  }

  function logout() {
    localStorage.removeItem('ai-image-auth');
    setAuth(null);
    setProfile(null);
    setHistory([]);
    setCurrent(null);
  }

  if (!auth) {
    return (
      <main className="auth-page">
        <section className="auth-visual">
          <div>
            <p>AI Image Generator</p>
            <h1>Create production-ready visuals from text prompts.</h1>
          </div>
        </section>
        <section className="auth-panel">
          <div className="auth-card">
            <div className="tabs">
              <button className={mode === 'login' ? 'active' : ''} onClick={() => setMode('login')}>Login</button>
              <button className={mode === 'register' ? 'active' : ''} onClick={() => setMode('register')}>Register</button>
            </div>
            <form onSubmit={submitAuth} className="stack">
              {mode === 'register' && (
                <label>Name<input value={authForm.name} onChange={e => setAuthForm({ ...authForm, name: e.target.value })} required /></label>
              )}
              <label>Email<input type="email" value={authForm.email} onChange={e => setAuthForm({ ...authForm, email: e.target.value })} required /></label>
              <label>Password<input type="password" minLength="8" value={authForm.password} onChange={e => setAuthForm({ ...authForm, password: e.target.value })} required /></label>
              <button className="primary" disabled={loading}>{loading ? 'Please wait...' : mode === 'register' ? 'Create Account' : 'Login'}</button>
              {message && <p className="message">{message}</p>}
            </form>
          </div>
        </section>
      </main>
    );
  }

  return (
    <main className="studio-shell">
      <aside className="studio-sidebar">
        <div className="brand">
          <div className="brand-mark"><Sparkles size={26} /></div>
          <div>
            <strong><span>AI</span> Image Studio</strong>
            <p>Midjourney Style</p>
          </div>
        </div>

        <nav className="studio-nav">
          {navItems.map(([Icon, label, active]) => (
            <button key={label} className={active ? 'active' : ''}>
              <Icon size={21} />
              <span>{label}</span>
            </button>
          ))}
        </nav>

        <div className="credits-card">
          <div><Sparkles size={20} /><span>Credits</span></div>
          <strong>57</strong>
          <button type="button">+ Add More</button>
        </div>

        <button className="logout-link" onClick={logout}><LogOut size={18} /> Logout</button>
      </aside>

      <section className="studio-main">
        <header className="studio-topbar">
          <div className="page-title">
            <Sparkles size={28} />
            <h1>AI Image Generator</h1>
          </div>
          <div className="top-actions">
            <button className="plan-pill" type="button">PRO Plan</button>
            <button className="icon-btn" type="button"><Moon size={19} /></button>
            <button className="icon-btn" type="button"><Bell size={19} /></button>
            <div className="user-chip">
              <span>{(profile?.name || auth.user.name || 'A').charAt(0).toUpperCase()}</span>
              <strong>{profile?.name || auth.user.name}</strong>
              <ChevronDown size={16} />
            </div>
          </div>
        </header>

        <div className="studio-workspace">
          <form className="prompt-panel" onSubmit={generate}>
            <label>
              <span><Sparkles size={18} /> Prompt</span>
              <textarea
                maxLength="500"
                value={form.positivePrompt}
                onChange={e => setForm({ ...form, positivePrompt: e.target.value })}
                required
              />
              <small>{form.positivePrompt.length}/500</small>
            </label>

            <label>
              <span><XCircle size={18} /> Negative Prompt <em>(Optional)</em></span>
              <textarea
                maxLength="500"
                value={form.negativePrompt}
                onChange={e => setForm({ ...form, negativePrompt: e.target.value })}
              />
              <small>{form.negativePrompt.length}/500</small>
            </label>

            <label>
              <span><WandSparkles size={18} /> Style</span>
              <select value={form.style} onChange={e => setForm({ ...form, style: e.target.value })}>
                {styles.map(([value, label]) => <option key={value} value={value}>{label}</option>)}
              </select>
            </label>

            <div className="control-grid">
              <label>
                <span>Aspect Ratio</span>
                <select value={form.size} onChange={e => setForm({ ...form, size: e.target.value })}>
                  {sizes.map(size => <option key={size} value={size}>{aspectLabel(size)} - {size}</option>)}
                </select>
              </label>
              <label>
                <span>Quality</span>
                <select value={form.quality} onChange={e => setForm({ ...form, quality: e.target.value })}>
                  {qualities.map(quality => <option key={quality} value={quality}>{displayStyle(quality)}</option>)}
                </select>
              </label>
              <label>
                <span>Model</span>
                <select value={model} onChange={e => setModel(e.target.value)}>
                  {models.map(item => <option key={item}>{item}</option>)}
                </select>
              </label>
            </div>

            <button className="generate-button" disabled={loading}>
              <WandSparkles size={20} />
              {loading ? 'Generating...' : 'Generate Image'}
            </button>
            <p className="helper-text">Takes 5-15 seconds</p>
            {message && <p className="studio-message">{message}</p>}
          </form>

          <section className="image-stage">
            <div className="stage-header">
              <div>
                <span className="status-dot" />
                <h2>Generated Image</h2>
                <small>Just now</small>
              </div>
              <div className="stage-actions">
                <button className="icon-btn" type="button"><Heart size={20} /></button>
                {current && <a className="icon-btn" href={current.imageUrl} download><Download size={20} /></a>}
                <button className="icon-btn" type="button"><Expand size={20} /></button>
                {current && <button className="icon-btn" type="button" onClick={() => regenerate(current)} disabled={loading}><MoreHorizontal size={20} /></button>}
              </div>
            </div>

            <div className="image-canvas">
              {loading && (
                <div className="preview-loading">
                  <RefreshCw size={26} />
                  <span>Generating image...</span>
                </div>
              )}
              {current ? (
                <img src={current.imageUrl} alt={current.positivePrompt} />
              ) : (
                <div className="studio-empty">
                  <ImagePlus size={36} />
                  <span>Your generated image will appear here</span>
                </div>
              )}
            </div>

            <div className="stage-dots">
              <span className="active" />
              <span />
              <span />
              <span />
              <span />
            </div>
          </section>

          <section className="history-strip">
            <div className="section-heading">
              <h2><History size={20} /> Generation History</h2>
              <button type="button">View all</button>
            </div>
            <div className="history-row">
              {history.length === 0 && (
                <div className="empty-history">Generated images will appear here after your first prompt.</div>
              )}
              {history.map(image => (
                <article key={image.id} className={current?.id === image.id ? 'history-card selected' : 'history-card'}>
                  <button className="history-thumb" type="button" onClick={() => setCurrent(image)}>
                    <img src={image.imageUrl} alt={image.positivePrompt} />
                  </button>
                  <button className="floating-icon heart" type="button"><Heart size={16} /></button>
                  <button className="floating-icon menu" type="button" onClick={() => removeImage(image)} title="Delete">
                    <Trash2 size={15} />
                  </button>
                  <span>{displayStyle(image.style)} | {displayStyle(image.quality)}</span>
                </article>
              ))}
            </div>
          </section>
        </div>
      </section>
    </main>
  );
}

createRoot(document.getElementById('root')).render(<App />);
