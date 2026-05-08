import {useEffect, useState} from 'react'
import {useNavigate} from 'react-router-dom'
import SimulationForm from '../components/SimulationForm'
import ProgressBar from '../components/ProgressBar'
import ResultsTable from '../components/ResultsTable'
import {runSimulation} from '../api/simulation'
import {startOptimization, getOptimizationStatus} from '../api/optimization'
import {logout} from '../utils/auth'

const Dashboard = () => {
    
    const navigate = useNavigate()
    const [simulation, setSimulation] = useState(null)
    const [simulationLoading, setSimulationLoading] = useState(false)
    const [optimizationLoading, setOptimizationLoading] = useState(false)
    const [runId, setRunId] = useState(null)
    const [progress, setProgress] = useState(0)
    const [status, setStatus] = useState('')
    const [completed, setCompleted] = useState(false)
    const [error, setError] = useState('')

    async function handleSimulation(formData){
        try {
            setSimulationLoading(true);
            setError("");

            const response = runSimulation(
                formData,
                'Base Simulation'
            )

            setSimulation(response);
            
        } catch (error) {
            setError(error.message);
            
        } finally{
            setSimulationLoading(false);
        }

    }

    async function handleOptimization(){
        try {
            setOptimizationLoading(true);

            setCompleted(false);

            setProgress(0);
            
            setStatus('STARTING');

            const response =  startOptimization(
                simulation.id
            );

            setRunId(response.id);

        } catch (error) {
            setError(error.message);
            
        } finally{
            setOptimizationLoading(false);
        }

    }

    useEffect(() => {

        if(!runId){
            return;
        }
        
        const interval = setInterval( async () => {

            try {
                const response = getOptimizationStatus(runId);
                setProgress(response.progress);
                setStatus(progress.status);

                if(response.status === 'COMPLETED'){
                    setCompleted(true);
                    clearInterval(interval)
                }

                if(response.status === 'FAILED'){
                    setError(response.error);
                    clearInterval(interval);
                }


                
                } catch (error) {
                    console.error(error);
                    clearInterval(interval);
            } 
        }, 1000)

    }, [runId]);

    function handleLogout(){

        logout();

        navigate('/');
    }

  return (
    <div className='max-w-7xl mx-auto p-6'>

      <div className='flex justify-between items-center mb-6'>

        <h1 className='text-3xl font-bold'>
          Vacuum Distillation Optimization Dashboard
        </h1>

        <button
          onClick={handleLogout}
          className='bg-red-500 text-white px-4 py-2 rounded'
        >
          Logout
        </button>

      </div>

      {error && (

        <div className='bg-red-100 text-red-700 p-4 rounded mb-4'>
          {error}
        </div>
      )}

      <SimulationForm onSubmit={handleSimulation} />

      {simulationLoading && (

        <div className='mt-4'>
          Running simulation...
        </div>
      )}

      {simulation && (

        <div className='bg-white p-6 rounded shadow-md mt-6'>

          <h2 className='text-xl font-bold mb-4'>
            Simulation Results
          </h2>

          <div className='grid grid-cols-2 gap-4'>

            <div>
              Total Cost: {simulation.totalCost}
            </div>

            <div>
              Operating Cost: {simulation.operatingCost}
            </div>

            <div>
              Number of Stages: {simulation.numberOfStages}
            </div>

            <div>
              Min Reflux: {simulation.minReflux}
            </div>

          </div>

          <button
            onClick={handleOptimization}
            disabled={optimizationLoading}
            className='bg-green-500 text-white px-4 py-2 rounded mt-6'
          >
            Run Optimization
          </button>

        </div>
      )}

      {runId && (

        <ProgressBar
          progress={progress}
          status={status}
        />
      )}

      {completed && (

        <ResultsTable runId={runId} />
      )}

    </div>

  )
}

export default Dashboard