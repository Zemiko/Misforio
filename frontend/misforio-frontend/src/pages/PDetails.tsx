import { useParams } from "react-router-dom";
import { useEffect, useState } from "react";
import { getTasksByProject } from "../api/tasks.api";
import type { Task } from "../types/Task";

export default function PDetails()
{
    const {id} = useParams();
    const[tasks, setTasks] = useState<Task[]>([]);

    useEffect(() =>
    {
        const load = async() =>
        {
             if(!id) return;
             const data = await getTasksByProject(Number(id));
             setTasks(data);
        }
        load();
    }, [id]);

    return (
        <div>
            <h2>Projekt nr. {id}</h2>
            <ul>
                {tasks.map((t) => (
                    <li key={t.id}>
                    {t.title} - {t.status}
                    </li>
                ))}
            </ul>
        </div>
    );
}