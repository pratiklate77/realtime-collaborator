import React from "react";

const Dashboard: React.FC = () => {
  return (
    <div>
      <h1>Dashboard</h1>

      <h2>Welcome back!</h2>

      <div>
        <div>
          <h3>Total Documents</h3>
          <p>12</p>
        </div>

        <div>
          <h3>Shared Documents</h3>
          <p>5</p>
        </div>

        <div>
          <h3>Recent Documents</h3>
          <p>8</p>
        </div>
      </div>

      <h2>Recent Documents</h2>

      <ul>
        <li>Project Design</li>
        <li>API Documentation</li>
        <li>Meeting Notes</li>
      </ul>

      <button>+ New Document</button>
    </div>
  );
};

export default Dashboard;
