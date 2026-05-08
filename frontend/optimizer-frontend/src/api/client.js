import { getToken } from "../utils/auth";

const BASE = "http://localhost:8080";

export async function apiFetch(path, options = {}){
    const token = getToken();

    const res = await fetch(`${BASE}${path}`, {
        ...options,
        headers: {
            "Content-type": "application/json", 
            ...(token && {Authorization: `Bearer ${token}`}),
        },
    });

    if(!res.ok){
        throw new Error(await res.text());
    }

    return res.json();

}