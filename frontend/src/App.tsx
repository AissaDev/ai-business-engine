import { useState } from 'react'
import { Sidebar } from './components/Sidebar'
import { ChatPanel } from './components/ChatPanel'
import { ReconciliationPage } from './pages/ReconciliationPage'
import { KnowledgeStudioPage } from './pages/KnowledgeStudioPage'
import { SafeExecutionPage } from './pages/SafeExecutionPage'
import { KnowledgeGraphPage } from './pages/KnowledgeGraphPage'
import { EvaluationPage } from './pages/EvaluationPage'

function App() {
  const [active, setActive] = useState<'reconciliation' | 'assistant' | 'knowledge' | 'knowledge-graph' | 'safe-execution' | 'evaluation'>('reconciliation')

  return (
    <div className="app-shell">
      <Sidebar active={active} onChange={setActive} />
      <main className="main-content">
        {active === 'reconciliation' ? <ReconciliationPage /> : active === 'knowledge' ? <KnowledgeStudioPage /> : active === 'knowledge-graph' ? <KnowledgeGraphPage /> : active === 'safe-execution' ? <SafeExecutionPage /> : active === 'evaluation' ? <EvaluationPage /> : <div className="page assistant-page"><ChatPanel /></div>}
      </main>
      {active !== 'knowledge' && active !== 'knowledge-graph' && active !== 'safe-execution' && active !== 'evaluation' && <ChatPanel />}
    </div>
  )
}

export default App
