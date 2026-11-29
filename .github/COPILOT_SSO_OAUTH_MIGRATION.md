# 🧠 Copilot Task Plan — OAuth2 + OIDC Migration (INVRZ)

## 🎯 Goal

Migrate from custom JWT (`Tokenizer`) to **OAuth2 + OpenID Connect** using
**Spring Authorization Server**, while preserving:

* Existing login/signup flows
* OTP + magic link 2FA
* Redis + rate limiting + audit logging

---

# 🗂️ Execution Strategy

* Do **NOT remove existing token system yet**
* Introduce OAuth in parallel
* Migrate gradually
* Each task must compile and pass tests before moving forward

---

# ✅ TASK 0 — Pre-check (Read Only)

**Copilot Instructions:**

* Scan project structure
* Identify:

  * SecurityConfig
  * Tokenizer
  * Login flow (where JWT is issued)
  * UserModel
* Do not modify anything

---

# ✅ TASK 1 — Add OAuth Dependency

### Action:

Add to `pom.xml`:

```xml
<dependency>
  <groupId>org.springframework.security</groupId>
  <artifactId>spring-security-oauth2-authorization-server</artifactId>
  <version>1.2.1</version>
</dependency>
```

### Validation:

* Project builds successfully

---

# ✅ TASK 2 — Basic Authorization Server Config

### Create file:

```
config/OAuth2AuthorizationServerConfig.java
```

### Add:

```java
@Configuration
@EnableWebSecurity
public class OAuth2AuthorizationServerConfig {

    @Bean
    public SecurityFilterChain authServerSecurityFilterChain(HttpSecurity http) throws Exception {
        OAuth2AuthorizationServerConfiguration.applyDefaultSecurity(http);
        return http.build();
    }
}
```

### Validation:

* App starts
* `/oauth2/authorize` endpoint exists

---

# ✅ TASK 3 — Register Test Client

### Add bean:

```java
@Bean
public RegisteredClientRepository registeredClientRepository() {
    RegisteredClient client = RegisteredClient.withId(UUID.randomUUID().toString())
        .clientId("test-client")
        .clientSecret(passwordEncoder.encode("secret"))
        .redirectUri("http://localhost:3000/callback")
        .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
        .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
        .scope("openid")
        .scope("profile")
        .build();

    return new InMemoryRegisteredClientRepository(client);
}
```

### Validation:

* No runtime errors
* Client loads correctly

---

# ✅ TASK 4 — JWT Signing Keys (CRITICAL)

### Add:

```java
@Bean
public JWKSource<SecurityContext> jwkSource() {
    RSAKey rsaKey = generateRsaKey();
    JWKSet jwkSet = new JWKSet(rsaKey);
    return (selector, context) -> selector.select(jwkSet);
}
```

### Also implement:

* `generateRsaKey()` helper

### Validation:

* `/oauth2/jwks` returns keys

---

# ✅ TASK 5 — Connect Existing Login → Spring Security

### Modify login success logic:

After user + 2FA success:

```java
Authentication auth = new UsernamePasswordAuthenticationToken(
    user,
    null,
    authorities
);

SecurityContextHolder.getContext().setAuthentication(auth);
```

### DO NOT remove existing JWT logic yet

### Validation:

* User is authenticated in Spring context

---

# ✅ TASK 6 — Enable OAuth Login Flow

### Configure:

```java
http
  .formLogin(form -> form
      .loginPage("/api/login")
      .permitAll()
  );
```

OR create custom success handler if needed.

### Validation:

* Visiting `/oauth2/authorize` redirects to login

---

# ✅ TASK 7 — Token Customization (Replace Tokenizer Logic)

### Add:

```java
@Bean
public OAuth2TokenCustomizer<JwtEncodingContext> tokenCustomizer() {
    return context -> {
        Object principal = context.getPrincipal().getPrincipal();

        if (principal instanceof UserModel user) {
            context.getClaims().claim("userId", user.getUserId());
            context.getClaims().claim("email", user.getEmail());
            context.getClaims().claim("version", user.getVersion());
        }
    };
}
```

### Validation:

* JWT contains custom claims

---

# ✅ TASK 8 — Test Full OAuth Flow

### Test manually:

1. Open:

```
/oauth2/authorize?client_id=test-client&redirect_uri=http://localhost:3000/callback&response_type=code&scope=openid
```

2. Login via existing flow

3. Redirect should return:

```
callback?code=...
```

4. Exchange:

```
POST /oauth2/token
```

### Validation:

* access_token returned
* JWT valid

---

# ✅ TASK 9 — Disable Direct JWT Return (Soft)

### Modify:

* LoginResponse
* SignupResponse

### Change:

* DO NOT return auth token directly
* Return flag: `oauth_required=true`

### Validation:

* Frontend must use OAuth flow

---

# ✅ TASK 10 — Replace Tokenizer Usage

### Gradually:

* Remove calls to:

```java
Tokenizer.generateToken()
```

### Keep only:

* Utility logic if needed

### Validation:

* No direct JWT issuance remains

---

# ✅ TASK 11 — Prepare for DB-backed Clients

### Replace:

```java
InMemoryRegisteredClientRepository
```

### With:

* JPA-backed repository using `SsoApp`

(Do NOT implement fully yet, just prepare structure)

---

# ✅ TASK 12 — Add Scopes

### Define:

* openid
* profile
* email

### Ensure:

* scopes validated per client

---

# ✅ TASK 13 — Audit + Rate Limit OAuth Endpoints

Apply to:

* `/oauth2/authorize`
* `/oauth2/token`

Use:

* existing `RateLimiterService`
* existing `AuditLogService`

---

# 🚫 DO NOT DO (Important)

* Do NOT delete Tokenizer immediately
* Do NOT break existing login flow
* Do NOT mix OAuth tokens with old tokens
* Do NOT skip testing `/authorize → /token`

---

# 🧱 Final Outcome

After all tasks:

You will have:

* Full OAuth2 Authorization Server
* OpenID Connect ready
* “Login with INVRZ” capability
* Clean separation of:

  * Authentication (your system)
  * Authorization (OAuth)

---