import { lazy, Suspense } from 'react'
import { Route, Routes } from 'react-router'
import LandingPage from './pages/LandingPage.tsx'
import NotFoundPage from './pages/NotFoundPage.tsx'
import SignInPage from './pages/SignInPage.tsx'

// Development-only pages; import.meta.env.DEV is false in production builds,
// so these imports and their routes are removed from the bundle.
const UiPreviewPage = import.meta.env.DEV ? lazy(() => import('./pages/dev/UiPreviewPage.tsx')) : null
const StatusScreensPage = import.meta.env.DEV ? lazy(() => import('./pages/dev/StatusScreensPage.tsx')) : null

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<LandingPage />} />
      <Route path="/sign-in" element={<SignInPage />} />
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
