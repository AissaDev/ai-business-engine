import { useEffect, useState } from 'react'
import { getCapabilities, sendChat } from '../lib/api'
import type { BusinessCapability } from '../types/domain'

type Message = { role: 'user' | 'assistant'; text: string }

export function ChatPanel() {
  const [input, setInput] = useState('')
  const [loading, setLoading] = useState(false)
  const [capabilities, setCapabilities] = useState<BusinessCapability[]>([])
  const [messages, setMessages] = useState<Message[]>([
    { role: 'assistant', text: 'Bonjour. Je peux exécuter une capacité métier, comme le rapprochement bancaire, ou interroger la connaissance métier.' },
  ])

  useEffect(() => {
    getCapabilities().then(setCapabilities).catch(() => undefined)
  }, [])

  async function submit() {
    const value = input.trim()
    if (!value || loading) return
    setMessages((current) => [...current, { role: 'user', text: value }])
    setInput('')
    setLoading(true)
    try {
      const answer = await sendChat(value)
      setMessages((current) => [...current, { role: 'assistant', text: answer }])
    } catch (error) {
      setMessages((current) => [...current, { role: 'assistant', text: `Erreur: ${String(error)}` }])
    } finally {
      setLoading(false)
    }
  }

  return (
    <section className="chat-panel">
      <div className="panel-heading">
        <div>
          <span className="eyebrow">AI BUSINESS ENGINE</span>
          <h2>Assistant métier</h2>
        </div>
        <span className="ai-badge">LOCAL LLM</span>
      </div>
      {capabilities.length > 0 && (
        <div className="capability-strip">
          <span className="capability-title">CAPABILITIES</span>
          {capabilities.map((capability) => (
            <span className="capability-chip" key={capability.name}>{capability.name}</span>
          ))}
        </div>
      )}
      <div className="chat-messages">
        {messages.map((message, index) => (
          <div key={index} className={`chat-message ${message.role}`}>
            <div>{message.text}</div>
          </div>
        ))}
        {loading && <div className="chat-message assistant">Le routeur AI sélectionne une capacité puis exécute le moteur métier…</div>}
      </div>
      <div className="chat-input-row">
        <input
          value={input}
          onChange={(event) => setInput(event.target.value)}
          onKeyDown={(event) => { if (event.key === 'Enter') void submit() }}
          placeholder="Ex. Lance le rapprochement bancaire de septembre"
        />
        <button onClick={() => void submit()} disabled={loading || !input.trim()}>Envoyer</button>
      </div>
    </section>
  )
}
