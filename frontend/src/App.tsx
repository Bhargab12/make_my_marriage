import { lazy, Suspense } from 'react'
import { Route, Routes } from 'react-router'
import LandingPage from './pages/LandingPage.tsx'
import NotFoundPage from './pages/NotFoundPage.tsx'

// Development-only page; import.meta.env.DEV is false in production builds,
// so this import and its route are removed from the bundle.
const UiPreviewPage = import.meta.env.DEV ? lazy(() => import('./pages/dev/UiPreviewPage.tsx')) : null

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<LandingPage />} />
      {UiPreviewPage && (
        <Route
          path="/dev/ui"
          element={
            <Suspense>
              <UiPreviewPage />
            </Suspense>
          }
        />
      )}
      <Route path="*" element={<NotFoundPage />} />
    </Routes>
  )
}
