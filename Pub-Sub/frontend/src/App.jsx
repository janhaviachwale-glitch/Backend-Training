import { useState } from 'react';
import './App.css';

function App() {
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [message, setMessage] = useState('');
  const [loading, setLoading] = useState(false);

  const handleRegister = async (e) => {
    e.preventDefault();
    setMessage('');
    setLoading(true);

    try {
      const response = await fetch('http://localhost:5000/api/register', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ name, email })
      });

      const data = await response.json();

      if (!response.ok) {
        throw new Error(data.message);
      }

      setMessage(data.message);
      setName('');
      setEmail('');
    } catch (error) {
      setMessage(error.message || 'Unable to register. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <main className="container">
      <section className="registration-card">
        <div className="icon">✉</div>
        <h1>User Registration</h1>
        <p className="subtitle">
          Join our platform. Our services will handle your registration event.
        </p>

        <form onSubmit={handleRegister}>
          <label htmlFor="name">Full Name</label>
          <input
            id="name"
            type="text"
            placeholder="Enter your name"
            value={name}
            onChange={(e) => setName(e.target.value)}
            required
          />

          <label htmlFor="email">Email Address</label>
          <input
            id="email"
            type="email"
            placeholder="Enter your email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
          />

          <button type="submit" disabled={loading}>
            {loading ? 'Registering...' : 'Register Now'}
          </button>
        </form>

        {message && (
          <div className="message" role="status">
            {message}
          </div>
        )}

        <div className="info">
          <strong>Powered by Pub/Sub Architecture</strong>
          <span>Email Service and Audit Service process registration events independently.</span>
        </div>
      </section>
    </main>
  );
}

export default App;