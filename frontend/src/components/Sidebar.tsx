type SidebarProps = {
  active: 'reconciliation' | 'assistant' | 'knowledge' | 'knowledge-graph' | 'safe-execution' | 'evaluation'
  onChange: (value: SidebarProps['active']) => void
}

export function Sidebar({ active, onChange }: SidebarProps) {
  return (
    <aside className="sidebar">
      <div className="brand">
        <div className="brand-mark">AI</div>
        <div>
          <strong>Business Engine</strong>
          <span>AI-native workspace</span>
        </div>
      </div>
      <div className="nav-section">WORKSPACE</div>
      <button className={`nav-item ${active === 'reconciliation' ? 'active' : ''}`} onClick={() => onChange('reconciliation')}>
        <span>↔</span> Rapprochement bancaire
      </button>
      <button className={`nav-item ${active === 'assistant' ? 'active' : ''}`} onClick={() => onChange('assistant')}>
        <span>✦</span> Assistant métier
      </button>
      <button className={`nav-item ${active === 'knowledge' ? 'active' : ''}`} onClick={() => onChange('knowledge')}>
        <span>▣</span> Knowledge Studio
      </button>
      <button className={`nav-item ${active === 'knowledge-graph' ? 'active' : ''}`} onClick={() => onChange('knowledge-graph')}>
        <span>◈</span> Graphe & impact
      </button>
      <button className={`nav-item ${active === 'safe-execution' ? 'active' : ''}`} onClick={() => onChange('safe-execution')}>
        <span>✓</span> Safe Execution
      </button>
      <button className={`nav-item ${active === 'evaluation' ? 'active' : ''}`} onClick={() => onChange('evaluation')}>
        <span>◎</span> Evaluation & reliability
      </button>
      <div className="sidebar-foot">
        <div className="status-dot" /> Ollama local
      </div>
    </aside>
  )
}
