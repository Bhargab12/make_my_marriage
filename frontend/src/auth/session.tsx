import { createContext, useCallback, useContext, useEffect, useState, type ReactNode } from 'react'
import { ApiError } from '../api/client.ts'
import { fetchMe, signOut as postSignOut, type Me } from './me.ts'

// Loads GET /api/me once when the app starts and shares it with every page.

type Session =
  | { state: 'loading' }
  | { state: 'error'; retry: () => void }
  | { state: 'ready'; me: Me | null; signOut: () => Promise<boolean>; reload: () => Promise<void> }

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

  /** Signs out; resolves to false if sign-out failed for any reason. Never throws. */
  const signOut = useCallback(async () => {
    let ok = true
    try {
      await postSignOut()
    } catch (e) {
      try {
        if (!(e instanceof ApiError && e.code === 'CSRF_INVALID')) throw e
        // The CSRF cookie was missing or stale: /api/me issues a fresh one, then try once more.
        await fetchMe()
        await postSignOut()
      } catch {
        ok = false
      }
    }
    // A fresh /api/me also gets a new CSRF cookie for the signed-out session.
    await reload()
    return ok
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
