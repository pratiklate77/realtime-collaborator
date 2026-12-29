import React, { useState } from "react";
import { Form, useNavigate } from "react-router-dom";

const API_BASE_URL = "http://localhost:8080";

const Login: React.FC = () => {
  const [email, setEmail] = useState<string>("");
  const [password, setPassword] = useState<string>("");
  const [error, setError] = useState<string | null>(null);
  const [isloading, setIsloading] = useState(false);
  const navigate = useNavigate();

  const handleSubmit = async (event: React.FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setError(null);
    setIsloading(true);

    console.log("Email:", email);
    console.log("Password:", password);

    try {
      const response = await fetch("http://localhost:8080/api/auth/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ email, password }),
      });

      if (!response.ok) {
        setError("Invalid credentials. Please check your email and password.");
        const message = await response.text();
        throw new Error(message || `Login failed (${response.status})`);
        return;
      }

      const data: { token?: string } = await response.json();
      if (data.token) {
        localStorage.setItem("accessToken", data.token);
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : "Network Error ");
    } finally {
      setIsloading(false);
    }
  };

  return (
    <div>
      <h2>Login</h2>

      <form onSubmit={handleSubmit}>
        <div>
          <label>Email:</label>
          <input
            type="email"
            value={email}
            onChange={(event) => setEmail(event.target.value)}
            placeholder="Enter your email"
          />
        </div>

        <div>
          <label>Password:</label>
          <input
            type="password"
            value={password}
            onChange={(event) => setPassword(event.target.value)}
            placeholder="Enter your password"
            required
          />
        </div>

        <button type="submit" disabled={isloading}>
          {isloading ? "Signing in... " : "Login"}
        </button>

        {error && (
          <div
            role="alert"
            style={{
              marginTop: "0.75rem",
              padding: "0.75rem 1rem",
              border: "1px solid #dc2626",
              backgroundColor: "#fef2f2",
              color: "#991b1b",
              borderRadius: "6px",
            }}
          >
            <strong>Sign-in error:</strong> {error}
          </div>
        )}
      </form>
      <p>
        don't have an account ?
        <button onClick={() => navigate("/register")}> Register </button>
      </p>
    </div>
  );
};

export default Login;
