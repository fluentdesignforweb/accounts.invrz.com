import { component$, $, useOnWindow } from '@builder.io/qwik';
import type { DocumentHead } from '@builder.io/qwik-city';
import "./styles.css";

export default component$(() => {

  const redirectToLogin = $(
    () =>{
      window.open("./login", "_self");
    }
  )

  useOnWindow(
    'load',
    $(() => {
      redirectToLogin();
    })
    );

  return (
    <>
    <div class="middle">
      <h1>InVrz Accounts</h1>
      <p>
        Suite of Apps to make your life simple<br/><br/>
        <button onClick$={redirectToLogin} class="center primary_blue">Login to InVrz</button>
      </p>
    </div>
    </>
  );
});

export const head: DocumentHead = {
  title: 'InVrz Landing',
  meta: [
    {
      name: 'description',
      content: 'This is the landing page for InVrz Money app',
    },
  ],
};
