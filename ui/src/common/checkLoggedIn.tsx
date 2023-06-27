export const getCookie = async (cname: string) => {
    const name = cname + "=";
    const decodedCookie = decodeURIComponent(document.cookie);
    const ca = decodedCookie.split(';');
    for(let i = 0; i <ca.length; i++) {
      let c = ca[i];
      while (c.charAt(0) == ' ') {
        c = c.substring(1);
      }
      if (c.indexOf(name) == 0) {
        return c.substring(name.length, c.length);
      }
    }
    return "";
}

export const checkLoggedIn = async () =>{
        //send a fetch request and get cookie names from the server and check if cookies exist with those names
        const request = await fetch('http://localhost:5000/server/validator/persistent/getcookienames', {
            method: "POST"
        });
        const response = await request.json();
        const username = await getCookie(response.userCookieName);
        if(username != ''){
            return username;
        }
        else{
          return "not logged in"
        }

        //check if user is logged in using cookies if yes, display their username
}
