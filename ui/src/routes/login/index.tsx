import { component$, useSignal, $ } from '@builder.io/qwik';
import type { DocumentHead } from '@builder.io/qwik-city';
import "./login.css";


export default component$(() => {

    const username = useSignal('');
    const password = useSignal('');
    const retryCount = useSignal(0);

    const loginFormHandler = $(
        ()=>{
            if(username.value == "test" && password.value == "abcd1234"){
                window.location.assign("../home");
            }
            else{
                document.getElementById("errorInfo").style.display = "block";
                retryCount.value++;
            }
            if(retryCount.value > 2){
                document.getElementById("resetPasswordInfo").style.display = "block";
            }
        }
    )

    return(
        <div class="loginPageWrapper">
            <div class="column large4 medium8 small12 center">
                <form class="loginFormWrapper" preventdefault:submit onSubmit$={loginFormHandler}>
                    <p class="logo">
                        <span>i</span>
                        <span class="logoRed">n</span>
                        <span class="logoRed">v</span>
                        <span class="logoRed">r</span>
                        <span>z</span>
                        <br/>
                        <label>account entrypoint</label>
                    </p>
                    <br/><br/><br/>

                    <input type='text' placeholder='username' class='loginInput' onChange$={e => username.value = e.target.value} /><br/>
                    <input type='text' placeholder='password' class='loginInput' onChange$={e => password.value = e.target.value} /><br/>
                    <input type='submit' value='login' class="loginInput primary_blue" />

                    <p id="errorInfo">Login info didn't match, please recheck</p>
                    <p class="extraInfo">
                        <span>Don't have an invrz account? <a href='/signup'>Sign Up</a></span><br/>
                        <span id="resetPasswordInfo">Forgot password? <a href='/resetPassword'>Reset Here</a></span>
                    </p>
                </form>
            </div>
            <label>&copy; InVrz Media 2023</label>
        </div>
    );
});

export const head: DocumentHead = {
    title: 'InVrz Login',
    meta: [
      {
        name: 'description',
        content: 'Login to your InVrz account to use the suite of apps offered.',
      },
    ],
};