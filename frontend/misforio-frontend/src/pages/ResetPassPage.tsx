import { useState } from "react";
import { useSearchParams, useNavigate } from "react-router-dom";
import basicurl from "../api/axios";

export default function ResetPassPage()
{
    const [ parms ] = useSearchParams();
    const [password, setPassword] = useState("");
    const [confirmPassword, setConfirmPassword] = useState("");
    const navigate = useNavigate();
    const token = parms.get("token");

    const handleReset = async() =>
    {
        if(password !== confirmPassword)
        {
            return alert("Hasła nie są takie same");
        }
        try
        {
            await basicurl.post("/api/auth/reset-password", null, {params:{token, newPassword:password}});
            alert("Hasło zmienione");
            navigate("/auth",{state: {reset:true}});
        }
        catch
        {
            alert("Link wygasł")
        }
    }
    return(
        <div className="auth-page">
            <div className="auth-card">
                <h2>Ustaw nowe hasło</h2>
                <input type="password"
                placeholder="Nowe hasło"
                value={password}
                onChange={(e)=>setPassword(e.target.value)}/>
                <input type="password"
                placeholder="Powtórz hasło"
                value={confirmPassword}
                onChange={(e)=>setConfirmPassword(e.target.value)}/>
                <button onClick={handleReset}>
                    Zmień hasło
                </button>
            </div>
        </div>
    );
}