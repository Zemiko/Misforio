import { useEffect, useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { login, register } from "../api/auth.api";
import basicurl from "../api/axios";

export default function AuthPage() 
{
    const [mode, setMode] = useState<"login" | "register" | "forgot">("login");
    const [email, setEmail] = useState("");
    const location = useLocation();
    const navigate = useNavigate();
    const [form, setForm] = useState(
    {
        username: "",
        email: "",
        password: "",
        confirmPassword: ""
    });

    const handleChange = (e) => 
    {
        setForm(
        {
            ...form,
            [e.target.name]: e.target.value
        });
    };

    //LOGIN
    const handleLogin = async () => {
    try 
    {
      const res = await login(
        {
            email: form.email,
            password: form.password
        });
            
            localStorage.setItem("token", res);
            navigate("/projects");
        } 
        catch (err) 
        {
            alert("Błąd logowania");
        }
    };

    //REJESTRACJA
    const handleRegister = async () => 
    {
        if (form.password !== form.confirmPassword) 
            {
                return alert("Hasła się nie zgadzają");
            }

        try 
        {

        setMode("login");
        alert("Konto utworzone! W celu aktywacji kliknij w link aktywacyjny wysłany na twój email");
        await register(form);
        
        } 
        catch (err) 
        {
        alert("Błąd rejestracji");
        }
    };
    //ZAPOMNIAŁEM HASŁA
    const handleForgot = async()=>
    {
        try
        {
            setMode("login")
            alert("Email wysłany");
            await basicurl.post("/api/auth/forgot-password",null,{params:{email}})
        }
        catch
        {
            alert("Błąd wysyłki");
        }
    }
    return (
        <div className="auth-page">
            <div className="auth-header">
                <h1 className="logo">MISFORIO</h1>
                <p className="subtitle">
                    Zarządzaj projektami, zadaniami i zespołem w jednym miejscu
                </p>
        </div>
        <div className="auth-card">
            <h2>
                {mode === "login"
                ? "Logowanie"
                : mode === "register"
                ? "Rejestracja"
                : "Reset hasła"}
            </h2>
            {location.state?.verified && mode === "login" && (
                <p style={{ color: "green" }}>
                Konto zostało aktywowane. Możesz się zalogować.
                </p>
            )}

            {location.state?.verified === false && mode === "login" && (
                <p style={{ color: "red" }}>
                Konto jest już aktywne lub link wygasł.
                </p>
            )}
            {location.state?.reset && mode === "login" && (
                <p style={{ color: "green" }}>
                Hasło zostało zmienione.
                </p>
            )}

            {mode === "login" && (
                <>
                <input
                    name="email"
                    placeholder="Email"
                    onChange={handleChange}
                />

                <input
                    name="password"
                    type="password"
                    placeholder="Hasło"
                    onChange={handleChange}
                />

                <button onClick={handleLogin}>
                    Zaloguj
                </button>
                </>
            )}

            {mode === "register" && (
                <>
                <input
                    name="username"
                    placeholder="Username"
                    onChange={handleChange}
                />

                <input
                    name="email"
                    placeholder="Email"
                    onChange={handleChange}
                />

                <input
                    name="password"
                    type="password"
                    placeholder="Hasło"
                    onChange={handleChange}
                />

                <input
                    name="confirmPassword"
                    type="password"
                    placeholder="Powtórz hasło"
                    onChange={handleChange}
                />

                <button onClick={handleRegister}>
                    Zarejestruj
                </button>
                </>
            )}

            {mode === "forgot" && (
                <>
                <input
                    placeholder="Email"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                />

                <button onClick={handleForgot}>
                    Resetuj hasło
                </button>
                </>
            )}

            <p className="auth-links">

                {mode === "login" && (
                <>
                    Nie masz konta?{" "}
                    <span onClick={() => {
                    setMode("register");
                    navigate("/auth", { replace: true });
                    }}>
                    Zarejestruj się
                    </span>

                    <br /><br />

                    Zapomniałeś hasła?{" "}
                    <span onClick={() => {
                    setMode("forgot");
                    navigate("/auth", { replace: true });
                    }}>
                    Przypomnij hasło
                    </span>
                </>
                )}

                {mode !== "login" && (
                <>
                    Masz konto?{" "}
                    <span onClick={() => {
                    setMode("login");
                    navigate("/auth", { replace: true });
                    }}>
                    Zaloguj się
                    </span>
                </>
                )}
            </p>
        </div>
    </div>
  );
}