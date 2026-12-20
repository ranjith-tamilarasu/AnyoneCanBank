BANKING PROJECT FRONTEND

Install location:
C:\Projects\BankingProject\web

1. Stop nothing: keep the Spring Boot backend running.
2. Extract this ZIP into C:\Projects\BankingProject\web.
   The package files (package.json, index.html, vite.config.js, src/) must be directly inside web.
3. Open a NEW VS Code terminal and run:
   cd C:\Projects\BankingProject\web
   npm.cmd install
   npm.cmd run dev
4. Open the Vite URL shown in terminal, normally:
   http://localhost:5173

Keep these running:
- PostgreSQL Docker container
- Spring Boot backend on port 8080
- React/Vite frontend on port 5173

The Vite development server proxies /api requests to http://localhost:8080.
No backend CORS change is required.

To create a production build:
   npm.cmd run build
Output is generated in web/dist.

This is a learning/demo interface, not a production banking application.
Demo transaction records do not move money or update balances.
