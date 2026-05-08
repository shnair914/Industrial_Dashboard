import { apiFetch } from "./client";

export function startOptimization(simulationId){
    return apiFetch(`/optimize/${simulationId}`, {
        method: "POST"
    });
}

export function getOptimizationStatus(runId){
    return apiFetch(`/optimize/${runId}/status`);
}

export function getOptimizationResults(runId, page = 0, size = 20) {
  return apiFetch(`/optimize/${runId}/results?page=${page}&size=${size}`);
}