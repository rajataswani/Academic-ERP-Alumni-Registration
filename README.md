# Academic ERP — Alumni Registration (8.2)
MT2026077 | ESD individual mini project

React + Spring Boot 3.5 + JDBC + SQL + Google OIDC/OAuth2 and server-side RBAC. JDBC was selected for straightforward deployment; if your class mandates JPA/ORM entities, adapt this implementation before submission. The reference ERP database schema was not supplied; the SQL here is provisional. H2 persistent file database for local demo, PostgreSQL for deployment. No real student records included.

## 1. Configure Google
In Google Cloud Console, create a project, configure Google Auth Platform branding/audience (External, Testing), add two different Google emails as test users, create a Web application OAuth client. Add authorized redirect URI `http://localhost:8080/login/oauth2/code/google`. For deployment add `https://YOUR-HOST/login/oauth2/code/google` too. Copy client ID and secret. Do not publish secrets.

## 2. Local on macOS
Install Homebrew first if needed (https://brew.sh). Then:
```sh
brew install openjdk@21 maven node
export JAVA_HOME=$(/usr/libexec/java_home -v 21 2>/dev/null || echo "$(brew --prefix openjdk@21)/libexec/openjdk.jdk/Contents/Home")
export PATH="$JAVA_HOME/bin:$PATH"
cd alumni-erp
export GOOGLE_CLIENT_ID='your-id'
export GOOGLE_CLIENT_SECRET='your-secret'
export ADMIN_EMAIL='your-admin@gmail.com'
cd frontend
npm install
npm run build
cd ..
cp -R frontend/dist/. src/main/resources/static/
mvn spring-boot:run
```
Open http://localhost:8080. Keep terminal running. Local DB persists in `data/`.

## 3. Demo sequence
1. Sign in with admin email. Create academic record ID 1, roll MT2023001, name Demo Graduate, year 2025, degree M.Tech CSE, verified email = your OTHER Google email.
2. Sign out. Sign in with the other email (use another browser profile if necessary).
3. Search Demo Graduate, 2025. Select record. Add valid contact email, phone (e.g. 9876543210), education (PhD, Demo University, 2026), two jobs (Google, Engineer, 2025, blank end year; Microsoft, Intern, 2024, 2025). Submit.
4. Sign out then back in as admin and refresh registered alumni; record should appear.
5. Normal user: search nonexistent name (no matches), try invalid phone (400), unknown organisation via API (400), repeat registration (409), visit `/api/admin/alumni` (403). Logged-out `/api/me` should be 401. Wrong email cannot claim another student's record (403 on direct POST).
6. For repeated clean local demos only, stop server and remove `data/` (this destroys local data). Never reset production data accidentally.

## 4. GitHub
Create an empty repository on GitHub. In this folder:
```sh
git init
git add .
git commit -m 'Implement alumni registration use case 8.2'
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/YOUR_REPO.git
git push -u origin main
```
Ensure evaluator has access. No secrets in source or commits. Freeze repository before deadline.

## 5. Deployment (Docker + PostgreSQL)
Use a Docker-capable service such as Render. Create a persistent PostgreSQL database and a Docker web service connected to your GitHub repo. Set GOOGLE_CLIENT_ID, GOOGLE_CLIENT_SECRET, ADMIN_EMAIL, DB_URL (`jdbc:postgresql://HOST:5432/DBNAME`, add provider-required SSL options), DB_USER, DB_PASSWORD as service environment variables. Use the provider's actual hostname and database credentials. Do not paste a `postgres://` URL into DB_URL; JDBC needs `jdbc:postgresql://`. The Dockerfile builds React and Spring Boot into one service. Use `/` as health check. Add deployed HTTPS OAuth redirect URI in Google Console. Verify both accounts on deployed URL and repeat demo sequence. Provider pricing, free tier, and dashboard details can change; local demo is fallback. No live deployment has been performed.

## 6. Design and limitations
Students 1 — 0..1 Alumni; Alumni 1 — many Education; Alumni 1 — many Employment; Organisation 1 — many Employment. OAuth subject uniquely identifies registered alumni; admin role configured by verified Google email. Academic records restricted to verified matching email. SQL scripts run on startup. Organisation master list seeded. Current employment has null end year. Admin can seed graduate records and inspect alumni. No unrelated ERP modules. No report included by request. Verify against actual ERP schema and class backend requirements before final submission. Never commit after deadline.
