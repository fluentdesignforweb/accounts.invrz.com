import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
const apiUrl = import.meta.env.VITE_URL;

const Hooks = (slsdata: any) => {
  const params = useParams<{ userid?: string }>();

  const [user, setUser] = useState("");
  const [statusMessage, setStatusMessage] = useState("");
  const [error, setError] = useState(false);
  const [otp, setOtp] = useState("");

  useEffect(() => {
    if (params.userid) {
      setUser(decodeURIComponent(params.userid));
    }
  }, [params.userid]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();

    const username = user || "";
    try {
      const response = await fetch(apiUrl + "/api/twofa/verify-otp", {
        method: "POST",
        body: JSON.stringify({ username, otp }),
        headers: { "Content-Type": "application/json" },
      });

      const data = await response.json();

      if (response.ok && (data.success && data.token)) {
        setStatusMessage(slsdata.successMessage);
        setError(false);

        // set auth token and redirect to app
        localStorage.setItem("invrzAccessToken", data.token);
        localStorage.setItem("invrzUser", data.username);
        setTimeout(() => {
          location.replace("/app");
        }, 1500);
      } else {
        throw new Error();
      }
    } catch {
      setStatusMessage(slsdata.errorMessage);
      setError(true);
      alert(slsdata.errorMessage);
    }
  };

  return {
    user,
    setUser,
    handleSubmit,
    statusMessage,
    error,
    otp,
    setOtp,
  };
};

export default Hooks;
