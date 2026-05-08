import basicurl from "./axios";
import type { User } from "../types/User";
import { ExpandIcon } from "lucide-react";
import { data } from "react-router-dom";

export const getUsers = async (): Promise<User[]> => 
{
  const response = await basicurl.get("/api/users?size=100");
  return response.data.content; 
};
export const createUser = async (username:string, password:string, email:string): Promise<User> =>
{
    const response = await basicurl.post("/api/users", { username, password, email });
    return response.data;
};
export const getMe = async() =>
{
  const res = await basicurl.get("/api/users/me");
  return res.data
};
export const updateMe  = async(data: any) =>
{
  try 
  {
    const res = await basicurl.put("/api/users/me",data);
    return(res.data);
  } 
  catch(err)
  {
  console.error("User fetch error", err);
  }
};
export const deleteMe = async(id:number)=>
{
  await basicurl.delete(`api/users/${id}`);
}
export const getUsersByProject = async (projectId: number) =>
{
  const res = await basicurl.get(`/api/users/project/${projectId}`);
  return res.data
}
export const inviteUser = (email: string, projectId:number) =>
{
  return basicurl.post(`/api/users/${projectId}/invite`,null,{params:{email}});
}
export const deleteFromProj = (id:number, projectId: number)=>
{
  return basicurl.delete(`/api/users/${projectId}/users/${id}`);
}
export const updateUserRole = (projectId: number, id: number, role: string) =>
{
  return basicurl.patch(`/api/users/${projectId}/users/${id}/role`, {role});
}
export const changePassword = async(data: any)=>
{
  const res = await basicurl.put("/api/users/change-password", data);
  return res.data;
}