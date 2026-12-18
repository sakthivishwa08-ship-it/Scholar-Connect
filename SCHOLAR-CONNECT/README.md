# Scholar Connect

Scholar Connect is a scholarship discovery and application management platform for students and administrators.

## Technology stack

- Frontend: React.js, JavaScript, Vite, CSS3, React Router, Axios, Lucide React, Recharts
- Backend: Java, Spring Boot, Spring Data JPA, Spring Security, JWT (Phase 2)
- Database: SQL / MySQL (Phase 3)

## Phase 1 status

The React frontend is implemented with demo data and demo authentication. The Spring Boot and MySQL implementation are intentionally not connected yet.

**Demo authentication is not production-secure.** It stores only a role/name session in browser local storage.

## Run the frontend

```powershell
cd SCHOLAR-CONNECT/frontend
npm install
npm run dev
```

Open the local URL printed by Vite, normally `http://localhost:5173`.

## Project structure

- `frontend/` - React + Vite user interface
- `backend/` - Future Spring Boot API skeleton
- `database/` - Future MySQL schema, seeds, and migrations
- `api-contracts/` - OpenAPI and endpoint contract templates
- `documentation/` - Project documentation

## Demo routes

- `/` - Public landing page
- `/login` - Student or administrator account selection
- `/student/login` - Student demo login
- `/admin/login` - Administrator demo login
- `/signup` - Student demo registration
- `/student` - Student dashboard
- `/admin` - Administrator dashboard

Use any valid email and a password of at least 6 characters to enter demo accounts. Student signup opens the profile form; profile details are stored in browser local storage in demo mode. Scholarship eligibility is calculated locally from the saved percentage, income, gender, community and first-graduate fields.

## Frontend scripts

- `npm run dev` - Start Vite development server
- `npm run build` - Create a production build
- `npm run lint` - Run Oxlint
- `npm run preview` - Preview the production build

## Architecture handoff

The frontend route guards enforce role separation. API integration will be added in Phase 2 using Axios services and Spring Security JWT endpoints. Phase 3 will add MySQL JPA entities and migrations. Eligibility and recommendations remain demo services until their backend modules are implemented.
