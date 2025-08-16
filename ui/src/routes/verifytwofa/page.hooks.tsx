import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";

const Hooks = (sls: any) => {
  const { token, referer } = useParams<{ token: string; referer?: string }>();
  const navigate = useNavigate();
  const [status, setStatus] = useState<"verifying" | "success" | "error">("verifying");

  useEffect(() => {
    const verifyToken = async () => {
      try {
        const response = await fetch("/api/magic-link", {
          method: "POST",
          headers: { 
            "Content-Type": "application/json",
            "Authorization": `Bearer ${token}`
           }
        });

        const data = await response.json();

        if (response.ok) {
          localStorage.setItem("invrzAccessToken", data.accessToken);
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

  return { status };
};

export default Hooks;
