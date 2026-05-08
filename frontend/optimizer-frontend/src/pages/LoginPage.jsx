import React from 'react'
import { useState } from 'react'
import { login } from '../api/api'
import { useNavigate, Link } from 'react-router-dom'
import { saveToken } from '../utils/auth'

const LoginPage = () => {

    const [username, setUsername] = useState("");
    const [password, setPassword] = useState("");
    const [error, setError] = useState("");
    const navigate = useNavigate();

    async function handleLogin(e){

      e.preventDefault();

      try {
          const response = await login(username, password);
          saveToken(response.token);
          navigate('/dashboard');

      } catch (error) {
        setError("Invalid username or password");
  
      }
    }


  return (
    <div className='flex justify-center items-center h-screen'>
      <form action=""
            onSubmit={handleLogin}
            className='p-8 shadow-md rounded w-96 bg-white'>
            
            <h1 className='font-bold text-2xl mb-6'>
              Login
            </h1>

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

            {error && 
              <div className='text-red-500 mb-4'>
                {error}
              </div>
            }

            <button type='submit' className='bg-blue-400 rounded px-2 py-3 text-white w-full hover:bg-blue-300'>
              Login
            </button>

            <div className='mt-4 text-center'> 
              <Link to='/register' className='text-blue-400'>Create Account</Link>
            </div>

      </form>
    </div>
  )
}

export default LoginPage