## Basic User Settings Page 
- Change email/password [x]
- Switch to password-less [x]
- Enable/disable 2FA [x]
- Logout from all devices [x]
- Set avatar [x]
- Logout button [x]

## Token Type Determines Expiry
- Ultra short term tokens (eg password reset)
- Short term tokens (eg secure operations)
- Long term tokens (eg login token, sso token)
- Ultra long term tokens (eg remember device)
- Magic link token
- Refresh token

## PSQL Connection Command
psql -h localhost -p 5432 -U invrzuser -d accountsdb
\x
SELECT
    user_id,
    email,
    phone,
    password,
    name,
    age,
    LEFT(profile_picture_url, 50) AS profile_picture_preview,
    is_passwordless,
    usertype,
    version,
    verified,
    activated,
    phone_verified,
    referral_code,
    connected_app_ids,
    created_at,
    last_login_at
FROM users;
