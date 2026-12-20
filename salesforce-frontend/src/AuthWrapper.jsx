
import { useEffect, useState } from "react";
import API_URL from "./Config";
import Login from "./Login";
import App from "./App";

function AuthWrapper() {

  const [authenticated, setAuthenticated] = useState(false);
  const [loading, setLoading] = useState(true);

  useEffect(() => {

    fetch(`${API_URL}/api/auth/status`, {
      credentials: "include"
    })
      .then(response => {
        setAuthenticated(response.ok);
      })
      .catch(() => {
        setAuthenticated(false);
      })
      .finally(() => {
        setLoading(false);
      });

  }, []);

  if (loading) {
    return <h2>Checking authentication...</h2>;
  }

  return authenticated ? <App /> : <Login />;
}

export default AuthWrapper;
