import {useState, useEffect} from "react";
import { useParams } from "react-router-dom";
const apiUrl = import.meta.env.VITE_URL;

const Hooks = () => {
    const [username, setUsername] = useState("");
    const [failedAttempts, setFailedAttempts] = useState(0);
    const { referer } = useParams<{ referer?: string }>();

  const handleSubmit = async (e: { preventDefault: () => void; }) => {
    e.preventDefault();
    try{
        // Disable submit button to prevent multiple submissions and show loading state
        document.getElementById("loginformbutton")!.setAttribute("disabled", "true");
        document.getElementById("loginformbutton")!.innerText = "verifying credentials...";

        const loginBody = {
            username: username,
            referer: referer
        }

        const loginRequest = await fetch(apiUrl + "/api/login-passwordless", {
            method: "POST",
            headers: {
              "Content-Type": "application/json"
            },
            body: JSON.stringify(loginBody)
        });

        if (loginRequest.ok) {
            // Handle successful login, e.g., redirect, show success message or save token
            const response = await loginRequest.json();
            if(response.email){
              let redUrl = "";
              if(referer !== ""){
                redUrl = `/twofa/${response.email}/${referer}`
              }
              else{
                redUrl = `/twofa/${response.email}`
              }
              location.replace(redUrl);
            }
            if(response.phone){
              let redUrl = "";
              if(referer !== ""){
                redUrl = `/twofa/${response.phone}/${referer}`
              }
              else{
                redUrl = `/twofa/${response.phone}`
              }
              location.replace(redUrl);
            }
            console.log("Login successful:", response);
        } else {
            alert("Login failed. " + loginRequest.statusText);
            setFailedAttempts(failedAttempts+1);
            
            // Re-enable submit button
            document.getElementById("loginformbutton")!.removeAttribute("disabled");
            document.getElementById("loginformbutton")!.innerText = "login";
            
            throw new Error("Login failed: " + loginRequest.statusText);
        }
    } catch (err) {
        console.error("Login error:", err);
    }
  }

  useEffect(() => {
    setUsername("");
  }, []);

  return {
    handleSubmit,
    setUsername,
    failedAttempts
  };
};

export default Hooks;