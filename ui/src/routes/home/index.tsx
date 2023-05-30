import { component$, $, useOnWindow } from '@builder.io/qwik';
import type { DocumentHead } from '@builder.io/qwik-city';
import "./home.css";


export default component$(() => {

    const getCookie = $(async (cname: string) => {
        const name = cname + "=";
        const decodedCookie = decodeURIComponent(document.cookie);
        const ca = decodedCookie.split(';');
        for(let i = 0; i <ca.length; i++) {
          let c = ca[i];
          while (c.charAt(0) == ' ') {
            c = c.substring(1);
          }
          if (c.indexOf(name) == 0) {
            return c.substring(name.length, c.length);
          }
        }
        return "";
    });

    const logOut = $(
        async () => {
            const getCookieRequest = await fetch('http://localhost:5000/server/validator/persistent/getcookienames', {
                method: "POST",
                headers: {
                    'Content-Type': 'application/json',
                }
            });
            const getCookieResponse = await getCookieRequest.json();

            
            //remove tokens from server
            const username = await getCookie(getCookieResponse.userCookieName);
            const token = await getCookie(getCookieResponse.tokenCookieName);

            const removeTokenBody = {
                username: username,
                token: token
            }

            const removeTokenRequest = await fetch('http://localhost:5000/server/validator/persistent/removeTokens', {
                method: "POST",
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify(removeTokenBody)
            });
            const removeTokenResponse = await removeTokenRequest.json();

            //remove cookies from client
            if(removeTokenResponse[0] == "logged out" || removeTokenResponse[0] == "token error"){
                document.cookie = getCookieResponse.userCookieName + "=; expires=Thu, 01 Jan 1970 00:00:00 UTC; path=/;";
                document.cookie = getCookieResponse.tokenCookieName + "=; expires=Thu, 01 Jan 1970 00:00:00 UTC; path=/;";
                location.reload();
            }
            else{
                alert("Couldn't log you out at this time")
            }
        }
    )

    const logIn = $(
        async () => {
            window.open("../login", "_self");
        }
    )

    useOnWindow('load', $(async () => {
        //send a fetch request and get cookie names from the server and check if cookies exist with those names
        const request = await fetch('http://localhost:5000/server/validator/persistent/getcookienames', {
            method: "POST"
        });
        const response = await request.json();
        const username = await getCookie(response.userCookieName);

        //check if user is logged in using cookies if yes, display their username
        if(username != ''){
            document.getElementById("loggedInUser").innerText = username;
            document.getElementById("loginButton").style.display = "none";
            document.getElementById("logoutButton").style.display = "block";
        }else{
            document.getElementById("logoutButton").style.display = "none";
            document.getElementById("loginButton").style.display = "block";
        }
    }));

    return(
        <div class="homePageWrapper">
            <div class="column large4 medium8 small12 center middle">
                    <p>use all of invrz apps using a single login</p>
                    <br/><br/>
                    <p class="logo">
                        <span>i</span>
                        <span class="logoRed">n</span>
                        <span class="logoRed">v</span>
                        <span class="logoRed">r</span>
                        <span>z</span>
                    </p>
                    <br/><br/>
                    <p>welcome back</p>
                    <h1 class="ta_center" id="loggedInUser"></h1>
                    <button onClick$={logIn} id="loginButton">Log In</button>
                    <button onClick$={logOut} id="logoutButton">Log Out</button>
            </div>
        </div>
    );
});

export const head: DocumentHead = {
    title: 'InVrz Home',
    meta: [
      {
        name: 'description',
        content: 'Home page for InVrz Money App',
      },
    ],
};