import { component$ } from '@builder.io/qwik';
import type { DocumentHead } from '@builder.io/qwik-city';
import "./settings.css";


export default component$(() => {


    return(
        <div class="signupPageWrapper">
            <div class="column large4 medium8 small12 center">
                <h1 class="ta_center">Settings Page Here</h1>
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