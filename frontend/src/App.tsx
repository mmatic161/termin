import { API_URL } from './api'
import { useQuery } from '@tanstack/react-query'

function App() {
  const { data, isLoading, isError } = useQuery({
    queryKey: ['health'],
    queryFn: async () => {
        const res = await fetch(`${API_URL}/actuator/health`)
      if (!res.ok) throw new Error('Backend nije dostupan')
      return res.json() as Promise<{ status: string }>
    },
  })

  return (
      <main className="min-h-screen flex flex-col items-center justify-center gap-4 bg-slate-50">
        <h1 className="text-4xl font-bold text-slate-800">Termin</h1>
        <p className="text-slate-600">
          Backend:{' '}
          {isLoading ? 'proveravam…' : isError ? '❌ nedostupan' : `✅ ${data?.status}`}
        </p>
      </main>
  )
}

export default App