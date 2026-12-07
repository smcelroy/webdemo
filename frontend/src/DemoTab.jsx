import { useState } from 'react';

/**
 * Demo tab: drives the two new backend pieces.
 *  1. Spring Batch: POST /api/batch/import-people, then GET /api/people
 *  2. OAuth 2.0:    get a token from /oauth2/token, then call GET /api/secure/hello with it
 *
 * DEMO SHORTCUT: the browser uses the client_credentials grant with the client secret below.
 * Never ship a secret in frontend code. A real SPA uses the Authorization Code + PKCE flow
 * (user logs in at the authorization server, no secret in the browser).
 */
const CLIENT_ID = 'demo-client';
const CLIENT_SECRET = 'demo-secret';

export default function DemoTab() {
  const [job, setJob] = useState(null);
  const [people, setPeople] = useState([]);
  const [token, setToken] = useState('');
  const [secure, setSecure] = useState(null);

  const runJob = async () => {
    setJob({ status: 'running…' });
    const res = await fetch('/api/batch/import-people', { method: 'POST' });
    setJob(await res.json());
    setPeople(await (await fetch('/api/people')).json());
  };

  const getToken = async () => {
    const res = await fetch('/oauth2/token', {
      method: 'POST',
      headers: {
        Authorization: 'Basic ' + btoa(`${CLIENT_ID}:${CLIENT_SECRET}`),
        'Content-Type': 'application/x-www-form-urlencoded',
      },
      body: new URLSearchParams({ grant_type: 'client_credentials', scope: 'demo.read' }),
    });
    const data = await res.json();
    setToken(data.access_token ?? '');
  };

  // Calls the protected endpoint with whatever is in the token box (try it empty: 401).
  const callSecure = async () => {
    const res = await fetch('/api/secure/hello', {
      headers: token ? { Authorization: `Bearer ${token}` } : {},
    });
    setSecure({ status: res.status, body: res.ok ? await res.json() : null });
  };

  return (
    <section className="map">
      <h2>1. Spring Batch: CSV to H2</h2>
      <button className="btn main" onClick={runJob}>Run import job</button>
      {job && <pre>{JSON.stringify(job, null, 2)}</pre>}
      {people.length > 0 && (
        <table>
          <thead><tr><th>First</th><th>Last</th><th>Email</th></tr></thead>
          <tbody>
            {people.map((p) => (
              <tr key={p.id}><td>{p.firstName}</td><td>{p.lastName}</td><td>{p.email}</td></tr>
            ))}
          </tbody>
        </table>
      )}

      <h2 style={{ marginTop: 24 }}>2. OAuth 2.0 protected endpoint</h2>
      <button className="btn" onClick={getToken}>Get access token</button>{' '}
      <button className="btn main" onClick={callSecure}>Call /api/secure/hello</button>
      <textarea
        value={token}
        onChange={(e) => setToken(e.target.value)}
        placeholder="Access token (JWT). Leave empty to see a 401."
        rows={4}
        style={{ width: '100%', marginTop: 8, fontFamily: 'monospace', fontSize: 12 }}
      />
      {secure && <pre>{`HTTP ${secure.status}\n` + (secure.body ? JSON.stringify(secure.body, null, 2) : '')}</pre>}
      <p className="lead">Tip: paste the token into jwt.io to see its claims (sub, scope, exp).</p>
    </section>
  );
}
