import { stat } from "fs";
import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
const apiUrl = import.meta.env.VITE_URL;

const Hooks = (sls: any) => {
  const { token, referer } = useParams<{ token: string; referer?: string }>();
  const navigate = useNavigate();
  const [status, setStatus] = useState<"verifying" | "success" | "error">("verifying");
  const [statusMessage, setStatusMessage] = useState("");
  const [error, setError] = useState(false);

  useEffect(() => {
    const verifyToken = async () => {
      try {
        const response = await fetch(apiUrl + "/api/twofa/verify-magic-link?token=" + token);

        const data = await response.json();

        if (response.ok && (data.success && data.token)) {
          setStatusMessage(sls.successMessage);
          setError(false);

          // set auth token and redirect to app
          localStorage.setItem("invrzAccessToken", data.token);
          localStorage.setItem("invrzUser", data.username);
          setStatus("success");

          setTimeout(() => {
            navigate(`/${referer || "app"}`);
          }, 1500);
        } else {
          throw new Error(data.message);
        }
      } catch (err) {
        setStatus("error");
      }
    };

    verifyToken();
  }, [token, referer, navigate]);

  return { status, statusMessage, error };
};

export default Hooks;
