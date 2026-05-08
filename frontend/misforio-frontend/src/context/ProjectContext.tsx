import { createContext, useContext, useEffect, useState } from "react";
import { getUserProjects } from "../api/projects.api";

type Project =
{
    id: number;
    name: string;
};
type ProjectContextType =
{
    activeProject: Project | null;
    setActiveProject: (project: Project) => void;
};

const ProjectContext = createContext<ProjectContextType | null>(null);
export const ProjectProvider = ({children}:{children: React.ReactNode}) =>
{
   
    const [projects, setProjects] = useState<Project[]>([]);
    const [activeProject, setActiveProject] = useState<Project | null>(() =>{
        const saved = localStorage.getItem("activeProject");
        return saved ? JSON.parse(saved) : null;
    });
      useEffect(() => 
      {
          if (activeProject)
          {
              localStorage.setItem("activeProject", JSON.stringify(activeProject));
          }
      }, [activeProject]);

    const handleSetProject = (project: Project) => 
        {
        setActiveProject(project);
        };

    useEffect(() => 
    {
        const saved = localStorage.getItem("activeProject");
        if (saved) 
        {
            setActiveProject(JSON.parse(saved));
        }
    }, []);

    useEffect(()=>
    {
        if (!Array.isArray(projects) || projects.length === 0) return;
        const saved = localStorage.getItem("activeProject");
        if(!saved)return;
        const parsed = JSON.parse(saved);
        const exit = projects.find(p=>p.id===parsed.id);
        if(!exit)
        {
            localStorage.removeItem("activeProject");
            setActiveProject(null);
        }
        else
        {
            setActiveProject(parsed);
        }

    },[projects]);
    
    //reset strony z danymi
    useEffect(() => {
        if (!activeProject) return;

        const interval = setInterval(() => 
        {
            console.log("GLOBAL REFRESH");
            
            window.dispatchEvent(new Event("refreshData"));

        }, 3000);
        
        return () => clearInterval(interval);
        }, [activeProject]);
    useEffect(()=>
    {   
        const token = localStorage.getItem("token");
        if(!token) return;
        const loadProjects = async() =>
        {
            try
            {
                const data = await getUserProjects();
                setProjects(Array.isArray(data) ? data : data.content || []);
            }
            catch(e)
            {
                console.error("Błąd ładowania projektu", e);
            }
        };
        loadProjects();
    },[]);
    return(
        <ProjectContext.Provider value={{ activeProject, setActiveProject: handleSetProject }}>
        {children}
        </ProjectContext.Provider>
    );
};
export const useProject=() => 
{
    const context = useContext(ProjectContext);
    if(!context)
    {
        throw new Error("useProject musi być w ProjectProvider");
    }
    return context;
};

