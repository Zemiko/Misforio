import {  useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import type {Task} from "../types/Task";
import type { Project } from "../types/Project";
import type { User } from "../types/User";
import { createTask,
  getTasksByProject,
  requestAssignTask,
  updateTaskStatus,
  deleteTask,
  editTask,
  takeTask,
  acceptRequest,
  rejectRequest } from "../api/tasks.api";
import { getProjects } from "../api/projects.api";
import { useProjectRole } from "../context/ProjectRoleContext";
import { DragDropContext, Droppable, Draggable } from "@hello-pangea/dnd";
import { useProject } from "../context/ProjectContext";
import { getUsersByProject } from "../api/users.api";
import { getUserFromToken } from "../api/auth.api";
export default function Tpage() {
  const [tasks, setTasks] = useState<Task[]>([]);
  const [title, setTitle] = useState("");
  const [description, setDescription] = useState("");
  const [projects, setProjects] = useState<Project[]>([]);
  const [users,setUsers] = useState<User[]>([]);
  const [userIds, setUserIds] = useState<number[]>([]);
  const {projectRole} = useProjectRole();
  const {activeProject} = useProject();
  const [maxSlots, setMaxSlots] = useState<number>(1);
  const [showForm, setShowForm] = useState(true);

  const [note, setNote] = useState("");
  const [fileUrl, setFileUrl] = useState("");
  const params = new URLSearchParams(location.search);
  const [editingTask, setEditingTask] = useState<Task | null>(null);
  const [selectedTask, setSelectedTask] = useState<Task | null>(null);
  const navigate = useNavigate();
  //Filtr
  const filter = params.get("status");
  const filterTask =filter ?tasks.filter(t=>t.status===filter) :tasks;
  const todo =filterTask.filter(t=>t.status ==="TODO");
  const waiting = filterTask.filter(t =>t.status ==="WAITING");
  const inprogress =filterTask.filter(t=>t.status ==="IN_PROGRESS");
  const submitted = tasks.filter(t => t.status === "ACCEPTANCE");
  const completed =filterTask.filter(t=>t.status ==="COMPLETED");
  const currentUser = getUserFromToken();
  const [deadline, setDeadline] = useState("");
  const isManager = (task: Task) =>
    task.managerEmail === currentUser?.sub;


  //ładowanie tasków
  const loadTasks = async() =>
  {
    const data = await getTasksByProject(activeProject.id);
    setTasks(data);
  };
  useEffect(() => {
  if (!activeProject) return;

    loadTasks(); 
  }, [activeProject]);
  
  //dodanie tasku
  const addTask = async() =>
  {
    if(maxSlots <1)
    {
      alert("Minimalnie 1 osoba musi być");
      return
    }
    await createTask(title, description, activeProject.id, userIds, deadline, maxSlots);
    setTitle("");
    setDescription("");
    setUserIds([]);
    loadTasks();
  };
  
  const isAssigned = (task: Task) =>
  task.usernames?.includes(currentUser?.sub);
  const canJoin = (task: Task) =>
    task.status === "IN_PROGRESS" &&
    (task.assignedCount ?? 0) < (task.maxSlots ?? 0) &&
    !isAssigned(task);
  //przenoszenie tasków
  const handleDragEnd = async (result: any) => 
  {
    const { source, destination, draggableId } = result;

    if(!destination) return;
    if(source.droppableId === destination.droppableId) return;

    const taskId = Number(draggableId);
    const task = tasks.find(t => t.id === taskId);
    if (!task) return;

    try {
      if(source.droppableId === "TODO" &&
        destination.droppableId === "IN_PROGRESS") 
      {
      const userId = users.find(u => u.email === currentUser?.sub)?.id;
      if (!userId) return;
      await requestAssignTask(taskId, userId);
      await loadTasks();
      return;
      }
      if(destination.droppableId === "ACCEPTANCE")
      {
        setSelectedTask(task);
        return;
      }
      if(projectRole === "WORKER") 
      {

        if(isAssigned(task)) 
        {
          console.log("Już jesteś przypisany");
        }

        if(source.droppableId === "IN_PROGRESS" &&
          destination.droppableId === "ACCEPTANCE") 
        {
          setSelectedTask(task);
          return;
        }
        if 
        (
          source.droppableId === "ACCEPTANCE" &&
          destination.droppableId === "IN_PROGRESS"
        ) 
        {
          await updateTaskStatus(taskId, "IN_PROGRESS");
        }

        if (destination.droppableId === "COMPLETED") 
        {
          alert("Worker nie może zakończyć taska");
          return;
        }
        await loadTasks();
        return;
      }
      await updateTaskStatus(taskId, destination.droppableId);
      await loadTasks();
    } 
    catch (err) 
    {
      console.error("Błąd:", err);
    }
  }
  useEffect(() => 
    {
      const token = localStorage.getItem("token");
      if (!token) navigate("/auth");
      const loadProjects = async () => {
        const res = await getProjects();

        setProjects(res);
    };
    loadProjects();
    }, []);
  useEffect(() => 
  {
    if (!activeProject) return;
    const loadUsers = async () => 
      {
        const data = await getUsersByProject(activeProject.id);
        setUsers(data);
      };
    loadUsers();
  }, [activeProject]);
  useEffect(() => 
  {
    const refresh = () => 
    {
      loadTasks();
    }
    window.addEventListener("refreshData", refresh);
    return () => window.removeEventListener("refreshData", refresh);
  },[]);
  //usuwanie taska
  const handleDelete = async (id: number) => {
    await deleteTask(id);
    loadTasks();
  };
  //edycja
  const handleUpdate = async () => {
    await editTask(editingTask.id,{
      title: editingTask?.title,
      description: editingTask?.description
    });
    setEditingTask(null);
    
    loadTasks();
  };

  return (
    <div className="page-container ">
      {projectRole !== "WORKER" &&( <div className="card card-section">
        <h2>Dodaj zadanie</h2>
        <div className="task-form">

          <div className="form-group">
            <label>Nazwa zadania</label>
            <input 
              placeholder="Nazwa zadania"
              value={title}
              onChange={(e) => setTitle(e.target.value)}
            />
          </div>

          <div className="form-group wide">
            <label>Opis</label>
            <textarea
              placeholder="Opis"
              value={description}
              onChange={(e) => setDescription(e.target.value)}
            />
          </div>

          <div className="form-group">
            <label>Deadline</label>
            <input
              type="datetime-local"
              value={deadline}
              onChange={(e) => setDeadline(e.target.value)}
            />
          </div>

          <div className="form-group">
            <label>Liczba osób</label>
            <div className="slots-control">
              <input
                type="range"
                min={1}
                max={10}
                value={maxSlots}
                onChange={(e) => setMaxSlots(Number(e.target.value))}
              />
              <div className="slots-badge">👥 {maxSlots}</div>
            </div>
          </div>

          <div className="form-group wide">
            <p>Wybierz użytkowników</p>
            <div className="user-select-grid">
              {users.map((u)=>
              {
                const selected = userIds.includes(u.id);
                return(
                  <div key={u.id} 
                  className={`card user-chip ${selected ? "selected" : ""}`}
                  onClick={()=>{
                    if(selected)
                    {
                      setUserIds(prev=>prev.filter(id=>id!==u.id));     
                    }
                    else
                    {
                      setUserIds(prev=>[...prev, u.id]);
                    }
                  }}
                  >
                  {u.username} | {u.email}
                  </div>
                );
              })}
            </div>
          </div>
        </div>
        <button className="btn-primary" onClick={addTask}>
         ➕ Dodaj zadanie
        </button>
      </div>
      )}
      <div className="card card-section ">
        <DragDropContext onDragEnd={handleDragEnd}>
          <div className="kanban">
              <Droppable droppableId="TODO">
                {(provided) =>(
                  <div className="card column " ref={provided.innerRef}{...provided.droppableProps}>
                    <h3>DO ZROBIENIA</h3>
                    {todo.map((t, index) => (
                      <Draggable key={t.id} draggableId={t.id.toString()} index={index}>
                        {(provided) => (
                          <div 
                          ref={provided.innerRef} {...provided.draggableProps} {...provided.dragHandleProps} 
                          onDoubleClick={()=>setSelectedTask(t)}
                          className={`task-card card ${t.status.toLowerCase()}`}
                          style={{...provided.draggableProps.style,
                            transform: provided.draggableProps.style?.transform,
                          }}>
                            {t.title} 
                          </div>
                        )}
                      </Draggable>
                    ))}
                    {provided.placeholder}
                  </div>
                )}
              </Droppable>
                <Droppable droppableId="IN_PROGRESS">
                {(provided) =>(
                  <div className="column card" ref={provided.innerRef}{...provided.droppableProps}>
                    <h3>W REALIZACJI</h3>
                    {[...waiting, ...inprogress].map((t, index) => (
                      <Draggable 
                        key={t.id} 
                        draggableId={t.id.toString()}
                        index={index}
                        isDragDisabled={t.status==="WAITING"}>
                        {(provided) => (
                          <div 
                          ref={provided.innerRef} {...provided.draggableProps} {...provided.dragHandleProps}
                          onDoubleClick={()=>setSelectedTask(t)}
                          className={`task-card card ${t.status.toLowerCase()}`}
                          style={{...provided.draggableProps.style,
                            transform: provided.draggableProps.style?.transform,
                          }}>
                            <div>{t.title}</div>
                            <div>
                              👥 {(t.assignedCount ?? 0)} / {t.maxSlots}
                            </div>
                            {t.status === "WAITING" && <div>🔒 Przejęty</div>}
                            {t.status === "IN_PROGRESS" && <div>🟢 Otwarty</div>}
                            
                            {canJoin(t) && (
                              <button
                                style={{ position: "relative", zIndex: 10 }}
                                onClick={async (e) => 
                                {                     
                                  e.stopPropagation();
                                  const userId = users.find(u => u.email === currentUser?.sub)?.id;
                                  if (!userId) return;
                                  await requestAssignTask(t.id, userId);
                                  await loadTasks();
                                  window.dispatchEvent(new Event("refreshNotifications"));
                                }}
                              >
                                ZGŁOŚ SIĘ
                              </button>                       
                            )}

                              {isManager(t) && t.requests?.length > 0 && (
                                <div className="request-panel">
                                  {Array.isArray(t.requests) && t.requests.map(r => (
                                    <div key={r.id}>
                                      {r.user.username}
                                    <button onClick={async () => 
                                    {
                                      await acceptRequest(r.id);
                                      await loadTasks();
                                    }}>✔</button>

                                    <button onClick={async () => 
                                    {
                                      await rejectRequest(r.id);
                                      await loadTasks();
                                    }}>✖</button>
                                    </div>
                                  ))}
                                </div>
                              )}
                          </div>
                        )}
                      </Draggable>
                    ))}
                    {provided.placeholder}
                  </div>
                )}
              </Droppable>
              <Droppable droppableId="ACCEPTANCE">
                {(provided) => (
                  <div className="column card"
                  ref={provided.innerRef}
                  {...provided.droppableProps}
                  >
                    <h3>DO AKCEPTACJI</h3>
                    {submitted.map((t, index) =>(
                      <Draggable key={t.id}
                      draggableId={t.id.toString()}
                      index={index}
                      >
                        {(provided) =>(
                          <div ref={provided.innerRef}{...provided.draggableProps}{...provided.dragHandleProps}
                          onDoubleClick={()=>setSelectedTask(t)}
                          className={`task-card card ${t.status.toLowerCase()}`}
                          style= {{
                            ...provided.draggableProps.style,
                          }}>
                            {t.title}
                          </div>
                        )}
                      </Draggable>
                    ))}
                    {provided.placeholder}
                  </div>
                )}
              </Droppable>
              <Droppable droppableId="COMPLETED">
                {(provided) =>(
                  <div className="column card" ref={provided.innerRef}{...provided.droppableProps}>
                    <h3>ZAKOŃCZONE</h3>
                    {completed.map((t, index) => (
                      <Draggable key={t.id} draggableId={t.id.toString()} index={index}>
                        {(provided) => (
                          <div 
                          ref={provided.innerRef}
                          {...provided.draggableProps}
                            {...provided.dragHandleProps} 
                            onDoubleClick={()=>setSelectedTask(t)}
                          className={`task-card card ${t.status.toLowerCase()}`}
                          style={{...provided.draggableProps.style,
                            transform: provided.draggableProps.style?.transform,
                          }}>
                            {t.title}
                          </div>
                          
                        )}
                      </Draggable>
                    ))}
                    {provided.placeholder}
                  </div>
                )}
              </Droppable>
          </div>
        </DragDropContext>
      </div>
      <div className="task-list">
        {filterTask.map(t => (  
        <div key={t.id} className="task-row" onDoubleClick={()=>setSelectedTask(t)}>
          <div className="task-header" >
            <span className="task-title">{t.title}</span>
              <span className={`status-badge ${t.status.toLowerCase()}`}>
                {t.status}
              </span>
            </div>
            <div className="task-meta">
              👤 {t.managerEmail || "brak"}
              <span>👥 {t.assignedCount}/{t.maxSlots}</span>
            </div>
            <div className="task-actions">
              {projectRole !== "WORKER" && (
                <div>                 
                  Edytuj: <button className="btn btn-edit" onClick={(e) =>{e.stopPropagation(); setEditingTask(t)}}>✏️ Edytuj</button>                             
                  Usuń zadanie: <button className="btn btn-danger" onClick={(e) =>{e.stopPropagation(); handleDelete(t.id)}}>❌ Usuń</button>
                </div>
              )}

              {editingTask?.id===t.id && projectRole !== "WORKER" && (
                <div>

                  <input
                    placeholder={editingTask.title}
                    value={editingTask.title}
                    onChange={(e) =>
                      setEditingTask({ ...editingTask, title: e.target.value })
                    }
                  />
                  <input
                    placeholder={editingTask.description}
                    value={editingTask.description}
                    onChange={(e) =>
                      setEditingTask({ ...editingTask, description: e.target.value })
                    }
                  />
                  <button onClick={handleUpdate}>Zapisz</button>
                </div>
              )}
            </div>
          </div>             
        ))}
        </div>
        {selectedTask && (
          <div className="modal">
            <div className="modal-content">

              <h2 className="modal-title">{selectedTask.title}</h2>
              
              <div className="modal-section">
                <p><b>Opis: </b>{selectedTask.description}</p>
                <p><b>Status: </b> {selectedTask.status}</p>
                <p><b>Manager: </b> {selectedTask.managerEmail || "brak"}</p>
              </div>
              <div className="modal-section">
                <p><b>Utworzono: </b> {selectedTask.createdAt ? new Date(selectedTask.createdAt).toLocaleString() : "brak"}</p>
                <p><b>Deadline: </b> {selectedTask.deadline ? new Date(selectedTask.deadline).toLocaleString() : "brak"}</p>
              </div>
              {isAssigned(selectedTask) && selectedTask.status === "IN_PROGRESS" && (
                 <div className="modal-section">
                    <h4>Oddaj zadanie</h4>
                    <textarea
                      placeholder="Opisz co zostało wykonane..."
                      value={note}
                      onChange={(e) => setNote(e.target.value)}
                    />

                    <input
                      placeholder="Link do pliku (opcjonalnie)"
                      value={fileUrl}
                      onChange={(e) => setFileUrl(e.target.value)}
                    />
                    <div className="actions">
                      <button className="btn btn-primary" onClick={async () => {
                        await updateTaskStatus(selectedTask.id, "ACCEPTANCE", {
                          note,
                          fileUrl
                        });

                        setNote("");
                        setFileUrl("");
                        setSelectedTask(null);
                        await loadTasks();
                      }}>
                        Wyślij do akceptacji
                      </button>
                    </div>
                </div>
              )}

              {selectedTask.status === "ACCEPTANCE" || selectedTask.status === "COMPLETED" && (
                 <div className="modal-section">
                  <h4>Oddane zadanie</h4>
                  <p><b>Notatka:</b><br/>{selectedTask.note || "Brak opisu"}</p>

                  <p>
                    Plik:
                    {selectedTask.url ? (
                      <a href={selectedTask.url} target="_blank" className="file-link">
                        📄 Otwórz plik
                      </a>
                    ) : (
                      <p>Brak pliku</p>
                    )}
                  </p>
                </div>
              )}

              <button className="btn btn-danger" onClick={() => {
                setSelectedTask(null);
                setNote("");
                setFileUrl("");
              }}>
                ❌ Zamknij
              </button>

            </div>
          </div>
        )}
      </div>
      
  );
}