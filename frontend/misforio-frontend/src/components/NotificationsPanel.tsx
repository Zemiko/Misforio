import { useEffect, useState } from "react";
import basicurl from "../api/axios";
import { useProject } from "../context/ProjectContext";
import { useProjectRole } from "../context/ProjectRoleContext";
import { getUserFromToken } from "../api/auth.api";

const NotificationsPanel =({open, onCountChange, onUpdate}) =>
{
    const {activeProject} = useProject();
    const {projectRole} = useProjectRole();
    const [requests, setRequests] = useState<any[]>([]);
    const [invites, setInvites] = useState<any[]>([]);
    const currentUser = getUserFromToken();
    const fetchAll = async() =>
    {
        try
        {
            const invitesRes = await basicurl.get("/api/users/my-invites");
            setInvites(invitesRes.data);

            let total = invitesRes.data.length;
            if(activeProject)
            {
                const reqRes = await basicurl.get(`/api/tasks/request/projects/${activeProject.id}`);
                setRequests(Array.isArray(reqRes.data) ? reqRes.data : []);
                total += reqRes.data.length;
            }
            if(onCountChange)
            {
                onCountChange(total);
            }
        }
        catch(e)
        {
            console.error(e);
        }
    };
    useEffect(()=>
    {  
        fetchAll();
    }, [activeProject]);
    useEffect(() => {
    console.log("REQUESTS:", requests);
}, [requests]);
    useEffect(() => 
    {
        const interval = setInterval(() => 
        {
            fetchAll();
        }, 5000);

        return () => clearInterval(interval);
    }, [activeProject]);
    const accept = async(id: number) =>
    {
        await basicurl.post(`/api/tasks/request/${id}/accept`);
        await fetchAll();
        onUpdate?.();
    };
    const reject = async(id: number) =>
    {
        await basicurl.post(`/api/tasks/request/${id}/reject`);
        await fetchAll();
        onUpdate?.();
    };
    const acceptInvite = async(id:number) =>
    {
        await basicurl.post(`/api/users/accept/${id}`);
        setInvites(prev => prev.filter(i => i.id !== id));
    };
    const rejectInvite = async(id:number) =>
    {
        await basicurl.post(`/api/users/reject/${id}`);
        setInvites(prev => prev.filter(i => i.id !== id));
    };
    if(!open) return null;
    return (
    <div className="notifications-panel">
        <h3>Powiadomienia</h3>

        {invites.length > 0 && (
        <>
            <h4>Zaproszenia do projektów</h4>

            {invites.map(inv => (
            <div key={inv.id} className="notification-item invite">
                <div className="title">
                Zaproszenie do: {inv.project.title}
                </div>

                <div className="actions">
                <button className="accept" onClick={() => acceptInvite(inv.id)}>✔</button>
                <button className="reject" onClick={() => rejectInvite(inv.id)}>❌</button>
                </div>
            </div>
            ))}
        </>
        )}
        {requests.length > 0 && (
        <>
            <h4>Zgłoszenia do zadań</h4>

            {requests?.map((req) => (
            <div key={req.id} className="notification-item">
                { projectRole ==="OWNER" ? (
                <>
                    <div className="title">
                    {req.username}
                    </div>

                    <div className="desc">
                    chce dołączyć do zadania: "{req.taskTitle ?? "zadania"}"
                    </div>

                    <div className="actions">
                    <button className="accept" onClick={() => accept(req.id)}>✔</button>
                    <button className="reject" onClick={() => reject(req.id)}>❌</button>
                    </div>
                </>
                ) : (
                <div className="desc">
                    Zgłoszenie do "{req.taskTitle ?? "zadania"}" oczekuje...
                </div>
                )}
            </div>
            ))}
        </>
        )}
        {invites.length === 0 && requests.length === 0 && (
        <p className="empty">Brak powiadomień</p>
        )}
    </div>
    );
}
export default NotificationsPanel;