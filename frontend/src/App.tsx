import { lazy, Suspense } from 'react'
import { Navigate, Route, Routes } from 'react-router'
import { useSession } from './auth/session.tsx'
import LandingPage from './pages/LandingPage.tsx'
import NotFoundPage from './pages/NotFoundPage.tsx'
import NotInvitedPage from './pages/NotInvitedPage.tsx'
import SignedInHomePage from './pages/SignedInHomePage.tsx'
import SignInPage from './pages/SignInPage.tsx'
import { LoadingPage, ServerErrorPage } from './pages/StatusPages.tsx'
import WaitingApprovalPage from './pages/WaitingApprovalPage.tsx'

// Development-only pages; import.meta.env.DEV is false in production builds,
// so these imports and their routes are removed from the bundle.
const UiPreviewPage = import.meta.env.DEV ? lazy(() => import('./pages/dev/UiPreviewPage.tsx')) : null
const StatusScreensPage = import.meta.env.DEV ? lazy(() => import('./pages/dev/StatusScreensPage.tsx')) : null

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<HomeRoute />} />
      <Route path="/sign-in" element={<SignInRoute />} />
      {UiPreviewPage && StatusScreensPage && (
        <>
          <Route
            path="/dev/ui"
            element={
              <Suspense>
                <UiPreviewPage />
              </Suspense>
            }
          />
          <Route
            path="/dev/screens/:name"
            element={
              <Suspense>
                <StatusScreensPage />
              </Suspense>
            }
          />
        </>
      )}
      <Route path="*" element={<NotFoundPage />} />
    </Routes>
  )
}

/**
 * "/" shows what fits the visitor (system design, guest approval): the landing
 * page when signed out, the waiting screen while pending, "not on the guest list"
 * with no membership or a rejected one, and the home page once approved.
 */
function HomeRoute() {
  const session = useSession()
  if (session.state === 'loading') return <LoadingPage />
  if (session.state === 'error') return <ServerErrorPage onRetry={session.retry} />

  const { me, signOut } = session
  if (!me) return <LandingPage />
  const onSignOut = () => {
    void signOut().then((ok) => {
      if (!ok) window.alert('Signing out did not work. Please try again in a moment.')
    })
  }
  switch (me.membership?.status) {
    case 'APPROVED':
      return <SignedInHomePage me={me} onSignOut={onSignOut} />
    case 'PENDING':
      return <WaitingApprovalPage user={me.user} onSignOut={onSignOut} />
    default:
      return <NotInvitedPage user={me.user} onSignOut={onSignOut} />
  }
}

/** Signed-in visitors have nothing to do on the sign-in page. */
function SignInRoute() {
  const session = useSession()
  if (session.state === 'ready' && session.me) return <Navigate to="/" replace />
  return <SignInPage />
}
