import { useEffect, useState } from "react";
import { getUsersByProject } from "../api/users.api";
import { getProjects } from "../api/projects.api";
import { getTasksByProject } from "../api/tasks.api";
import { useProject } from "../context/ProjectContext";
import { useNavigate } from "react-router-dom";
import type { Task } from "../types/Task";

export default function Dashboard()
{
    const[usersCount, setUsersCount] = useState(0);
    const[projectsCount, setProjectsCount] = useState(0);
    const[tasks, setTasks] = useState<Task[]>([]);
    const[todoCount, setTodoCount] = useState(0);
    const[inProgresCount, setInProgresCount] = useState(0);   
    const[acceptance, setAcceptance] = useState(0);
    const[completedCount, setcompletedCount] = useState(0);
    const {activeProject} = useProject();
    const navigate =useNavigate();
    useEffect(() => 
    {
        if (!activeProject) return;
        const token = localStorage.getItem("token");
        if(!token) navigate("/auth");;
        const loadData = async() =>
        {
            
            const users = await getUsersByProject(activeProject.id);
            const projects = await getProjects();
            const tasksData = await getTasksByProject(activeProject.id);
            const todo = tasksData.filter(t => t.status === "TODO").length;
            const inprogres = tasksData.filter(t => t.status === "IN_PROGRESS").length;
            const accept = tasksData.filter(t => t.status === "ACCEPTANCE").length;
            const completed = tasksData.filter(t => t.status === "COMPLETED").length;
            const sort = tasksData.sort(
                (a,b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()
            )
            setUsersCount(users.length);
            setProjectsCount(projects.length);
            setTasks(sort);
            setTodoCount(todo);
            setInProgresCount(inprogres);
            setAcceptance(accept);
            setcompletedCount(completed);
           
        }
        loadData();
    }, [activeProject]);
    //liczba pokazanych zadań
    const recentTasks= tasks.slice(-5).reverse();
    const statusClass =
    {
        TODO: "status-todo",
        IN_PROGRESS: "status-inprogress",
        COMPLETED: "status-completed"
    };
    if (!activeProject) return;
    return (
        <div className="page-container">
            <div className="card card-section">
                <h1 className="dashboard-title">Panel nawigacyjny</h1>
                <div className="dashboard-grid">
                    <div onClick={() => navigate("/tasks")}>
                        <Card title="Zadania" value={tasks.length}/>
                    </div>
                    <div onClick={() => navigate("/users")}>
                        <Card title="Użytkownicy" value={usersCount}/>
                    </div>
                    <div onClick={() => navigate("/tasks?status=TODO")}>
                        <Card title="Do zrobienia" value={todoCount}/> 
                    </div>
                    <div onClick={() => navigate("/tasks?status=IN_PROGRESS")}>
                        <Card title="W trakcie realizacji" value={inProgresCount}/>
                    </div>
                    <div onClick={() => navigate("/tasks?status=ACCEPTANCE")}>
                        <Card title="Do akceptacji" value={acceptance}/>
                    </div>
                    <div onClick={() => navigate("/tasks?status=COMPLETED")}>
                        <Card title="Zakończone" value={completedCount}/>
                    </div>
                </div>
            </div> 
            <div className="card card-section">
                <h2>Ostatnie Zadania</h2>
                <div className="task-list">
                    {recentTasks.map(task => (
                        <div className={`task-card dashboard-task card ${task.status.toLowerCase()}`}>
                            <div className="task-header">
                                <strong>{task.title}</strong>
                                <span className={statusClass[task.status]}>
                                {task.status}
                                </span>
                            </div>
                            <div className="task-users">
                                <span >{task.usernames.join(", ")}</span>                             
                            </div>
                        </div>
                    ))}    
                </div>   
            </div>           
        </div>
    );
}

function Card({ title, value}:{title:string; value: number})
{
    return (
        <div className="card">
            <h3>{title}</h3>
            <p style={{fontSize: "24px"}}>{value}</p>
        </div>
    );
}