import type { ReactNode } from 'react'

export function Layout({ children }: { children: ReactNode }) {
  return <main>
    <header>
      <div className="brand"><i aria-hidden="true">R</i> Registro</div>
      <div className="visual" aria-hidden="true">
        <svg viewBox="0 0 440 320" fill="none">
          <defs>
            <linearGradient id="planet" x2=".7" y2="1">
              <stop stopColor="#e5fe97"/><stop offset="1" stopColor="#7dc799"/>
            </linearGradient>
          </defs>
          <g transform="rotate(-24 220 160)" stroke="#bcf4da" strokeWidth="1">
            {[0,1,2,3,4,5,6].map(i =>
              <ellipse key={i} cx="220" cy="160" rx={212-i*13} ry={92-i*8} opacity={0.2+i*.075} />)}
            <circle cx="220" cy="160" r="92" stroke="none" fill="url(#planet)"/>
            <g stroke="#105d50" opacity=".5">
              {[-56,-28,0,28,56].map(y =>
                <path key={y} d={'M 141 ' + (160+y*.7) + ' q 79 ' + (40+y*.2) + ' 158 0'} />)}
              {[25,51,75].map(r => <ellipse key={r} cx="220" cy="160" rx={r} ry="92"/>)}
            </g>
            <path d="M 34 160 a 186 76 0 0 0 372 0" strokeWidth="2"/>
            <circle cx="406" cy="160" r="10" fill="#ffb590" stroke="none"/>
            <circle cx="64" cy="201" r="5" fill="white"/>
          </g>
        </svg>
      </div>
      <div className="caption"><small>USER REGISTRATION LAB</small>
        <h2>Do cadastro às<br/>boas-vindas.</h2>
      </div>
    </header>
    <article>{children}</article>
  </main>
}
