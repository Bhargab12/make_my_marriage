import { createContext, useCallback, useContext, useEffect, useState, type ReactNode } from 'react'
import { fetchMe, signOut as postSignOut, type Me } from './me.ts'

// Loads GET /api/me once when the app starts and shares it with every page.

type Session =
  | { state: 'loading' }
  | { state: 'error'; retry: () => void }
  | { state: 'ready'; me: Me | null; signOut: () => Promise<void>; reload: () => Promise<void> }

const SessionContext = createContext<Session>({ state: 'loading' })

export function SessionProvider({ children }: { children: ReactNode }) {
  const [me, setMe] = useState<Me | null | undefined>(undefined)
  const [failed, setFailed] = useState(false)

  const reload = useCallback(async () => {
    try {
      setMe(await fetchMe())
      setFailed(false)
    } catch {
      setFailed(true)
    }
  }, [])

  useEffect(() => {
    let current = true
    fetchMe().then(
      (result) => current && setMe(result),
      () => current && setFailed(true),
    )
    return () => {
      current = false
    }
  }, [])

  const signOut = useCallback(async () => {
    try {
      await postSignOut()
    } finally {
      // A fresh /api/me also gets a new CSRF cookie for the signed-out session.
      await reload()
    }
  }, [reload])

  let session: Session
  if (failed) {
    session = { state: 'error', retry: () => void reload() }
  } else if (me === undefined) {
    session = { state: 'loading' }
  } else {
    session = { state: 'ready', me, signOut, reload }
  }
  return <SessionContext value={session}>{children}</SessionContext>
}

// eslint-disable-next-line react-refresh/only-export-components
export function useSession(): Session {
  return useContext(SessionContext)
}
