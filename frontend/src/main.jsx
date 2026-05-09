import React, { useEffect, useState } from 'react';
import { createRoot } from 'react-dom/client';
import { api, getUser, setSession, logout } from './api/api';
import './style.css';

function App() {
  const [user, setUser] = useState(getUser());
  const [mode, setMode] = useState('login');
  const [form, setForm] = useState({ name: '', email: '', password: '', role: 'USER' });
  const [notes, setNotes] = useState([]);
  const [note, setNote] = useState({ title: '', content: '' });
  const [editingId, setEditingId] = useState(null);
  const [message, setMessage] = useState('');
  const [adminStats, setAdminStats] = useState(null);

  const show = (msg) => { setMessage(msg); setTimeout(() => setMessage(''), 3500); };

  async function submitAuth(e) {
    e.preventDefault();
    try {
      const data = mode === 'login'
        ? await api.login({ email: form.email, password: form.password })
        : await api.register(form);
      setSession(data);
      setUser({ name: data.name, email: data.email, role: data.role });
      show('Login successful');
      loadNotes();
    } catch (err) { show(err.message); }
  }

  async function loadNotes() {
    try { setNotes(await api.getNotes()); } catch (err) { show(err.message); }
  }
  useEffect(() => { if (user) loadNotes(); }, []);

  async function submitNote(e) {
    e.preventDefault();
    try {
      if (editingId) await api.updateNote(editingId, note);
      else await api.createNote(note);
      setNote({ title: '', content: '' });
      setEditingId(null);
      show(editingId ? 'Note updated' : 'Note created');
      loadNotes();
    } catch (err) { show(err.message); }
  }

  async function deleteNote(id) {
    try { await api.deleteNote(id); show('Note deleted'); loadNotes(); } catch (err) { show(err.message); }
  }

  async function loadAdminStats() {
    try { setAdminStats(await api.adminStats()); } catch (err) { show(err.message); }
  }

  if (!user) return <div className="container auth">
    <div className="card">
      <h1>Secure Notes</h1>
      <p>React UI connected with Spring Boot JWT APIs</p>
      {message && <div className="alert">{message}</div>}
      <form onSubmit={submitAuth}>
        {mode === 'register' && <input placeholder="Name" value={form.name} onChange={e => setForm({...form, name: e.target.value})} />}
        <input placeholder="Email" value={form.email} onChange={e => setForm({...form, email: e.target.value})} />
        <input placeholder="Password" type="password" value={form.password} onChange={e => setForm({...form, password: e.target.value})} />
        {mode === 'register' && <select value={form.role} onChange={e => setForm({...form, role: e.target.value})}><option>USER</option><option>ADMIN</option></select>}
        <button>{mode === 'login' ? 'Login' : 'Register'}</button>
      </form>
      <button className="link" onClick={() => setMode(mode === 'login' ? 'register' : 'login')}>{mode === 'login' ? 'Create new account' : 'Already have account? Login'}</button>
    </div>
  </div>;

  return <div className="container">
    <header>
      <div><h1>Dashboard</h1><p>{user.name} • {user.email} • {user.role}</p></div>
      <button onClick={() => { logout(); setUser(null); }}>Logout</button>
    </header>
    {message && <div className="alert">{message}</div>}
    <section className="grid">
      <div className="card">
        <h2>{editingId ? 'Update Note' : 'Create Note'}</h2>
        <form onSubmit={submitNote}>
          <input placeholder="Title" value={note.title} onChange={e => setNote({...note, title: e.target.value})} />
          <textarea placeholder="Content" value={note.content} onChange={e => setNote({...note, content: e.target.value})}></textarea>
          <button>{editingId ? 'Update' : 'Create'}</button>
        </form>
        {user.role === 'ADMIN' && <><button className="secondary" onClick={loadAdminStats}>Check Admin Stats</button>{adminStats && <pre>{JSON.stringify(adminStats, null, 2)}</pre>}</>}
      </div>
      <div className="card">
        <h2>Notes</h2>
        {notes.length === 0 && <p>No notes found.</p>}
        {notes.map(n => <div className="note" key={n.id}>
          <h3>{n.title}</h3><p>{n.content}</p><small>Owner: {n.ownerEmail}</small>
          <div><button onClick={() => { setEditingId(n.id); setNote({ title: n.title, content: n.content }); }}>Edit</button><button className="danger" onClick={() => deleteNote(n.id)}>Delete</button></div>
        </div>)}
      </div>
    </section>
  </div>;
}

createRoot(document.getElementById('root')).render(<App />);
