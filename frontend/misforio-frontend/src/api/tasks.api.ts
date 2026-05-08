import basicurl from "./axios";
import type { Task } from "../types/Task";

//wszystkie taski
export const getTasks = async (): Promise<Task[]> => 
{
    const response = await basicurl.get("/api/tasks?size=100");
    return response.data.content;
}
//Tworzenie taska
export const createTask = async(
    title: string,
    description: string,
    projectId: number,
    userIds: number[],
    deadline?: string,
    maxSlots?: number)=>
{
    const response = await basicurl.post( `/api/tasks/project/${projectId}`, 
        { 
            title,
            description,
            status: "TODO",
            userIds,
            deadline,
            maxSlots
        }
    );
    return response.data;
}
// taski dla projektu
export const getTasksByProject = async (projectId: number) =>
{
    const response = await basicurl.get(`/api/tasks/project/${projectId}`);
    const data = response.data;
    return Array.isArray(data) ? data : data.content || [];;
}
// update statusu
export const updateTaskStatus = async (id: number, status: string, extra?: any) => 
{
    return basicurl.put(`/api/tasks/${id}/status`,
        {
            status,
            ...extra
        });
}
// zgłoszenia
export const requestAssignTask = (taskId: number, userId:number) =>
{
    return basicurl.post(`/api/tasks/${taskId}/request/${userId}`);
}
// przyjęcie taska
export const acceptRequest = async(requestId: number) =>
{
    return basicurl.post(`/api/requests/${requestId}/accept`);
}
// odrzucenie taska
export const rejectRequest = async (requestId: number) =>
{
    return basicurl.post(`/api/requests/${requestId}/reject`);
}
// wzięcie taska
export const takeTask = async (taskId: number) =>
{
    return basicurl.post(`/api/tasks/${taskId}/take`);
}
// usunięcie taska
export const deleteTask = (id: number) => basicurl.delete(`/api/tasks/${id}/delete`);
// edycja taska
export const editTask = (id: number, data: any) => basicurl.patch(`/api/tasks/${id}/edit`, data);
//wysyłanie pliku url i opisu
export const submitTask = (taskId: number, data: { note?: string; fileUrl?: string }) => basicurl.post(`/api/tasks/${taskId}/submit`, data);