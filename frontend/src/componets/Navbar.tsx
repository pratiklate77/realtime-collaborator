interface NavbarProps{
    username : string
}

function Navbar( {username} : NavbarProps) {
  return (
    <nav>
      <h2>real-time collaborator</h2>
      <p>Welcome , {username}</p>
    </nav>
  );
}

export default Navbar
