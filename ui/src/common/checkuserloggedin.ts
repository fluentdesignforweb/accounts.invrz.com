const checkUserLoggedIn = async () => {
    try{
        const token = localStorage.getItem("invrzAccessToken");
        if(!token || token === null || token === undefined || token === '') {
            return false;
        }
        return true;
    }catch (err) {
        console.error("Error checking user logged in status:", err);
        return false;
    }
}

export default checkUserLoggedIn;