import { useEffect, useState } from "react";
import type {Project} from "../types/Project";
import { createProject, deleteProject, getProjects, leaveProject } from "../api/projects.api";
import { useNavigate } from "react-router-dom";
import { useProject } from "../context/ProjectContext";
import { joinProject, getUserProjects } from "../api/projects.api";
import { useProjectRole } from "../context/ProjectRoleContext";

export default function PPage() {
  const [projects, setProjects] = useState<Project[]>([]);
  const [title, setTitle] = useState("");
  const [description, setDescription] = useState("");
  const { activeProject, setActiveProject } = useProject();
  const [inviteCode, setInviteCode]=useState("");
  const {projectRole} =useProjectRole();
  const navigate =useNavigate();
  const loadProjects = async() =>
  {
    const data = await getUserProjects();
    setProjects(data);
  };
  const addProject = async() =>
  {
    await createProject(title,description);
    setTitle("");
    setDescription("");
    await loadProjects();
  };
  useEffect(() => {
    const token = localStorage.getItem("token");
      if(!token) navigate("/auth");
      loadProjects();
    },[]);
  const handleJoin = async() =>
  {
    try
    {
      await joinProject(inviteCode);
      const projects = await getUserProjects();
      setProjects(projects);
      setInviteCode("");
    }
    catch(err)
    {
      console.error("Failed to join", err)
    }
  }
  return (
    <div className="page-container">
      <div className="card card-section ">
        <h2>Dodaj projekt</h2>
        <div className="card form-row ">
          <input 
            placeholder="Nazwa projektu"
            value={title}
            onChange={(e) =>setTitle(e.target.value)}
          />
          <input
            placeholder="Opis"
            value={description}
            onChange={(e) => setDescription(e.target.value)}
          />
          <button className="btn btn-primary" onClick={addProject}>
            Dodaj projekt
          </button>
        </div> 
      
        <div className="card invite-box">
          <h2>Wprowadź kod dostępu</h2>
          <input
            placeholder="Wprować kod aby dołączyć"
            value={inviteCode}
            onChange={(e)=>setInviteCode(e.target.value)}
          />
          <button className="invite-box" onClick={handleJoin}>
            Dołącz
          </button>
        </div>
      </div>
      <div className="card card-section">
         <h2>Projekty</h2>
        {projects.map((p)=>
        (
          <div key={p.id} className={`list-item card project-card ${activeProject?.id === p.id ? "active-project" : ""}`}>
            <div className="project-info">
              <div className="project-title">{p.title}</div>
              <div className="project-desc">{p.description}</div>
                { projectRole ==="OWNER" && activeProject?.id===p.id &&(
                  <div className="project-code">
                    Kod zaproszenia <span>{p.inviteCode }</span>
                  </div>

                )}
                {activeProject?.id === p.id && (
                  projectRole === "OWNER" ? (
                    <button onClick={() => deleteProject(p.id)}>
                      🗑 Usuń projekt
                    </button>
                  ) : (
                    <button onClick={() => leaveProject(p.id)}>
                      🚪 Opuść projekt
                    </button>
                  )
                )}
            </div>
            <button 
              className="btn btn-success"
              onClick={() => {setActiveProject(p);}}>
              Wybierz
            </button>
          </div>
        ))}
      </div>
    </div>
  );
}