import {NavLink, useNavigate} from "react-router-dom";
import { isLogged, logout } from "../api/auth.api";
import { useEffect, useState } from "react";
import { getMe } from "../api/users.api";
import { useProjectRole } from "../context/ProjectRoleContext";
export default function Sidebar()
{
    const [user,setUser] = useState(null);
    const [time, setTime] = useState(Date.now());
    const logged = isLogged();
    const {projectRole} =useProjectRole();
    const navigate = useNavigate();
    const handleLogout = () =>
    {
        logout();
        navigate("/auth");;
    };
    useEffect(() =>
    {   
        const interval = setInterval(() =>
        {
            setTime(Date.now());
        }, 10000);
        
        return() => clearInterval(interval);
    },[])
    useEffect(() =>
    {
        const fetchUser = async() =>
        {
            try
            {
                const data = await getMe();
                setUser(data);
            }
            catch(e)
            {
                console.error(e);
            }
         };
         fetchUser();
    }, []);
    
    const getSessionTime = () => {
        if (!user?.lastLogin) return "";
        const minutes = Math.floor((time - user.lastLogin)/60000+1);
        if (minutes < 60) return minutes + " min";
        const hours = Math.floor(minutes / 60);
        return hours + " h";
        };
    return(
        <div className="sidebar">
            <div className="sidebar-top">
                <h2 className="logo">Misforio</h2>              
                <div className="sidebar-menu">
                    <div className="user-info">Zalogowany użytkownik: </div>
                    <br></br>
                    <NavLink to="/profile" className="sidebar-profile">
                        <div className="profile-box">
                            <div className="avatar-wrapper">
                                <img
                                    src={user?.avatarUrl || "https://picsum.photos/40"}
                                    alt="avatar"
                                    className="avatar"
                                />
                                <span className={`status ${user?.online ? "online" : "offline"}`}/>
                            </div>
                            <div>
                                <span>{user?.username}</span>
                                <br/>
                                <small className={`role ${projectRole?.toLocaleLowerCase()}`}>{projectRole || "Brak wybranego projektu"}</small>
                                <br/>
                                <small>{getSessionTime()}</small>
                            </div>                         
                        </div>
                    </NavLink>
                    <NavLink to="/users"className="sidebar-link">👤 Użytkownicy</NavLink> 
                    <NavLink to="/projects"className="sidebar-link">📁 Projekty</NavLink>       
                    <NavLink to="/tasks" className="sidebar-link">✅ Zadania</NavLink>
                    <NavLink to="/dashboard" className="sidebar-link">📊 Panel nawigacyjny</NavLink>
                    {!logged && (<NavLink to="/auth" className="sidebar-link">👁️ Logowanie</NavLink>)}
                </div>
            </div>    
        </div>
    );
}
