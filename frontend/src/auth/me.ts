import { getJson, send } from '../api/client.ts'

// GET /api/me (API design, Session). Decides what every page shows.

export type Role = 'ADMIN' | 'COUPLE' | 'PHOTOGRAPHER' | 'GUEST'
export type MembershipStatus = 'PENDING' | 'APPROVED' | 'REJECTED'

export type Me = {
  user: { id: string; name: string; email: string; pictureUrl: string | null }
  membership: { id: string; role: Role; status: MembershipStatus; guestId: string | null } | null
}

type MeResponse = { user: Me['user'] | null; membership: Me['membership'] }

/** The signed-in user, or null when nobody is signed in. */
export async function fetchMe(): Promise<Me | null> {
  const { user, membership } = await getJson<MeResponse>('/api/me')
  return user ? { user, membership } : null
}

export function signOut(): Promise<void> {
  return send('POST', '/logout')
}

/** Where Spring Security starts Google sign-in. A full page load, not a React route. */
export const GOOGLE_SIGN_IN_URL = '/oauth2/authorization/google'
