import { component$, $, useSignal, useOnWindow } from '@builder.io/qwik';
import type { DocumentHead } from '@builder.io/qwik-city';
import "../signup.css";


export default component$(() => {

    const userotp = useSignal('')
    const genotp = useSignal('')

    const generateOTP = $(
        () => {
            let otp = Math.random()*1000000;
            otp = Math.floor(otp);
            console.log(otp);
            genotp.value = otp.toString();
        }
    )

    const checkOTP = $(
        async () =>{
            if(userotp.value == genotp.value){
                alert("correct otp")
                return true;
            }
            alert("wrong otp")
            return false;
        }
    )

    const otpFormHandler = $(
        async () => {
            try{
                const isValid = await checkOTP();
                if(isValid){
                    const data = sessionStorage.getItem('signupData');
                    const jsonData = JSON.parse(data);
                    console.log(jsonData);
                }
            }catch(err){
                console.log(err);
            }
        }
    )

    useOnWindow('load', $(() => {
        generateOTP();
    }));

    return(
        <div class="signupPageWrapper">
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