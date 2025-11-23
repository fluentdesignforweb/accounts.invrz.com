import {useState, useEffect} from "react";
const apiUrl = import.meta.env.VITE_URL;

const Hooks = () => {
    const [password, setPassword] = useState("");
    const [confpassword, setConfPassword] = useState("");
    const username = localStorage.getItem("invrzUser");
    const [passwordsMismatch, setPasswordsMismatch] = useState(true);

  const handleSubmit = async (e: { preventDefault: () => void; }) => {
    e.preventDefault();
    try{      
        // Disable submit button to prevent multiple submissions and show loading state
        document.getElementById("loginformbutton")!.setAttribute("disabled", "true");
        document.getElementById("loginformbutton")!.innerText = "Updating Password...";

        const newpasswordbody = {
            username: username,
            password: password
        }

        const token = localStorage.getItem("invrzAccessToken");

        if (!token) {
          console.error("No access token found — user must be logged in.");
          // Optionally redirect:
          window.location.href = "/login";
          return;
        }

        if(password !== confpassword){
          console.error("Passwords don't match");
          throw new Error("Passwords don't match");
        }

        const newPasswordRequest = await fetch(`${apiUrl}/api/userprofile/set-new-password`, {
          method: "PUT",
          headers: {
            "Content-Type": "application/json",
            "Authorization": `Bearer ${token}`
          },
          body: JSON.stringify(newpasswordbody)
        });

        if (newPasswordRequest.ok) {
            // Handle successful login, e.g., redirect, show success message or save token
            const response = await newPasswordRequest.json();
            // Delete tokens and user info from localStorage
            localStorage.removeItem("invrzAccessToken");

            if(response.email){
              location.replace(`/login`)
            }
            if(response.phone){
              location.replace(`/login`)
            }
            console.log("Login successful:", response);
        } else {
            alert("Could not update password at this time. " + newPasswordRequest.statusText);
            
            // Re-enable submit button
            document.getElementById("loginformbutton")!.removeAttribute("disabled");
            document.getElementById("loginformbutton")!.innerText = "login";
            
            throw new Error("Could not update password at this time : " + newPasswordRequest.statusText);
        }
    } catch (err) {
        console.error("Login error:", err);
        alert("Login Error : " + err);
    }
  }

  const handleChangeConfPass = (confpasswordtarget: string) => {
    setConfPassword(confpasswordtarget);

    if(password === confpasswordtarget){
      setPasswordsMismatch(false);
    }else{
      setPasswordsMismatch(true);
    }
  }

  useEffect(() => {
    setPassword("");
    setConfPassword("");
  }, []);

  return {
    handleSubmit,
    setPassword,
    setConfPassword,
    handleChangeConfPass,
    passwordsMismatch,
  };
};

export default Hooks;