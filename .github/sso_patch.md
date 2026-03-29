SSO Implementation – Copilot Agent Instructions
==============================================

Objective:
- Implement OAuth2-style SSO (Authorization Code and Client Credentials).
- Add SsoApp and UserConnectedApp JPA models, controllers, services, and repositories.
- Add /oauth2/authorize and /oauth2/token endpoints integrated with existing login/2FA flows.
- Issue JWT access tokens with claims: sub, aud (clientId), iss, scope, exp, iat, jti, ver.
- Add JWKS endpoint for token validation by external apps.
- Add token introspection and revocation endpoints.
- Add PKCE support for public clients.

Guidelines:
- Reuse existing Tokenizer, PasswordEncoder, AuditLogService, RateLimiterService, Otpfier.
- Store client secret hashed with BCrypt. Return plain secret only once when creating the app.
- Validate redirect URIs by exact match.
- Protect token endpoint with client authentication (basic or form-post). For public clients, require PKCE.
- Use `AuthCode` entity with a random opaque code (cryptographically secure) and TTL 5 minutes. Mark used atomically.
- On token issuance, include `aud` = clientId and `scope` claim. Sign JWT using existing Tokenizer private key and TokenConfig TTL.
- Expose `.well-known/jwks.json` using Tokenizer public key(s).
- Add unit & integration tests:
  - App registration -> authorize -> token exchange -> access token validation (using jwks and Tokenizer.verify).
  - PKCE flows for public clients.
  - Revocation and introspection behavior.
- Add audit log events for app registration, code issuance, token issuance, token revocation, app link/unlink.

Deliverables (PR content):
1) New entities and repositories: `SsoApp`, `UserConnectedApp`, `AuthCode`, (optional) `RefreshToken`.
2) Services: `SsoAppService`, `SsoAuthService` (authorize, issueToken, introspect, revoke), `SsoClientService`.
3) Controllers: `SsoAppController` (admin/dev API), `SsoAuthController` (`/oauth2/*`).
4) Config changes: add `sso` permissions in SecurityConfig, add JWKS endpoint mapping.
5) Tests: integration test exercising full Authorization Code + PKCE + token verify flow.
6) Documentation: `docs/sso.md` outlining how third-party apps register and perform login.

Constraints:
- Do not log secrets or tokens in audit logs.
- Use existing rate limiting and audit logging utilities for sensitive endpoints.
- Keep backward compatibility for existing endpoints.

If uncertain about any names/paths, follow existing code conventions in the repo and wire new components through Spring boot auto-configuration and existing packages (app.invrz.accounts.*).

Commit message suggestion:
"feat(sso): add OAuth2-style SSO (client registration, auth code flow, token endpoint, JWKS, introspection, revocation)"
