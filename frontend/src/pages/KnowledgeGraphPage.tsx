import { useEffect, useState } from 'react'
import { getKnowledgeGraph, getKnowledgeImpact } from '../lib/api'

type GraphNode = {
  nodeKey: string
  nodeType: string
  label: string
  capability: string
  referenceId: number | null
  knowledgeVersion: string | null
}

type GraphEdge = {
  fromNode: string
  toNode: string
  relation: string
  rationale: string | null
}

type Graph = { capability: string; nodes: GraphNode[]; edges: GraphEdge[] }
type Impact = {
  nodeKey: string
  maxDepth: number
  impactedNodes: Array<{ nodeKey: string; nodeType: string; label: string; distance: number; relation: string; rationale: string | null }>
  impactedCapabilities: string[]
  impactedExecutionPlans: Array<{ planId: number; capability: string; status: string; knowledgeVersion: string; idempotencyKey: string }>
}

export function KnowledgeGraphPage() {
  const [capability, setCapability] = useState('build_bank_reconciliation')
  const [graph, setGraph] = useState<Graph | null>(null)
  const [impact, setImpact] = useState<Impact | null>(null)
  const [selectedNode, setSelectedNode] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  async function refresh() {
    setLoading(true)
    setError('')
    try {
      const next: Graph = await getKnowledgeGraph(capability)
      setGraph(next)
      if (next.nodes.length && !next.nodes.some(node => node.nodeKey === selectedNode)) setSelectedNode(next.nodes[0].nodeKey)
      if (!next.nodes.length) setSelectedNode('')
    } catch (e) {
      setError(String(e))
    } finally {
      setLoading(false)
    }
  }

  async function analyze() {
    if (!selectedNode) return
    setLoading(true)
    setError('')
    try {
      setImpact(await getKnowledgeImpact(selectedNode, 4) as Impact)
    } catch (e) {
      setError(String(e))
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { void refresh() }, [capability])

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <span className="eyebrow">KNOWLEDGE GRAPH</span>
          <h1>Dépendances & impact</h1>
          <p>Visualiser les relations entre capabilities, versions, algorithmes, règles, exceptions, exemples et sources métier.</p>
        </div>
      </div>

      <section className="workspace-card">
        <div className="panel-heading">
          <div><span className="eyebrow">CAPABILITY</span><h2>Graphe métier</h2></div>
          <button className="primary-button" onClick={() => void refresh()} disabled={loading}>Rafraîchir</button>
        </div>
        <div className="knowledge-form">
          <label>Capability<input value={capability} onChange={e => setCapability(e.target.value)} /></label>
          <label>Point d'analyse
            <select value={selectedNode} onChange={e => setSelectedNode(e.target.value)}>
              {graph?.nodes.map(node => <option key={node.nodeKey} value={node.nodeKey}>{node.nodeType} — {node.label}</option>)}
            </select>
          </label>
          <div className="knowledge-form-actions">
            <span className="mono">{graph?.nodes.length ?? 0} nœuds · {graph?.edges.length ?? 0} relations</span>
            <button className="primary-button" onClick={() => void analyze()} disabled={!selectedNode || loading}>Analyser l'impact</button>
          </div>
        </div>
      </section>

      {graph && <section className="workspace-card knowledge-preview">
        <div className="panel-heading"><div><span className="eyebrow">GRAPH SNAPSHOT</span><h2>Structure de la connaissance</h2></div></div>
        <div className="graph-list">
          {graph.nodes.map(node => (
            <button key={node.nodeKey} className={`graph-node ${selectedNode === node.nodeKey ? 'selected' : ''}`} onClick={() => setSelectedNode(node.nodeKey)}>
              <span className="status">{node.nodeType}</span>
              <strong>{node.label}</strong>
              <span className="mono">{node.nodeKey}</span>
            </button>
          ))}
        </div>
        <div className="knowledge-panel">
          <h3>Relations</h3>
          {graph.edges.map((edge, index) => <div key={`${edge.fromNode}-${edge.toNode}-${index}`} className="graph-edge"><span className="mono">{edge.fromNode}</span><strong>{edge.relation}</strong><span className="mono">{edge.toNode}</span></div>)}
        </div>
      </section>}

      {impact && <section className="workspace-card knowledge-preview">
        <div className="panel-heading"><div><span className="eyebrow">IMPACT ANALYSIS</span><h2>Conséquences détectées</h2></div></div>
        <div className="notice"><strong>{impact.impactedCapabilities.length}</strong> capability(s) potentiellement impactée(s) · profondeur {impact.maxDepth}</div>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Distance</th><th>Type</th><th>Élément</th><th>Relation</th></tr></thead>
            <tbody>
              {impact.impactedNodes.map((item, index) => <tr key={`${item.nodeKey}-${index}`}><td>{item.distance}</td><td>{item.nodeType}</td><td className="mono">{item.nodeKey}</td><td>{item.relation}</td></tr>)}
              {!impact.impactedNodes.length && <tr><td colSpan={4}>Aucun impact détecté.</td></tr>}
            </tbody>
          </table>
        </div>
        {impact.impactedExecutionPlans.length > 0 && <div className="knowledge-panel"><h3>Exécutions sensibles</h3>{impact.impactedExecutionPlans.map(plan => <div key={plan.planId} className="graph-edge"><span>Plan #{plan.planId}</span><span>{plan.capability}</span><span>{plan.status}</span><span className="mono">{plan.knowledgeVersion}</span></div>)}</div>}
      </section>}

      {error && <div className="error-banner">{error}</div>}
    </div>
  )
}
