import { useEffect, useState } from "react";
import type { User } from "../types/User";
import {  getUsers, inviteUser, } from "../api/users.api";
import { getUserFromToken } from "../api/auth.api";
import { getUsersByProject, deleteFromProj, updateUserRole  } from "../api/users.api";
import { useProject } from "../context/ProjectContext";
import { useProjectRole } from "../context/ProjectRoleContext";
export default function UPage() 
{
  const [users, setUsers] = useState<User[]>([]);
  const [email, setEmail] = useState("");
  const {activeProject} = useProject();
  const [search, setSearch] =useState("");
  const { projectRole, setProjectRole } = useProjectRole();
  const canInvite = projectRole === "OWNER" || projectRole ==="MANAGER";

  const loadUsers = async () => {
     try 
     {
       const data = await getUsers();
       if (data) 
        {
            setUsers(data);
        } 
        else
        {
            setUsers([]);
        }
      } catch (error) {
        console.error("LOAD USERS ERROR:", error);
        setUsers([]);
      }
    };
  
  const reloadUsers = async () => 
    {
      if (!activeProject) return;
      const data = await getUsersByProject(activeProject.id);
      setUsers(data);
    };
  useEffect(() => 
  {
    if (!activeProject) return;
    reloadUsers();
  }, [activeProject]);
  const filteredUsers =users.filter(u=>u.username.toLowerCase().includes(search.toLowerCase()))
  const handleAddUser = async () =>
  {
    try
    {
      await inviteUser(email, activeProject.id);
      await reloadUsers();
      alert("Wysłano zaproszenie");
      setEmail("");

    }
    catch(err)
    {
      alert("Błąd zaproszenia")
    }
  }
  useEffect(()=>
  {
    if(!activeProject)return;
    const load = async()=>
    {
      const data = await getUsersByProject(activeProject.id);
      setUsers(data);
    };
    load();
  },[activeProject])
  const getLastSeen = (date: string) => 
  {
    const diff = Date.now() - new Date(date).getTime();
    const min = Math.floor(diff / 60000);

    if (min < 1) return "teraz";
    if (min < 60) return `${min} min temu`;

    return `${Math.floor(min / 60)} h temu`;
  };
  const handleRemove = async (userId: number) => 
  {
    await deleteFromProj(activeProject.id, userId);
    await reloadUsers();
  };
  const handleChangeRole = async (userId: number, role: string) => 
  { 
    await updateUserRole(activeProject.id, userId, role);
    await reloadUsers();

    const payload = getUserFromToken();
    const email = payload?.sub;
    const currentUser = users.find(u => u.email === email);

    if (currentUser && currentUser.id === userId) 
    {
      setProjectRole(role); 
    }
  
  await reloadUsers();
  };
  return(
    <div className="page-container">
      {canInvite && (
        <div className="card-section">
          <h2>Dodaj użytkownika</h2>
          <div className="invite-box">
              <input placeholder="Wprowadź Email" value={email} onChange={(e) => setEmail(e.target.value)}/>
            <button onClick={handleAddUser}>Wyślij Zaproszenie</button>
          </div>
        </div>
      )}
        <div className="card-section fade-in">
          <div className="section">
            <h2 className="section-title">Użytkownicy</h2>
            Szukaj użytkownika :    
            <input
              placeholder="Nazwa użytkownika"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
            {filteredUsers.map(u => (
              <div key={u.id} className="list-item user-item card">
                <div>
                  <div>{u.username}</div>
                  <small>{u.email}</small>
                </div>
                <div className="user-meta">
                    <small>{getLastSeen(u.lastActivity)}</small>
                    <b>{u.projectRole}</b>
                </div>
                  <div className="user-actions">
                  {(projectRole === "OWNER" || projectRole === "MANAGER") && (
                    <>
                      <select
                        value={u.projectRole}
                        onChange={(e) => handleChangeRole(u.id, e.target.value)}
                      >
                        <option value="OWNER">OWNER</option>
                        <option value="WORKER">WORKER</option>
                      </select>

                      <button onClick={() => handleRemove(u.id)}>❌</button>
                    </>
                  )}
                </div>
              </div>
            ))}
          </div>
        </div>
    </div>
  )
}