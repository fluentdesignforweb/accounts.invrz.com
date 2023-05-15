import { component$ } from '@builder.io/qwik';
import type { DocumentHead } from '@builder.io/qwik-city';
import "./home.css";


export default component$(() => {

    return(
        <div class="homePageWrapper">
            <div class="column large4 medium8 small12 center">
                    <p class="logo">
                        <span>i</span>
                        <span class="logoRed">n</span>
                        <span class="logoRed">v</span>
                        <span class="logoRed">r</span>
                        <span>z</span>
                    </p>
                    <br/><br/><br/>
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