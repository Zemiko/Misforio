import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { getMe, updateMe, deleteMe, changePassword } from "../api/users.api";
import { useSearchParams } from "react-router-dom";
import { useProjectRole } from "../context/ProjectRoleContext";
export default function ProfilePage()
{
    const [user, setUser] = useState(null);
    const [edit, setEdit] = useState(false);
    const [passEdit, setPassEdit] = useState(false);
    const [form, setForm] = useState({});
    const [originalUser, setOriginalUser] = useState(null);
    const [loading, setLoading]= useState(null);
    const {projectRole} = useProjectRole();
    const navigate = useNavigate();
    useEffect(() => {
        const fetchUser = async () => 
        {
            try 
            {
                const data = await getMe();
                setUser(data);
                setForm(data);
                setOriginalUser(data);
            } 
            catch (err) 
            {
            console.error(err);
            }
        };
        fetchUser();
    }, []);
    const handleCancel =() =>
    {
        setForm(originalUser);
        setEdit(false);
    }
    const handleChange = (e) => 
    {
        setForm({
            ...form,
            [e.target.name]: e.target.value
        });
    };
    const handleSave = async () => 
    {
        setLoading(true);
        try
        {
            await updateMe(form);
            const freshUser = await getMe();
            setUser(freshUser);
            setOriginalUser(freshUser)
            setEdit(false);
        }
        catch(e)
        {
            alert("Błąd zapisu");
        }
        setLoading(false);

    };
    const handleDelete = async () => 
    {
        await deleteMe(user.id);
        localStorage.removeItem("token");
        navigate("/auth");
    };
    const handlePassChange = async() =>
    {
        try
        {
            await changePassword(
            {currentPassword:form.currentPassword,
            newPassword:form.newPassword,confirmPassword:form.confirmPassword});
            alert("Hasło zostało zmienione.");
            setPassEdit(false);
            setForm({...originalUser,currentPassword:"",newPassword:"",confirmPassword:""});
        }
        catch(e:any)
        {
            const msg =e.response?.data?.error || ""
            if(msg.includes("Nieprawidłowe obecne hasło"))
            {
                alert("Podane hasło jest nieprawidłowe.");
            }
            else if(msg.includes("Hasła nie są zgodne"))
            {
                alert("Hasła nie są takie same");
            }
            else if(msg.includes("Nowe hasło musi być inne niż obecne"))
            {
                alert("Nowe hasło jest takie samo jak stare");
            }
            else
            {
                alert("Nie udało się zmienić hasła");
            }
        }

    }
    if(!user) return <p>Loading...</p>;
    return(
        <div className="profile-container card">
            <h1>Profil użytkownika</h1>
            <h2>Twoje dane:</h2>
            <img 
                className="profile-avatar"
                src={user.avatarUrl || "https://picsum.photos/120"}
                alt="avatar"
            />
            <p className="profile-field"><b>Email:</b>{user.email}</p>
            <p className="profile-field"><b>Nickname:</b>{user.username}</p>
            <p className="profile-field"><b>Rola:</b>{projectRole || "Brak Projektu"}</p>
            {edit ? (
                <>
                    <div className="profile-edit">
                        <label>Imię</label>
                        <input
                            name="firstName"
                            value={form.firstName || ""}
                            onChange={handleChange}
                        />
                    </div>
                    <div className="profile-edit">
                        <label>Nazwisko</label>
                        <input
                            name="lastName"
                            value={form.lastName || ""}
                            onChange={handleChange}
                        />
                    </div>
                    <div className="profile-edit">
                        <label>Avatar</label>
                        <input
                            name="avatarUrl"
                            value={form.avatarUrl || ""}
                            onChange={handleChange}
                        />
                    </div>
                    <button className="btn-green" onClick={handleSave} disabled={loading}>{loading? "Zapisywanie...": "💾 Zapisz"}</button>
                </>
            ):(
                <>
                <p className="profile-field"><b>Imię:</b>{user.firstName}</p>
                <p className="profile-field"><b>Nazwisko:</b>{user.lastName}</p>
                </>
            )}
            {passEdit &&(
                <>
                <div className="profile-edit">
                    <label>Obecne hasło</label>
                    <input type="password" name="currentPassword"
                    value={form.currentPassword ||""}
                    onChange={handleChange}/>
                </div>
                <div className="profile-edit">
                    <label>Nowe hasło</label>
                    <input type="password" name="newPassword"
                    value={form.newPassword ||""}
                    onChange={handleChange}/>
                </div>
                <div className="profile-edit">
                    <label>Powtórz hasło</label>
                    <input type="password" name="confirmPassword"
                    value={form.confirmPassword ||""}
                    onChange={handleChange}/>
                </div>
                <button className="btn-green" onClick={handlePassChange}>
                    📝Zapisz hasło
                </button>
                </>
                

                
            )}

            <div className="profile-buttons">
                <button className="btn-green" onClick={() => setEdit(!edit)}>
                    {edit ? "❌ Anuluj":"✏️ Edytuj"}
                </button>
                <button className="btn-gray" onClick={()=>setPassEdit(!passEdit)}>
                    {passEdit ? "❌ Anuluj":"🔐 Zmień hasło"}
                </button>
                <button className="btn-red" onClick={handleDelete}>
                    🗑 Usuń konto
                </button>
            </div>
        </div>
    );
}
