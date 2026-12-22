import { useState } from "react";
import { useApolloClient, useMutation } from "@apollo/client/react";
import type { FormEvent } from "react";
import { LOGIN_MUTATION, GET_PROTECTED_DATA } from "./graphql/queries";
import type {
  LoginResponse,
  LoginVariables,
  ProtectedDataResponse,
} from "./graphql/queries";

type ProtectedItem = {
  id: string;
  title: string;
  description: string;
};

function App() {
  const client = useApolloClient();

  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [token, setToken] = useState("");
  const [protectedData, setProtectedData] = useState<ProtectedItem[]>([]);
  const [fetchSource, setFetchSource] = useState("");
  const [message, setMessage] = useState("");

  const [login, { loading: loginLoading }] = useMutation<
    LoginResponse,
    LoginVariables
  >(LOGIN_MUTATION);

  const handleLogin = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setMessage("");

    try {
      const result = await login({
        variables: { email, password },
      });

      const newToken = result.data?.login.token;

      if (!newToken) {
        setMessage("Login failed.");
        return;
      }

      setToken(newToken);
      setProtectedData([]);
      setFetchSource("");
      setMessage("Login successful!");
    } catch (error) {
      setMessage(
        error instanceof Error ? error.message : "Login failed."
      );
    }
  };

  const fetchData = async (forceNetwork = false) => {
    if (!token) return;

    setMessage("");

    try {
      const isCached = client.cache.diff({
        query: GET_PROTECTED_DATA,
        optimistic: false,
      }).complete;

      const result = await client.query<ProtectedDataResponse>({
        query: GET_PROTECTED_DATA,
        fetchPolicy: forceNetwork ? "network-only" : "cache-first",
        context: {
          headers: {
            authorization: `Bearer ${token}`,
          },
        },
      });

      if (!result.data) {
        setMessage("No data received from the server.");
        return;
      }

      setProtectedData(result.data.getProtectedData);

      setFetchSource(
        forceNetwork || !isCached
          ? "GraphQL Server"
          : "Apollo Cache"
      );

      setMessage("Protected data fetched successfully.");
    } catch (error) {
      setMessage(
        error instanceof Error
          ? error.message
          : "Unable to fetch protected data."
      );
    }
  };

  const handleLogout = async () => {
    await client.clearStore();

    setToken("");
    setProtectedData([]);
    setFetchSource("");
    setEmail("");
    setPassword("");
    setMessage("Logged out successfully.");
  };

  return (
    <main>
      <h1>GraphQL Authentication and Cache Demo</h1>

      {!token ? (
        <section>
          <h2>Login</h2>

          <form onSubmit={handleLogin}>
            <div>
              <label htmlFor="email">Email</label>
              <input
                id="email"
                type="email"
                value={email}
                onChange={(event) => setEmail(event.target.value)}
                required
              />
            </div>

            <div>
              <label htmlFor="password">Password</label>
              <input
                id="password"
                type="password"
                value={password}
                onChange={(event) => setPassword(event.target.value)}
                required
              />
            </div>

            <button type="submit" disabled={loginLoading}>
              {loginLoading ? "Logging in..." : "Login"}
            </button>
          </form>
        </section>
      ) : (
        <section>
          <h2>Protected Data</h2>

          <p>You are logged in.</p>

          <button onClick={() => fetchData()}>
            Fetch Data (Cache First)
          </button>

          <button onClick={() => fetchData(true)}>
            Fetch Data (Network Only)
          </button>

          <button onClick={handleLogout}>
            Logout
          </button>

          {fetchSource && (
            <p>
              **Data Source:** {fetchSource}
            </p>
          )}

          {protectedData.map((item) => (
            <article key={item.id}>
              <h3>{item.title}</h3>
              <p>{item.description}</p>
            </article>
          ))}
        </section>
      )}

      {message && <p>{message}</p>}
    </main>
  );
}

export default App;
