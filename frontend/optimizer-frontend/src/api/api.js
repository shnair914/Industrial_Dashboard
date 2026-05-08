const BASE_URL = "http://localhost:8080/auth";

export async function register(username, password){
    const res = await fetch(`${BASE_URL}/register`, {
        method: "POST",
        headers: {"Content-type": "application/json"},
        body: JSON.stringify({username, password})
    });

    if(!res.ok) throw new Error("Registration failed");
}

export async function login(username, password){
    const res = await fetch(`${BASE_URL}/login`, {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify({ username, password})
    });

    if(!res.ok) throw new Error("Login failed");

    return res.json();
}

// export async function startOptimization(requestData){
//     const token = localStorage.getItem("token");

//     const res = await fetch(`${BASE_URL}/optimize`, {
//         method: "POST",
//         headers: {
//             "Content-Type": "application/json",
//             "Authorization": `Bearer ${token}`,
//         },
//         body: JSON.stringify(requestData)
//     });

//     return res.json();
// }

// export async function getOptimization(runId, page = 0, size = 10){
//     const token = localStorage.getItem('token');

//     const res = await fetch(`${BASE_URL}/optimization/${runId}?page=${page}&size=${size}`,
//         {
//             headers: {
//                 "Authorization": `Bearer ${token}`
//             }
//         }
//     );

//     return res.json();
// }