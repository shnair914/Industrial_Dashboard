import { apiFetch } from "./client";

export function runSimulation(data, simulationName){
        apiFetch(`/run/?simulationName=${simulationName}`, {
            method: "POST",
            body: JSON.stringify(data),
        });
}