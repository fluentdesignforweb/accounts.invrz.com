import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";

const Hooks = (slsdata: any) => {
  const params = useParams<{ emailid?: string }>();

  const [email, setEmail] = useState("");
  const [statusMessage, setStatusMessage] = useState("");
  const [error, setError] = useState(false);

  useEffect(() => {
    if (params.emailid) {
      setEmail(decodeURIComponent(params.emailid));
    }
  }, [params.emailid]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();

    try {
      const response = await fetch("/api/magic-link/send", {
        method: "POST",
        body: JSON.stringify({ email }),
        headers: { "Content-Type": "application/json" },
      });

      if (response.ok) {
        setStatusMessage(slsdata.successMessage);
        setError(false);
      } else {
        throw new Error();
      }
    } catch {
      setStatusMessage(slsdata.errorMessage);
      setError(true);
    }
  };

  return {
    email,
    setEmail,
    handleSubmit,
    statusMessage,
    error,
  };
};

export default Hooks;
