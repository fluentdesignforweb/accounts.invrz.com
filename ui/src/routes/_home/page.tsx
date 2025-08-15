import { useEffect } from "react";

const Home = () => {

  // check if user is logged in if not redirect to login else to application
  const isLoggedIn = () =>{
    const token = localStorage.getItem('invrzAccessToken');
    return token !== null && token !== undefined && token !== '';
  }

  useEffect(() => {
    if (isLoggedIn()) {
      window.location.href = '/app';
    } else {
      window.location.href = '/login';
    }
  }, [])

  return (
    <>
      <p>Redirecting ...</p>
    </>
  )
}

export default Home;
