import { useState } from "react";
const apiUrl = import.meta.env.VITE_URL;

const Hooks = () => {
  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [phone, setPhone] = useState("");
  const [password, setPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
  const [age, setAge] = useState("");
  const [avatarURL, setAvatarURL] = useState(""); // Set after OTP verification (placeholder)
  const [agreedToTerms, setAgreedToTerms] = useState(false);


  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();

    if (!email.includes("@")) {
      alert("Invalid email address.");
      return;
    }

    if (password.length < 8) {
      alert("Password must be at least 8 characters.");
      return;
    }

    const strongPassword = /[A-Z]/.test(password) && /[0-9]/.test(password);
    if (!strongPassword) {
      alert("Password must contain at least one uppercase letter and one number.");
      return;
    }

    if (password !== confirmPassword) {
      alert("Passwords do not match.");
      return;
    }

    if (!agreedToTerms) {
      alert("You must agree to the terms and conditions to continue.");
      return;
    }

    // Define unsafe character pattern (common XSS vectors)
    const unsafeCharRegex = /[<>/'"\\]/;

    // Helper to test fields
    const hasUnsafeChars = (...fields: string[]) => {
      return fields.some(field => unsafeCharRegex.test(field));
    };

    if (hasUnsafeChars(name, email, phone, password, confirmPassword)) {
      alert("Inputs contain unsafe characters. Please remove <, >, \", ', /, or \\.");
      return;
    }

    const signupData = {
      name,
      email,
      phone,
      password,
      age: parseInt(age),
      avatarURL,
    };

    try {
      const res = await fetch(apiUrl + "/api/signup", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify(signupData),
      });

      if (res.ok) {
        //alert("Signup successful login, e.g., redirect, show success message or save token");
        const response = await res.json();
        if(response.email){
          location.replace(`/twofa/${response.email}`)
        }
        if(response.phone){
          location.replace(`/twofa/${response.phone}`)
        }
      } else {
        const error = await res.text();
        alert("Signup failed: " + error);
      }
    } catch (err) {
      console.error("Signup error:", err);
    }
  };

  return {
    handleSubmit,
    setName,
    setEmail,
    setPhone,
    setPassword,
    setConfirmPassword,
    setAge,
    setAvatarURL,
    setAgreedToTerms
  };
};

export default Hooks;
