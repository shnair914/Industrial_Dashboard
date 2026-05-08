import React from 'react'
import { Navigate } from 'react-router-dom'
import { getToken } from '../utils/auth'

const ProtectedRoutes = ({ children }) => {

  const token = getToken();

  if(!token){
    return <Navigate to='/'/>
  }

  return children;
}

export default ProtectedRoutes