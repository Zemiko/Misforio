import axios from "axios";

const basicurl = axios.create({baseURL: "http://localhost:8080",});

basicurl.interceptors.request.use((config) =>
{
    const token = localStorage.getItem("token");
    if(token)
    {
        config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
    config.headers["Content-Type"] = "application/json";
});
export default basicurl;