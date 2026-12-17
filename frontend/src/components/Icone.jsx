const TRACES = {
  cpu: (
    <>
      <rect x="6" y="6" width="12" height="12" rx="1" />
      <rect x="9" y="9" width="6" height="6" />
      <path d="M9 2v4M15 2v4M9 18v4M15 18v4M2 9h4M2 15h4M18 9h4M18 15h4" />
    </>
  ),
  'cpu-cooler': (
    <>
      <circle cx="12" cy="12" r="9" />
      <circle cx="12" cy="12" r="2" />
      <path d="M12 10c0-4 3-6 5-5M14 12c4 0 6 3 5 5M12 14c0 4-3 6-5 5M10 12c-4 0-6-3-5-5" />
    </>
  ),
  motherboard: (
    <>
      <rect x="3" y="3" width="18" height="18" rx="1" />
      <rect x="7" y="7" width="6" height="6" />
      <path d="M16 7v10M19 7v10M7 17h6" />
    </>
  ),
  memory: (
    <>
      <rect x="2" y="7" width="20" height="9" rx="1" />
      <path d="M6 10v3M10 10v3M14 10v3M18 10v3M5 16v3M19 16v3" />
    </>
  ),
  'internal-hard-drive': (
    <>
      <rect x="3" y="8" width="18" height="8" rx="1" />
      <path d="M6 12h6M17 12h1" />
    </>
  ),
  'video-card': (
    <>
      <rect x="2" y="6" width="20" height="11" rx="1" />
      <circle cx="9" cy="11.5" r="3" />
      <circle cx="16" cy="11.5" r="3" />
      <path d="M4 17v3" />
    </>
  ),
  case: (
    <>
      <rect x="6" y="2" width="12" height="20" rx="1" />
      <circle cx="12" cy="15" r="3" />
      <path d="M9 6h6" />
    </>
  ),
  'power-supply': (
    <>
      <rect x="3" y="5" width="18" height="14" rx="1" />
      <circle cx="10" cy="12" r="4" />
      <path d="M17 9v6" />
    </>
  ),
  loupe: (
    <>
      <circle cx="11" cy="11" r="7" />
      <path d="M16 16l5 5" />
    </>
  ),
  piece: <rect x="4" y="4" width="16" height="16" rx="1" />,
}

export default function Icone({ nom, taille = 24 }) {
  return (
    <svg
      width={taille}
      height={taille}
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.5"
      strokeLinecap="round"
      strokeLinejoin="round"
      aria-hidden="true"
    >
      {TRACES[nom] ?? TRACES.piece}
    </svg>
  )
}
