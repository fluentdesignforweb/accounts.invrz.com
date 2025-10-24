import {useState, useEffect} from "react";
const apiUrl = import.meta.env.VITE_URL;

const Hooks = () => {
    const [username, setUsername] = useState("");
    const [password, setPassword] = useState("");
    const [failedAttempts, setFailedAttempts] = useState(0);

  const handleSubmit = async (e: { preventDefault: () => void; }) => {
    e.preventDefault();
    try{
        // Disable submit button to prevent multiple submissions and show loading state
        document.getElementById("loginformbutton")!.setAttribute("disabled", "true");
        document.getElementById("loginformbutton")!.innerText = "verifying credentials...";

        const loginBody = {
            username: username,
            password: password
        }

        const loginRequest = await fetch(apiUrl + "/api/login", {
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
              location.replace(`/twofa/${response.email}`)
            }
            if(response.phone){
              location.replace(`/twofa/${response.phone}`)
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
    setPassword("");
  }, []);

  return {
    handleSubmit,
    setUsername,
    setPassword,
    failedAttempts
  };
};

export default Hooks;