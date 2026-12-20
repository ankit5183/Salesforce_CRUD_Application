
import React from "react";
import API_URL from "./Config";
import "./Login.css";

function Login() {

  const handleLogin = () => {
    window.location.href =
      `${API_URL}/oauth2/authorization/salesforce`;
  };

  return (
    <div className="login-container">
      <div className="login-card">
        <h1>Salesforce CRUD Application</h1>

        <p>Login to access your Salesforce records.</p>

        <button onClick={handleLogin}>
          Login with Salesforce
        </button>
      </div>
    </div>
  );
}

export default Login;
