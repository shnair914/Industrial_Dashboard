import React from 'react'

const ProgressBar = ({ progress, status }) => {
  return (
    <div className='w-full mt-4'>
        <div className='flex justify-between mb-2'>
          <span className='font-semibold'>
            Status: {status}
          </span>

          <span>
              {progress}%
          </span>
        </div>
   
        <div className='w-full bg-gray-300 rounded h-6 pt-3'>
            <div className='bg-green-500 h-6 rounded text-center text-white' style={{width: `${progress}%`}}>

            </div>
        </div>
     </div>
  )
}

export default ProgressBar