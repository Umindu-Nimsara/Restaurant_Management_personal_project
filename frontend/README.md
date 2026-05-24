# 🍽️ Restaurant Management System - Frontend

Beautiful React.js frontend with JWT authentication, role-based access control, and modern UI.

## Features

✅ **Authentication System**
- Login with JWT tokens
- User registration
- Auto-logout on token expiration
- Remember me functionality

✅ **Protected Routes**
- Route guards for authenticated users
- Role-based access control (ADMIN, CHEF, WAITER)
- Access denied pages

✅ **Role-Based Dashboards**
- Admin dashboard with full system access
- Chef dashboard for kitchen operations
- Waiter dashboard for customer service

✅ **Modern UI/UX**
- Gradient backgrounds
- Smooth animations
- Responsive design
- Loading states
- Error handling

## Tech Stack

- **React** 18.2.0
- **React Router** 6.20.0 - Routing
- **React Hook Form** 7.48.2 - Form validation
- **Axios** 1.6.2 - HTTP client
- **JWT Decode** 4.0.0 - Token decoding

## Quick Start

### Prerequisites

- Node.js 16+ installed
- Backend running on http://localhost:8080

### Installation

```bash
# Install dependencies
npm install

# Start development server
npm start
```

Frontend will run on: **http://localhost:3000**

### Login Credentials (Demo)

```
ADMIN:
  Username: admin
  Password: Admin@123

CHEF:
  Username: chef
  Password: Chef@123

WAITER:
  Username: waiter
  Password: Waiter@123
```

## Project Structure

```
src/
├── components/
│   └── ProtectedRoute.jsx      # Route protection
├── config/
│   └── axiosConfig.js          # Axios + JWT interceptor
├── context/
│   └── AuthContext.js          # Global auth state
├── pages/
│   ├── LoginPage.jsx           # Login form
│   ├── RegisterPage.jsx        # Registration
│   └── Dashboard.jsx           # Role-based dashboard
├── services/
│   └── authService.js          # Auth API calls
└── App.jsx                     # Main app + routes
```

## Routes

| Path | Access | Description |
|------|--------|-------------|
| `/login` | Public | Login page |
| `/register` | Public | Registration page |
| `/dashboard` | Protected | Role-based dashboard |
| `/admin/users` | ADMIN only | User management |
| `/inventory` | ADMIN, CHEF | Inventory management |
| `/reservations` | ADMIN, WAITER | Reservations |

## Authentication Flow

1. User logs in with credentials
2. Backend returns JWT token
3. Token stored in localStorage
4. Token automatically added to all API requests
5. Auto-logout when token expires

## Role-Based Access

```javascript
// In components
import { useAuth } from './context/AuthContext';

function MyComponent() {
  const { hasRole } = useAuth();
  
  return (
    <div>
      {hasRole('ADMIN') && <AdminFeature />}
      {hasRole('CHEF') && <ChefFeature />}
    </div>
  );
}
```

```javascript
// In routes
<ProtectedRoute requiredRole="ADMIN">
  <AdminPanel />
</ProtectedRoute>

<ProtectedRoute requiredRoles={['ADMIN', 'CHEF']}>
  <Inventory />
</ProtectedRoute>
```

## Available Scripts

```bash
# Start development server
npm start

# Build for production
npm run build

# Run tests
npm test

# Eject from Create React App
npm run eject
```

## Environment Variables

Create `.env.local` for configuration:

```env
REACT_APP_API_URL=http://localhost:8080/api
```

## Features in Detail

### Form Validation

Using React Hook Form for client-side validation:
- Username: 3-50 characters
- Email: Valid format
- Password: Minimum 6 characters
- Role selection: Required

### JWT Token Management

- Stored in localStorage
- Automatically added to request headers
- Decoded to check expiration
- Auto-logout when expired

### Protected Routes

```javascript
// Any authenticated user
<ProtectedRoute>
  <Dashboard />
</ProtectedRoute>

// Specific role
<ProtectedRoute requiredRole="ADMIN">
  <AdminPanel />
</ProtectedRoute>

// Multiple roles
<ProtectedRoute requiredRoles={['ADMIN', 'CHEF']}>
  <Inventory />
</ProtectedRoute>
```

## Security Best Practices

⚠️ **Current Implementation**:
- JWT in localStorage (vulnerable to XSS)
- Client-side role checking

🔒 **Production Recommendations**:
- Use httpOnly cookies for tokens
- Implement refresh token rotation
- Add CSRF protection
- Server-side authorization checks

## API Integration

Frontend expects these backend endpoints:

```
POST /api/auth/login
POST /api/auth/register
POST /api/auth/refresh (optional)
```

## Troubleshooting

**CORS Issues**:
- Add proxy in package.json: `"proxy": "http://localhost:8080"`
- Or configure CORS in Spring Boot backend

**401 Errors**:
- Check if backend is running
- Verify token in localStorage
- Check axios interceptor configuration

**Protected Routes Not Working**:
- Ensure AuthProvider wraps App
- Check useAuth() usage
- Verify routes are inside Router

## Documentation

See `FRONTEND_AUTH_DOCUMENTATION.md` for complete documentation.

## License

MIT License

---

**Made with ❤️ for Restaurant Management**
