import basicurl from "./axios";
import type { Project } from "../types/Project";

export const getProjects = async (): Promise<Project[]> => 
{
    const responce = await basicurl.get("/api/projects?size=100");
    return responce.data.content;
}
// stwórz projekt
export const createProject = async(title: string, description: string): Promise<Project> =>
{
    const responce = await basicurl.post("/api/projects", 
        {
            title,
            description
        });
    return responce.data;
}
// weż listę projektów dla użytkownika
export const getUserProjects = async()=>
{
    const res = await basicurl.get("/api/projects/my");
    return res.data;
}
// dołączenie do projektu
export const joinProject = async(inviteCode: string) =>
{
    const res = await basicurl.post(`/api/projects/join?code=${inviteCode}`);
    return res.data;
}

// usunięcie projektu
export const deleteProject = (id: number) => basicurl.delete(`/api/projects/${id}`);
// wyjście użytkownika z projektu
export const leaveProject = (id: number) => basicurl.delete(`/api/projects/${id}/leave`);
