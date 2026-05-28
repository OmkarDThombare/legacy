# Digital Legacy Platform - Angular 17 Frontend

Welcome to the **Digital Legacy Platform** frontend. This is a secure, responsive, and modern Angular 17 application built using standalone components, state-of-the-art glassmorphism aesthetics, dynamic dark/light theme engines, and robust reactive forms. It connects with the Spring Boot backend to secure digital vaults, nominees, heartbeats, and succession workflow.

---

## 📂 Project Directory Structure

```text
frontend/src/app/
├── core/
│    ├── guards/
│    │    ├── auth.guard.ts           # Route guard protecting private endpoints
│    │    └── role.guard.ts           # Role-based route guard checking role privileges
│    ├── interceptors/
│    │    └── jwt.interceptor.ts      # HttpInterceptor appending Bearer token header
│    ├── services/
│    │    ├── asset.service.ts        # Handles vault files, credentials, and release CRUDs
│    │    ├── audit.service.ts        # Admin logs fetching service
│    │    ├── auth.service.ts         # Handles registration, login state signals, and profile updates
│    │    ├── heartbeat.service.ts    # Manages heartbeat check-ins and log history
│    │    ├── nominee.service.ts      # Handles nominator requests and verification flows
│    │    ├── notification.service.ts # Real-time alerts count and center state signal
│    │    ├── succession.service.ts   # Nominee claims, voting, and admin claims execution
│    │    └── theme.service.ts        # Light/Dark mode reactive signal theme toggle
│    └── models/
│         ├── auth.model.ts           # Interfaces mapping auth API DTO contracts
│         └── platform.model.ts       # Interfaces mapping assets, nominees, and claims DTOs
├── layouts/
│    └── dashboard-layout/            # Responsive sidebar shell layout with top navbar
├── shared/
│    └── components/
│         ├── navbar/                 # Sticky glassmorphic top navbar (profile, dark mode, alert count)
│         └── sidebar/                # Collapsible dynamic navigation links filtered by user roles
└── pages/
     ├── auth/
     │    ├── login/                  # Glowing gradient login form with robust validators
     │    └── register/               # Interactive wizard registration including heartbeat configs
     ├── dashboard/                   # Dynamic widgets, custom check-in health logs, and test backdating
     ├── assets/
     │    └── asset-vault/            # Vault grids, credential masking toggles, and secure modal form
     ├── nominees/
     │    └── nominees/               # Nominee requests grids, NOC uploads, and admin reject overlays
     ├── succession/
     │    └── succession-dashboard/   # Inherited vault downloads, voting progress bars, and execution panels
     ├── notifications/
     │    └── notifications/          # Alert lists sorted by read status, unread badge counters
     └── admin/
          ├── users/                  # Grid/list of database users, simulation shift modal
          └── audit-logs/             # Paginated system audit trails grid with query filters
```

---

## 🛠️ Technology Stack

- **Framework**: Angular 17.3 (Standalone Component Architecture)
- **Programming Language**: TypeScript
- **Styling**: Tailwind CSS v3, PostCSS, Vanilla Custom CSS
- **Component Kit**: Angular Material 17
- **Alert Notifications**: ngx-toastr 18
- **Utilities**: jwt-decode (Checking token integrity and expirations)
- **State Management**: Reactive signals and computed fields for reactive user sessions

---

## 🚀 Quick Setup Instructions

### Prerequisites
Make sure you have [Node.js](https://nodejs.org/) (v18 or v20 recommended) and the [Angular CLI](https://angular.io/cli) installed globally.

### 1. Install Dependencies
Run the installation command using `--legacy-peer-deps` to automatically align peer package trees:
```bash
npm install --legacy-peer-deps
```

### 2. Configure API Mappings
The Angular development client uses environmental configurations to point to the Spring Boot REST server. If the backend serves on another port, update the `apiUrl` value inside the configuration files:
- `src/environments/environment.development.ts`
- `src/environments/environment.ts`

Default endpoint configuration:
```typescript
export const environment = {
  production: false,
  apiUrl: 'http://localhost:8080/api'
};
```

### 3. Run Development Server
Start the client server by running:
```bash
npm start
```
Once initialized, navigate your browser to `http://localhost:4200/`.

### 4. Build for Production
To bundle static optimized deployment files inside the `dist/` directory, compile the application using:
```bash
npm run build
```

---

## 🔑 Test Credentials & Account Roles

The platform contains three dedicated user roles which govern route guards and dashboard layouts. Seed data or direct registers can be used:

### 1. System Administrator
- **Email**: `admin@legacy.com`
- **Password**: `admin123`
- **Privileges**: View all platform users, monitor comprehensive system audit logs, verify/approve successor nominee addition requests, and review/execute succession claim death certificates. Exposes the **Heartbeat Expiration Simulator** widget to backdate check-in times for test scenarios.

### 2. Asset Owner (User)
- **Email**: Register a new user with role **User**
- **Privileges**: Secure password credentials in the Vault, upload legacy document attachments, select execution rules (TRANSFER payload or DELETE payload on succession), request approved successors, check-in to trigger manual heartbeats, and view real-time safety count-downs.

### 3. Successor (Nominee)
- **Email**: Register a new user with role **Nominee**
- **Privileges**: Monitor assigned active nomination details, file death verification claims in the event of an owner's passing, vote to approve/reject claims in nominee consensus pools, and safely unlock/download inherited payloads from the **Inherited Vault Assets** widget upon claim approval.

---

## 🔌 API Integration Notes

- **JWT Authentication**: Login calls receive a signed token which is cached locally. The `JwtInterceptor` intercepts outgoing HTTP actions to append the token as `Authorization: Bearer <token>`.
- **Auto-Login**: On client bootstrap, `AuthService` parses local storage. If a token is active and valid, it decodes user claims and maps active roles.
- **Multiparts File Upload**: Both Nominee Requests (NOC) and Succession Claims (Death Certificates) perform multiform file uploads.
- **Secure Credentials Masking**: Sensitive vault entries remain fully masked as bullets in the list. The owner (or claimant nominee upon release) can securely reveal the credentials via local event visibility togglers.
