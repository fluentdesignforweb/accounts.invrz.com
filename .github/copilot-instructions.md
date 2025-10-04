# AI Agent Instructions for accounts.invrz.com

## Project Overview
This is a secure authentication system with a React+TypeScript frontend and a Go backend. It supports multiple authentication methods:
- Password-based login with 2FA
- Magic link (passwordless) authentication
- Rate-limited account management

## Architecture

### Frontend (ui/)
- React + TypeScript + Vite
- Key features:
  - Multi-language support via `*.sls.ts` files
  - Route-based code organization with hooks pattern
  - MSW for API mocking during development
  - Patterns-UI for styling (https://invrz-patterns.netlify.app/)

### Backend
- Go + Gin framework
- JWT-based authentication
- Rate limiting at two levels:
  - Global: IP-based request limiting
  - Monthly: Action-specific limits (e.g., password changes)

## Key Patterns

### Frontend Patterns
1. Route Organization
```
routes/
  routeName/
    page.tsx          # Main component
    page.hooks.tsx    # Business logic and state
    page.scss         # Styles
    page.sls.ts       # Language strings
```

2. Authentication Flow:
- Login → 2FA verification → Home
- Signup → Email verification → Login
- Password change/Email change → 2FA revalidation

3. State Management:
- Local storage for auth tokens (`invrzAccessToken`)
- Route-specific hooks for local state
- Form validation in hooks (see `signup/page.hooks.tsx`)

### Backend Patterns
1. Middleware Chain:
```go
r.Use(middleware.GlobalRateLimiter())  // Applied to all routes
auth.Use(middleware.AuthMiddleware())   // Protected routes only
auth.Use(middleware.MonthlyRateLimiter("action_name"))  // Specific actions
```

2. Error Handling:
- HTTP 401: Invalid/expired tokens
- HTTP 429: Rate limit exceeded
- HTTP 400: Validation failures

## Common Tasks

### Adding a New Protected Route
1. Create route folder structure (see Routes Organization)
2. Add route to `App.tsx`
3. Add auth check in hooks:
```typescript
useEffect(() => {
  const isLoggedIn = await checkUserLoggedIn();
  if (!isLoggedIn) window.location.href = "/login";
}, []);
```

### Implementing Rate-Limited Actions
1. Backend: Apply monthly rate limiter:
```go
auth.POST("/user/action", 
  middleware.MonthlyRateLimiter("action_name"),
  controllers.HandleAction)
```

2. Frontend: Handle rate limit errors:
```typescript
if (response.status === 429) {
  // Show rate limit exceeded message
}
```

### Language Support
1. Create `page.sls.ts`:
```typescript
export default {
  languageCode: (code: string) => {
    return {
      "key": translations[code] || translations["en"]
    }
  }
};
```

2. Use in component:
```typescript
const languageCode = checkLocalLanguageCode();
setSlsData(sls.languageCode(languageCode));
```

## Best Practices
1. Security:
   - Always validate user input both client and server-side
   - Use rate limiting for sensitive operations
   - Apply proper auth checks on protected routes

2. Code Organization:
   - Keep business logic in hooks
   - Use TypeScript types for API responses
   - Follow existing naming conventions

## Testing
- Frontend: MSW handlers in `src/mocks/`
- Backend: Unit tests alongside implementation
- API tests: Validate rate limiting behavior

## Common Pitfalls
1. Token handling: Always include in Authorization header
2. Rate limiting: Remember to handle 429 responses
3. Form validation: Follow pattern in `signup/page.hooks.tsx`
