import { component$, $, useSignal, useOnWindow } from '@builder.io/qwik';
import type { DocumentHead } from '@builder.io/qwik-city';
import "../settings.css";


export default component$(() => {

    const generateRandomBackground = $(
        async() => {
            // Generate a random number between 0 and 130 (255 - 125 + 1)
            let randomNumber = Math.floor(Math.random() * 131);
            // Add 125 to the random number to get a value between 125 and 255
            const red = randomNumber + 125;
            
            // Generate a random number between 0 and 130 (255 - 125 + 1)
            randomNumber = Math.floor(Math.random() * 131);
            // Add 125 to the random number to get a value between 125 and 255            
            const green = randomNumber ;
            // Generate a random number between 0 and 130 (255 - 125 + 1)

            randomNumber = Math.floor(Math.random() * 131);
            // Add 125 to the random number to get a value between 125 and 255
            const blue = randomNumber + 125;

            const color = "rgb(" + red + ", " + blue + ", " + green + ")";
            return color;    
        }
    )

    const checkIfSignupFlow = $(
        () =>{
            //if signupData doesn't exists different message should appear which is according to if user came to this page through settings
            if(sessionStorage.getItem("signupData") == null){
                document.getElementById("dpInfo").innerHTML = "<span>Ready to change your display picture. You can select any file from your device.</span>";
            }
        }
    )

    const imagePreview = $(
        (event) => {
            //show image preview here
            const file = event.target.files[0];
            let flag = true;

            // Check file format
            const allowedFormats = ["image/png", "image/jpeg", "image/jpg", "image/webp"];
            if (!allowedFormats.includes(file.type)) {
                //enable format error message
                document.getElementById("formatError").style.display = "block";
                flag = false;
            }

            // Check file size
            const maxSizeInBytes = 10 * 1024 * 1024; // 10MB
            if (file.size > maxSizeInBytes) {
                //enable format error message
                document.getElementById("sizeError").style.display = "block";
                flag = false;
            }

            //only change image if both flags are passed
            if(flag == true){

                const reader = new FileReader();

                reader.onload = function(e) {
                    const avatarPreview = document.getElementById("avatarPreview");
                    avatarPreview.style.backgroundImage = `url(${e.target.result})`;
                    avatarPreview.style.backgroundSize = "cover";
                    avatarPreview.style.backgroundPosition = "center";
                };
    
                reader.readAsDataURL(file);
    
            }
        }
    )

    const setImageAsDP = $(
        () => {
            //upload to server
        }
    )

    useOnWindow('load', $(async () => {
        checkIfSignupFlow();

        const color1 = await generateRandomBackground();
        const color2 = await generateRandomBackground();

        const tick = true;
        if(tick){
            const avatarPreview = "radial-gradient(circle at top left, " + color1 + ", " + color2 + ")";
            document.getElementById("avatarPreview").style.background = avatarPreview;
        }
    }));

    return(
        <div class="settingsPageWrapper">
            <div class="column large4 medium8 small12 center">
                <div class="settingsFormWrapper">
                    <div class="avatarPreviewWrapper">
                        <span id="avatarPreview" />
                    </div>
                    <br/><br/><br/>

                    <p class="extraInfo">
                        <span id="dpInfo">Now that you’re verified, let’s setup an display picture for you. You can select any file from your device.</span><br/>
                    </p>

                    <div class="customFileSelector">
                        <input type='file' id="customFileSelectorInput" onChange$={imagePreview}/>
                        <button class="customFileSelectorButton" onClick$={() => document.getElementById("customFileSelectorInput").click()}>Select a File</button>
                    </div>

                    <input id="setDPButton" onClick$={setImageAsDP} disabled={true} type='submit' value='Set this as DP' class="settingsInput primary_blue" />

                    <p id="sizeError" class="error">File size exceeds the limit of 10MB. Please select a smaller image.</p>
                    <p id="formatError" class="error">Invalid file format. Please select a PNG, JPEG/JPG, or WebP image.</p>

                </div>
            </div>
            <label>&copy; InVrz Media 2023</label>
        </div>
    );
});

export const head: DocumentHead = {
    title: 'InVrz Avatar',
    meta: [
      {
        name: 'description',
        content: 'Setup an avatar for your InVrz account.',
      },
    ],
};