import React from 'react'
import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { register } from '../api/api'
 

const Register = () => {

    const navigate = useNavigate();
    const [username, setUsername] = useState("");
    const [password, setPassword] = useState("");
    const [error, setError] = useState("");

    async function handleRegistration(e){
      e.preventDefault();
      
      try {
          await register(username, password);
          navigate("/");
      } catch (error) {
        setError("Registration Failed");
      }
    }

  return (
    <div className='flex justify-center items-center h-screen'>
      <form action="" onSubmit={handleRegistration} className='bg-white p-8 rounde w-96 shadow-md'>
        <h1 className='text-2xl font-bold mb-6'>Register</h1>

        <input 
          type="text"
          placeholder='Username' 
          value={username}
          onChange={(e) => setUsername(e.target.value)}
          className='border p-2 rounded w-full mb-4'  
        />

        <input 
          type="password"
          placeholder='Password'
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          className='border p-2 rounded w-full mb-4' 
        />

        {error && (
          <div className='text-red-500 mb-4'>
            {error}
          </div>
        )}

        <button type='submit' className='bg-green-500 text-white px-4 py-2 rounded w-full'>
          Register
        </button>

      </form>
      
    </div>
  )
}

export default Register