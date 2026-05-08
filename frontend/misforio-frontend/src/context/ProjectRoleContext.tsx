import { createContext, useContext, useEffect, useState } from "react";
import { useProject } from "./ProjectContext";
import basicurl from "../api/axios";
type RoleContextType =
{
    projectRole: string | null;
};
const RoleContext = createContext<RoleContextType | null>(null);
export const RoleProvider = ({children}:{children: React.ReactNode}) =>
{
    const {activeProject} = useProject();
    const [projectRole, setProjectRole] = useState<string | null>(null);
    const [user, setUser] = useState<any>(null);
    useEffect(() => 
    {
        const fetchUser = async() =>
        {
            const resource = await basicurl.get("/api/users/me");
            const data = await resource.data;
            setUser(data);
        };
        fetchUser();
    },[]);
    useEffect(()=>
    {
        if(!activeProject) return;
            const fetchRole = async () =>
            {
                try 
                {
                    const responce = await basicurl.get(`/api/users/project/${activeProject.id}`);
                    const users = responce.data;
                    const meRes = await basicurl.get("/api/users/me");
                    const meData = meRes.data;
                    const me = users.find((u:any) => String(u.id) === String(meData.id));
                    setProjectRole(me?.projectRole || null);
                } catch (e)                
                {
                    console.error("ROLE FETCH ERROR", e);
                }
            };

            fetchRole();

        }, [activeProject]);
    return(
        <RoleContext.Provider value={{projectRole, setProjectRole}}>
            {children}
        </RoleContext.Provider>
    );
};
export const useProjectRole =()=>
{
    const context = useContext(RoleContext);
    if(!context)
    {
        throw new Error("funkcja useProjectRole musi być w RoleProvider");
    }
    return context;
}