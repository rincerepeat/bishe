import axios from 'axios'

const apiClient = axios.create({
  baseURL: '/api',
  timeout: 60000
})

export default apiClient
