const Hooks = () => {

    const logoutUser = async () => {
        try {
            await fetch("/api/logout", {
                method: "POST",
                headers: {
                    Authorization: `Bearer ${localStorage.getItem("invrzAccessToken")}`
                }
            });
            localStorage.removeItem("invrzAccessToken");
            location.reload();
        } catch (err) {
            console.error("Logout failed", err);
            localStorage.removeItem("invrzAccessToken"); // Still clean up
        }
    };

  return {
    logoutUser,
  };
};

export default Hooks;