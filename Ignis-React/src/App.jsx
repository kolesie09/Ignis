import { RouterProvider } from "react-router-dom";
import { AuthProvider } from "./context/AuthContext.jsx";
import { router } from "./layout/Routing.jsx";
import { FireStationProvider } from "./context/FireStationContext.jsx";

function App() {
  return (
    <AuthProvider>
      <FireStationProvider>
        <RouterProvider router={router} />
      </FireStationProvider>
    </AuthProvider>
  );
}

export default App;
