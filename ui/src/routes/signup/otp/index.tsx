import { component$, $, useSignal, useOnWindow } from '@builder.io/qwik';
import type { DocumentHead } from '@builder.io/qwik-city';
import "../signup.css";


export default component$(() => {

    const createCookie = $((name: string, value: string | number | boolean, days: number) => {
        let expires = "";
        
        if (days) {
          const date = new Date();
          date.setTime(date.getTime() + (days * 24 * 60 * 60 * 1000));
          expires = "; expires=" + date.toUTCString();
        }
        
        const cookieString = name + "=" + encodeURIComponent(value) + expires + "; path=/; SameSite=Lax";
        document.cookie = cookieString;
    })

    const userotp = useSignal('')
    const genotp = useSignal('')
    const otpExpiration = useSignal(0);

    const otpFormHandler = $(
        async () => {
            try{
                const currentTimestamp = new Date().getTime();
                if(currentTimestamp > otpExpiration.value){
                    document.getElementById("timeError").style.display = "block";
                    return;
                }
            
                if(userotp.value == genotp.value){
                    document.getElementById("dialog1").style.display = "block";
                    const data = sessionStorage.getItem('signupData');
                    //in case otp matches add user account to database with the generated unique usertoken
                    const request = await fetch("http://localhost:5000/server/validator/signup/adduser", {
                        method: 'POST',
                        headers: {
                            'Content-Type': 'application/json',
                        },
                        body: data
                    });
                    const response = await request.json();
                    if(response.body != "User not Added"){
                        document.getElementById("loadingMessage").innerText = "Account created successfully, redirecting now..."
                        const userData = response;
                        //add user token and user name in cookies
                        createCookie(userData.userCookieName, userData.username, 365);
                        createCookie(userData.tokenCookieName, userData.token, 365)
                        sessionStorage.removeItem("signupData");
                        window.open("../../home", "_self");
                    }
                }
                else{
                    document.getElementById("otpError").style.display = "block";
                }
            }catch(err){
                console.log(err);
            }
        }
    )

    const generateNewOTP = $(
        async () => {
            //get signup email
            const data = JSON.parse(sessionStorage.getItem("signupData"));
            const email = data.email;
            const request = await fetch('http://localhost:5000/server/validator/signup/otp', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({email: email})
            })
            const response = await request.json();
            if(!response){
                alert("Couldn't find the user check username/email id and retry again");
            }else{
                //add the expiry time and set otp to used for client verification
                const { otp, expiration } = response;
                genotp.value = otp;
                otpExpiration.value = expiration;
            }
        }
    )

    useOnWindow('load', $(async () => {
        //check if any user signup data is present in session if not redirect to signup page
        if(sessionStorage.getItem('signupData') == null){        
          window.open("../../signup", "_self");
        }
        else{
            await generateNewOTP();
        }
    }));

    return(
        <div class="signupPageWrapper">
            <div class="dialogue_container" id="dialog1"> 
                <div class="dialogue_box" id="dialog1"> 
                    <div class="dialogue_pane large12" style={{backgroundColor: "#0056af", color: "#fafafa"}}> 
                        <span class="dialogue_title">Loading</span>
                    </div> 
                    <div class="dialogue_content large12 middle">
                        <span id="loadingMessage">Processing your request please wait ...</span>
                    </div> 
                </div> 
            </div> 
            <div class="column large4 medium8 small12 center">
                <form class="signupFormWrapper" preventdefault:submit onSubmit$={otpFormHandler}>
                    <p class="logo">
                        <span>i</span>
                        <span class="logoRed">n</span>
                        <span class="logoRed">v</span>
                        <span class="logoRed">r</span>
                        <span>z</span>
                        <br/>
                        <label>two factor authentitactor</label>
                    </p>
                    <br/><br/><br/>

                    <input type='text' placeholder='OTP' class='signupInput' required onChange$={e => userotp.value = e.target.value} />
                    <p id="nameError" class="error">display name should contain minimum 4 characters, maximum 48 characters and should contain alphabets only</p><br/>

                    <input type='submit' value='verify' class="signupInput primary_blue" />

                    <p class="extraInfo">
                        <span>You should have received an OTP in your email inbox. Please enter the same and click on verify.</span><br/>
                    </p>
                    <p id="otpError" class="error">OTP Doesn't match with what was sent in the email.</p><br/>
                    <p id="timeError" class="error" onClick$={generateNewOTP}>OTP you have entered has expired. Click here to generate a new OTP</p><br/>
                </form>
            </div>
            <label>&copy; InVrz Media 2023</label>
        </div>
    );
});

export const head: DocumentHead = {
    title: 'InVrz 2FA',
    meta: [
      {
        name: 'description',
        content: 'Verify you have access to the email you have provided during the InVrz account signup',
      },
    ],
};

/*
                    <input type='text' placeholder='phone' class='signupInput' required onChange$={e => phone.value = e.target.value} />
                    <p id="uniquePhoneError" class="error">phone number already registered try something else</p>
                    <p id="phoneError" class="error">should be a valid Indian phone number</p><br/>

*/