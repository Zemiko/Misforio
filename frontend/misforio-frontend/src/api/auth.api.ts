import basicurl from "./axios";

export const login = async(data: any) =>
{
    const responce = await basicurl.post("/api/auth/login", data);
    return responce.data;
};
export const register = (data: any)=>
{
    return basicurl.post("/api/auth/register", data);
}
export const isLogged = () =>
{
    return !!localStorage.getItem("token");
}
export const logout = () =>
{
    localStorage.removeItem("token");
    localStorage.removeItem("activeProject");
    window.location.href = "/auth";
}
export const getUserFromToken=()=>
{
    const token = localStorage.getItem("token");
    if(!token) return null;
    const payload = JSON.parse(atob(token.split(".")[1]));
    return payload;
}
