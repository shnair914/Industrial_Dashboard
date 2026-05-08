import React from 'react'
import { useState } from 'react'

const SimulationForm = ({ onSubmit }) => {
    
    const [formData, setFormData] = useState({
        refluxRatio: 2.0,
        columnPressure: 50,
        feedFlowRate: 100,
        feedCompositionLK: 0.45,
        feedCompositionHK: 0.30,
        feedCompositionSevenCb: 0.10,
        feedCompositionEightOcb: 0.10,
        feedCompositionFiveCt: 0.05,
        feedTemperature: 350,
    });

    function handleChange(event){

        setFormData({...formData,
            [event.target.name]: Number(event.target.value)
        })
    }

    function handleSubmit(event){
        event.preventDefault();
        onSubmit(formData);
    }
  
    return (
        
        <form
        onSubmit={handleSubmit}
        className='bg-white p-6 rounded shadow-md'
        >

            <h2 className='text-xl font-bold mb-4'>
                Simulation Inputs
            </h2>
            <div className='grid grid-cols-2 gap-4'>

                <input
                type='number'
                step='0.01'
                name='refluxRatio'
                value={formData.refluxRatio}
                onChange={handleChange}
                placeholder='Reflux Ratio'
                className='border p-2 rounded'
                />

                <input
                type='number'
                step='0.01'
                name='columnPressure'
                value={formData.columnPressure}
                onChange={handleChange}
                placeholder='Column Pressure'
                className='border p-2 rounded'
                />

                <input
                type='number'
                step='0.01'
                name='feedFlowRate'
                value={formData.feedFlowRate}
                onChange={handleChange}
                placeholder='Feed Flow Rate'
                className='border p-2 rounded'
                />

                <input
                type='number'
                step='0.01'
                name='feedCompositionLK'
                value={formData.feedCompositionLK}
                onChange={handleChange}
                placeholder='LK Composition'
                className='border p-2 rounded'
                />

                <input
                type='number'
                step='0.01'
                name='feedCompositionHK'
                value={formData.feedCompositionHK}
                onChange={handleChange}
                placeholder='HK Composition'
                className='border p-2 rounded'
                />

                <input
                type='number'
                step='0.01'
                name='feedCompositionSevenCb'
                value={formData.feedCompositionSevenCb}
                onChange={handleChange}
                />
            </div>

        </form>
            
      
  )
}

export default SimulationForm