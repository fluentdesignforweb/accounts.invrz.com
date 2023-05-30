import { component$ } from '@builder.io/qwik';
import "fdweb/fluent-core.css";
import "../routes/styles.css";


export default component$(() => {

    return(
        <div class="fullScreenLoadingWrapper">
            <div class="overlay_container center middle">  
                <div class="overlay">
                    <h1>Completing your request ...</h1>
                </div>
            </div>
        </div>
    );
});
