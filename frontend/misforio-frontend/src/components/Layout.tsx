import Sidebar from "./Sidebar";
import { Outlet } from "react-router-dom";
import { useState } from "react";
import Topbar from "./Topbar";
import NotificationsPanel from "./NotificationsPanel";

export default function Layout()
{
    const [notificationCount, setNotificationCount] =useState(0);
    const [openNotification, setOpenNotifications] = useState(false);
    const handleToggleNotifications = ()=>
    {
        setOpenNotifications(prev=>!prev);
    }
    return (
        <div className="app">
            <Sidebar/>
            <div className="menu">
                <Topbar onToggleNotifications={handleToggleNotifications} count={notificationCount} />
                <div className="content">
                    <Outlet/>
                </div>
            </div>
            <NotificationsPanel open={openNotification} onCountChange={setNotificationCount} onUpdate={() => window.location.reload()} />
        </div>
    );
}