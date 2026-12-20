import { useState } from 'react'

type Props = {
  label: string
  name: string
  type?: 'email' | 'password' | 'text'
  placeholder?: string
  autoComplete: string
  initial?: string
}

export function Field({ label, name, type = 'text', placeholder, autoComplete, initial }: Props) {
  const [visible, setVisible] = useState(false)
  const secret = type === 'password'
  return <div className="field">
    <label htmlFor={name}>{label}</label>
    <div className="input">
      <input id={name} name={name} required type={visible ? 'text' : type}
        placeholder={placeholder} defaultValue={initial} autoComplete={autoComplete}
        maxLength={secret ? 72 : type === 'email' ? 255 : 100}
        minLength={autoComplete === 'new-password' ? 8 : 1} />
      {secret && <button type="button" className="link" aria-controls={name}
        onClick={() => setVisible(!visible)}>{visible ? 'Ocultar' : 'Mostrar'}</button>}
    </div>
  </div>
}
