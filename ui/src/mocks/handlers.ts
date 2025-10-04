  import { http, HttpResponse } from 'msw';

  export const handlers = [
    // 1. LOGIN → trigger magic link
    http.post('/api/login', async ({ request }) => {
      const req:any = await request.json();

      if (req.username === 'shivendrasaurav@gmail.com' || req.username === '7717726255' && req.password === 'password') {
        return HttpResponse.json({
          success: true,
          twofa: true,
          email: req.username,
          purpose: 'login',
          expiresIn: 900, // 15 minutes
          message: 'Magic link sent for login verification.',
        });
      }
      return HttpResponse.json({ success: false, message: 'Invalid credentials' }, { status: 401 });
    }),

    // 2. SIGNUP → trigger magic link
    http.post('/api/signup', async ({ request }) => {
      const req:any = await request.json();
      if (!req.email || !req.password) {
        return HttpResponse.json({ success: false, message: 'Missing fields' }, { status: 400 });
      }
      return HttpResponse.json({
        success: true,
        twofa: true,
        email: req.email,
        purpose: 'signup',
        expiresIn: 900,
        message: 'Magic link sent for signup verification.',
      });
    }),

    // 3. REQUEST MAGIC LINK
    http.post('/api/magic-link/send', async ({ request }) => {
      const req:any = await request.json();
      const user = req.user;
      const validEmail = (email:string) => {
        return email.includes('@')
      }
      const validPhoneNum = (phone:string) => {
        return phone.length===10 && /^\d+$/.test(phone)
      }
      const isValidEmail = validEmail(user);
      const isValidPhoneNum = validPhoneNum(user);
      console.log(isValidEmail, isValidPhoneNum)
      if(isValidEmail){
        return HttpResponse.json({
          status: 'success',
          message: 'Magic link sent to email.',
        });
      }
      if(isValidPhoneNum){
        return HttpResponse.json({
          status: 'success',
          message: 'Magic link sent to phone number.',
        });
      }
      return HttpResponse.json({ message: 'Invalid email or phone number' }, { status: 400 });
    }),

    // 4. VERIFY MAGIC LINK (token redemption)
    http.post('/api/magic-link', async ({ request }) => {
      const validateToken = (token:string) => {
        // replace with your validation logic
        console.log(token);
        return Math.random() > 0.2
      }
      const authHeader = request.headers.get('Authorization');

      if (authHeader && authHeader.startsWith("Bearer ") && authHeader.split(" ")[1]) {
        // validate token if valid remove token and return success
        const token = authHeader.split(" ")[1];
        const isTokenValid = validateToken(token);
        if (isTokenValid) return HttpResponse.json({
          message: 'User verified using twofa',
          token: 'some-random-access-token'
        });
      }

      // Mock decode
      const decoded = {
        email: 'verified@example.com',
        purpose: 'login',
        expiresAt: Date.now() + 5 * 60 * 1000, // token still valid
      };

      if (Date.now() > decoded.expiresAt) {
        return HttpResponse.json({ message: 'Magic link expired' }, { status: 401 });
      }

      return HttpResponse.json({
        accessToken: 'mocked-access-token-xyz',
        username: decoded.email,
        role: decoded.purpose === 'signup' ? 'new-user' : 'user',
        verified: true,
      });
    }),

    // Logout
    http.post('/api/logout', async ({ request }) => {
      const validateToken = (token:string) => {
        // replace with your validation logic
        console.log(token);
        return Math.random() > 0.2
      }
      const authHeader = request.headers.get('Authorization');

      if (authHeader && authHeader.startsWith("Bearer ") && authHeader.split(" ")[1]) {
        // validate token if valid remove token and return success
        const token = authHeader.split(" ")[1];
        const isTokenValid = validateToken(token);
        if (isTokenValid) return HttpResponse.json({
          message: 'User logged out successfully',
        });
      }

      return HttpResponse.json(
        { message: 'Invalid access token' },
        { status: 401 }
      );
    }),

    // Get user settings
    http.get('/api/user/getusersettings', async ({ request }) => {
      const validateToken = (token:string) => {
        // replace with your validation logic
        console.log(token);
        return Math.random() > 0.2
      }
      const authHeader = request.headers.get('Authorization');

      if (authHeader && authHeader.startsWith("Bearer ") && authHeader.split(" ")[1]) {
        // validate token if valid remove token and return success
        const token = authHeader.split(" ")[1];
        const isTokenValid = validateToken(token);
        if (isTokenValid) return HttpResponse.json({
              "avatarUrl" : "https://images.wallpapersden.com/image/download/wave-of-abstract-colors_a2tna2uUmZqaraWkpJRpaWVlrWdpa20.jpg",
              "isPasswordLess": true,
              "email": "shivendrasaurav@gmail.com",
              "password": "password",
              "name": "Shivendra Saurav",
              "phoneNum": "77xxxxx255"
        });
      }

      return HttpResponse.json(
        { message: 'Invalid access token' },
        { status: 401 }
      );
    }),

    // Set auth method
    http.post('/api/user/setauthmethod', async ({ request }) => {
      const validateToken = (token:string) => {
        // replace with your validation logic
        console.log(token);
        return Math.random() > 0.2
      }
      const authHeader = request.headers.get('Authorization');

      if (authHeader && authHeader.startsWith("Bearer ") && authHeader.split(" ")[1]) {
        // validate token if valid remove token and return success
        const token = authHeader.split(" ")[1];
        const isTokenValid = validateToken(token);
        if (isTokenValid){    
          const req:any = await request.json();
          const isPasswordLess = req.isPasswordLess;
          console.log(isPasswordLess);
          return HttpResponse.json({
          message: 'Auth method changed successfully',
          });
        }
      }

      return HttpResponse.json(
        { message: 'Invalid access token' },
        { status: 401 }
      );
    }),

    
  ];
