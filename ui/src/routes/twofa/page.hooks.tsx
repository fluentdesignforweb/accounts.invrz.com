import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";

const Hooks = (slsdata: any) => {
  const params = useParams<{ userid?: string }>();

  const [user, setUser] = useState("");
  const [statusMessage, setStatusMessage] = useState("");
  const [error, setError] = useState(false);

  useEffect(() => {
    if (params.userid) {
      setUser(decodeURIComponent(params.userid));
    }
  }, [params.userid]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();

    try {
      const response = await fetch("/api/magic-link/send", {
        method: "POST",
        body: JSON.stringify({ user }),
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
    user,
    setUser,
    handleSubmit,
    statusMessage,
    error,
  };
};

export default Hooks;
