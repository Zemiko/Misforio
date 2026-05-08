import {useEffect, useRef} from "react";
import { useSearchParams,useNavigate } from "react-router-dom";
import basicurl from "../api/axios";

export default function VerifyPage()
{
    const [parms]= useSearchParams();
    const navigate = useNavigate();
    const didRun = useRef(false);
    useEffect(()=>
    {
        if(didRun.current) return;
        didRun.current = true;
        const verify=async()=>
        {
            try
            {
                const token= parms.get("token");
                await basicurl.get(`api/auth/verify?token=${token}`);
                console.log("REDIRECT -> verified true");
                navigate("/auth", 
                {
                    state: { verified: true }
                });
            }
            catch
            {
                console.log("REDIRECT -> verified false")
                navigate("/auth", 
                {
                    state: { verified: false }
                });
            }
        }
        verify();
    },[]);
    return(<p>Aktywacja konta...</p>);
}