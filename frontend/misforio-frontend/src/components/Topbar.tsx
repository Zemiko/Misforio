import { Bell } from "lucide-react";
import { logout } from "../api/auth.api";
    type TopbarProps = 
    {
        onToggleNotifications: () => void;
        count: number;
    };
const Topbar = ({ onToggleNotifications, count }: TopbarProps) => {
    return (
        <div className="topbar">
            <div className="topbar-right">
                <div className="icon-wrapper" onClick={(e) =>{e.stopPropagation(); onToggleNotifications();}}>
                    <Bell size={24} />
                    {count > 0 && <span className="badge">{count}</span>}
                </div>
                <button className="logout-btn" onClick={logout}>
                    Wyloguj
                </button>   
            </div>
        </div>
    );
};

export default Topbar;