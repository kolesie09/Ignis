import React, { useState } from "react";
import Sidebar from "./Sidebar.jsx";
import Header from "./Header.jsx";
import { useAuth } from "../context/AuthContext.jsx";
import { Outlet, useNavigate } from "react-router-dom";
import { useFireStation } from "../context/FireStationContext.jsx";

export default function AppLayout({ handleLogout }) {
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [darkMode, _setDarkMode] = useState(true);
  const { selectedFireStationId } = useFireStation();

  const { logout } = useAuth();
  const navigate = useNavigate();

  const handleLogoutClick = () => {
    logout();
    navigate("/login");
  };

  return (
    <div
      className={`flex bg-gray-100  w-full h-screen ${
        darkMode ? "dark" : ""
      } dark:bg-gray-900`}
    >
      {/* sidebar */}
      <Sidebar open={sidebarOpen} onOpenChange={setSidebarOpen} />

      {/* main content */}
      <main className="flex-1 flex flex-col w-screen">
        {/* HEADER (stały) */}
        <Header
          handleLogout={handleLogoutClick}
          onMenuClick={() => setSidebarOpen(true)}
        />

        <div className="p-1 md:p-4 flex-1 overflow-auto ">
          {/* 2. TU WSTAWIAMY OUTLET - tutaj wpadną Twoje podstrony */}
          <Outlet key={selectedFireStationId} />
        </div>
      </main>
    </div>
  );
}
