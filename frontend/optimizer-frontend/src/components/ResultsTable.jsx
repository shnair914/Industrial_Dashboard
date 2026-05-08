import { useEffect, useState } from 'react'

import { getOptimizationResults } from '../api/optimization'

export default function ResultsTable({ runId }) {

  const [results, setResults] = useState([])
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    loadResults()
  }, [page])

  async function loadResults() {

    try {
      setLoading(true)
      const response = await getOptimizationResults(
        runId,
        page,
        10
      )
      setResults(response.content)
      setTotalPages(response.totalPages)
    } catch (error) {
      console.error(error)
    } finally {
      setLoading(false)
    }
  }

  if (loading) {
    return (
      <div className='mt-4'>
        Loading results...
      </div>
    )
  }

  return (
    <div className='mt-6 bg-white rounded shadow-md p-4'>
      
      <h2 className='text-xl font-bold mb-4'>
        Optimization Results
      </h2>

      <table className='w-full border-collapse'>

        <thead>

          <tr className='bg-gray-200'>

            <th className='border p-2'>Pressure</th>
            <th className='border p-2'>Reflux</th>
            <th className='border p-2'>Total Cost</th>
            <th className='border p-2'>Stages</th>
            <th className='border p-2'>Feasible</th>

          </tr>

        </thead>

        <tbody>

          {results.map((candidate) => (

            <tr
              key={candidate.id}
              className={
                candidate.bestCandidate
                  ? 'bg-green-100'
                  : ''
              }
            >

              <td className='border p-2'>
                {candidate.columnPressure}
              </td>

              <td className='border p-2'>
                {candidate.refluxRatio}
              </td>

              <td className='border p-2'>
                {candidate.totalCost}
              </td>

              <td className='border p-2'>
                {candidate.numberOfStages}
              </td>

              <td className='border p-2'>
                {candidate.feasible
                  ? 'YES'
                  : 'NO'}
              </td>

            </tr>
          ))}

        </tbody>

      </table>

      <div className='flex justify-between mt-4'>

        <button
          disabled={page === 0}
          onClick={() => setPage(page - 1)}
          className='bg-gray-300 px-4 py-2 rounded'
        >
          Previous
        </button>

        <span>
          Page {page + 1} of {totalPages}
        </span>

        <button
          disabled={page >= totalPages - 1}
          onClick={() => setPage(page + 1)}
          className='bg-gray-300 px-4 py-2 rounded'
        >
          Next
        </button>

      </div>

    </div>

  )
}