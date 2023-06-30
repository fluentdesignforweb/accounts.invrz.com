import { component$, $, useSignal, useOnWindow } from '@builder.io/qwik';
import type { DocumentHead } from '@builder.io/qwik-city';
import "./signup.css";
import { checkLoggedIn } from '~/common/checkLoggedIn';


export default component$(() => {

    const name = useSignal('');
    const username = useSignal('');
    const email = useSignal('');
//    const phone = useSignal('');
    const password = useSignal('');
    const cnfpass = useSignal('');
    const dob = useSignal('');
    const userage = useSignal('');
    
    //============================================================= Validation Functions =============================================================//

    //function to check if name enterted fulfils the criteria
    const validateDisplayName = $(
        async () => {
            const regex = /^[a-zA-Z ]{4,48}$/;
            if(regex.test(name.value.trim())){
                return true;
            }
            return false;
        }
    )

    //function to validate if username given fulfils the criteria
    const validateUsername = $(
        async () => {
            const regex = /^[a-zA-Z0-9]{4,20}$/;
            if(regex.test(username.value.trim())){
                return true;
            }
            return false;
        }
    )

    //function to validate if email id is in correct format
    const validateEmailFormat = $(
        async () => {
            const regex = /^[\w-.]+@([\w-]+\.)+[\w-]{2,4}$/;
            if(regex.test(email.value.trim())){
                return true;
            }
            return false;
        }
    )

    //function to validate if phone number is in correct format
    /*
    const validatePhoneFormat = $(
        async () => {
            const regex = /^\d{10}$/;
            if(regex.test(phone.value.trim())){
                return true;
            }
            return false;
        }
    )
    */

    //function to validate if password follows all requirements
    const validatePassword = $(
        async () => {
            const regex = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[~`!@$%^&*()_+{}|<>\-=?[\];/\\])(?!.*['":;[\]]).{6,30}$/;
            if(regex.test(password.value.trim())){
                return true;
            }
            return false;
        }
    )

    //function to validate if confirm password matches password
    const validateConfirmPassword = $(
        async () => {
            if(password.value.trim() === cnfpass.value.trim()){
                return true;
            }
            return false;
        }
    )

    //function to check if user is over 13 years of age
    const validateAge = $(
        async () => {
            const today = new Date();
            const birthDate = new Date(dob.value);
            let age = today.getFullYear() - birthDate.getFullYear();
            const monthDiff = today.getMonth() - birthDate.getMonth();
            if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < birthDate.getDate())) {
              age--;
            }
            if (age < 13) {
              return false;
            }
            userage.value = age.toString();
            return true;
        }
    )

    //function to check if all validations are successful and returns bool value
    const checkValidations = $(
        async () => {
            let count = 0;
            if(await validateDisplayName()){
                document.getElementById("nameError").style.display = "none";
                count++;
            }else{
                document.getElementById("nameError").style.display = "block";
            }

            if(await validateUsername()){
                document.getElementById("usernameError").style.display = "none";
                count++;
            }else{
                document.getElementById("usernameError").style.display = "block";
            }

            if(await validateEmailFormat()){
                document.getElementById("emailError").style.display = "none";
                count++;
            }else{
                document.getElementById("emailError").style.display = "block";
            }

            /*
            if(await validatePhoneFormat()){
                document.getElementById("phoneError").style.display = "none";
                count++;
            }else{
                document.getElementById("phoneError").style.display = "block";
            }
            */

            if(await validatePassword()){
                document.getElementById("passwordError").style.display = "none";
                count++;
            }else{
                document.getElementById("passwordError").style.display = "block";
            }

            if(await validateConfirmPassword()){
                document.getElementById("cnfpassError").style.display = "none";
                count++;
            }else{
                document.getElementById("cnfpassError").style.display = "block";
            }
            
            if(await validateAge()){
                document.getElementById("ageError").style.display = "none";
                count++;
            }else{
                document.getElementById("ageError").style.display = "block";
            }

            if(count == 6){
                return true;
            }
            else{
                return false;
            }
        }
    )

    //============================================================= Validation Functions =============================================================//

    const signupFormHandler = $(
        async () => {
            try{
                const isValid = await checkValidations();
                if(isValid){
                    //add user inputted data to sessionstorage to use later
                    const userData = {
                        "name" : name.value,
                        "username" : username.value,
                        "email": email.value,
                        "password": password.value,
                        "age": userage.value
                    }
                    sessionStorage.setItem('signupData', JSON.stringify(userData));
                    window.open("./otp", "_self");
                }
            }catch(err){
                console.log(err);
            }
        }
    )

    useOnWindow('load', $(async () => {
        const username = await checkLoggedIn();
        if(username != "not logged in"){
            window.open("../home", "_self");
        }
    }));

    return(
        <div class="signupPageWrapper">
            <div class="column large4 medium8 small12 center">
                <form class="signupFormWrapper" preventdefault:submit onSubmit$={signupFormHandler}>
                    <p class="logo">
                        <span>i</span>
                        <span class="logoRed">n</span>
                        <span class="logoRed">v</span>
                        <span class="logoRed">r</span>
                        <span>z</span>
                        <br/>
                        <label>account creator</label>
                    </p>
                    <br/><br/><br/>

                    <input type='text' placeholder='display name' class='signupInput' required onChange$={e => name.value = e.target.value} />
                    <p id="nameError" class="error">display name should contain minimum 4 characters, maximum 48 characters and should contain alphabets only</p><br/>

                    <input type='text' placeholder='username' class='signupInput' required onChange$={e => username.value = e.target.value} />
                    <p id="uniqueUserError" class="error">username already exists try something else</p>
                    <p id="usernameError" class="error">username should contain minimum 4 characters, maximum 24 characters and should be contain only alphabets and numbers</p><br/>

                    <input type='email' placeholder='email' class='signupInput' required onChange$={e => email.value = e.target.value} />
                    <p id="uniqueEmailError" class="error">email address already registered try something else</p>
                    <p id="emailError" class="error">should be a valid email address</p><br/>



                    <input type='password' placeholder='password' class='signupInput' required onChange$={e => password.value = e.target.value} />
                    <p id="passwordError" class="error">password length should be between 6 and 32 characters, should use atleast one uppercase letter, one lowercase letter, one number and one safe special character</p><br/>

                    <input type='password' placeholder='confirm password' class='signupInput' required onChange$={e => cnfpass.value = e.target.value} />
                    <p id="cnfpassError" class="error">confirm password should match the input from password</p><br/>

                    <input type='date' placeholder='date of birth' class='signupInput' required onChange$={e => dob.value = e.target.value} />
                    <p id="ageError" class="error">you should be older than 13 to make an InVrz account</p><br/>

                    <input type='submit' value='get otp' class="signupInput primary_blue" />

                    <p class="extraInfo">
                        <span>Already have an invrz account? <a href='/login'>Login</a></span><br/>
                    </p>
                </form>
            </div>
            <label>&copy; InVrz Media 2023</label>
        </div>
    );
});

export const head: DocumentHead = {
    title: 'InVrz Signup',
    meta: [
      {
        name: 'description',
        content: 'Signup for your InVrz account to use the suite of apps offered.',
      },
    ],
};

/*
                    <input type='text' placeholder='phone' class='signupInput' required onChange$={e => phone.value = e.target.value} />
                    <p id="uniquePhoneError" class="error">phone number already registered try something else</p>
                    <p id="phoneError" class="error">should be a valid Indian phone number</p><br/>

*/