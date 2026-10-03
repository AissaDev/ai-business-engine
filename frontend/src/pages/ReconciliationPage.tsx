import { useEffect, useMemo, useState } from 'react'
import { executeReconciliation, getWorkspace } from '../lib/api'
import type { ReconciliationResult, ReconciliationWorkspace } from '../types/domain'
import { StatCard } from '../components/StatCard'

export function ReconciliationPage() {
  const [workspace, setWorkspace] = useState<ReconciliationWorkspace | null>(null)
  const [result, setResult] = useState<ReconciliationResult | null>(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    getWorkspace().then(setWorkspace).catch((e) => setError(String(e)))
  }, [])

  const resultByBankId = useMemo(() => new Map(result?.lines.map((line) => [line.bankTransactionId, line])), [result])

  async function runReconciliation() {
    setLoading(true)
    setError('')
    try {
      const value = await executeReconciliation()
      setResult(value)
    } catch (e) {
      setError(String(e))
    } finally {
      setLoading(false)
    }
  }

  if (!workspace) {
    return <div className="page"><div className="loading-card">Chargement du workspace…{error && <div className="error">{error}</div>}</div></div>
  }

  return (
    <div className="page">
      <header className="page-header">
        <div>
          <span className="eyebrow">FINANCE · BANK RECONCILIATION</span>
          <h1>Rapprochement bancaire</h1>
          <p>Le workflow est piloté par une capacité métier AI. Le code orchestre l'accès aux données ; le moteur IA exécute l'algorithme métier.</p>
        </div>
        <button className="primary-button" onClick={() => void runReconciliation()} disabled={loading}>
          {loading ? 'Exécution IA…' : 'Lancer le rapprochement'}
        </button>
      </header>

      {error && <div className="error-banner">{error}</div>}

      <div className="stats-grid">
        <StatCard label="Mouvements bancaires" value={String(workspace.bankTransactions.length)} detail="Périmètre de démonstration" />
        <StatCard label="Déjà rapprochés" value={String(workspace.reconciledCount)} detail="État BDD" />
        <StatCard label="À traiter" value={String(workspace.pendingCount)} detail="État BDD" />
        <StatCard label="Dernière exécution AI" value={result ? `${Math.round(result.overallConfidence * 100)}%` : '—'} detail={result ? `${result.knowledgeVersion} · ${result.model}` : 'Aucune exécution'} />
      </div>

      <section className="workspace-card">
        <div className="panel-heading">
          <div>
            <span className="eyebrow">BANQUE</span>
            <h2>Mouvements à rapprocher</h2>
          </div>
          {result && <span className="execution-pill">AI exécutée</span>}
        </div>
        <div className="table-wrap">
          <table>
            <thead>
              <tr><th>Date</th><th>Référence</th><th>Libellé</th><th>Montant</th><th>Décision AI</th><th>Justification</th></tr>
            </thead>
            <tbody>
              {workspace.bankTransactions.map((tx) => {
                const line = resultByBankId.get(tx.id)
                return (
                  <tr key={tx.id}>
                    <td>{tx.transactionDate}</td>
                    <td><span className="mono">{tx.externalId}</span></td>
                    <td>{tx.label}</td>
                    <td className={tx.amount < 0 ? 'amount negative' : 'amount'}>{tx.amount.toLocaleString('fr-FR', { minimumFractionDigits: 2 })} {tx.currency}</td>
                    <td>{line ? <span className={`status ${line.status.toLowerCase()}`}>{line.status} · {Math.round(line.confidence * 100)}%</span> : <span className="status pending">PENDING</span>}</td>
                    <td>{line?.reason ?? '—'}</td>
                  </tr>
                )
              })}
            </tbody>
          </table>
        </div>
        {result && <div className="execution-meta"><span><strong>Execution ID</strong> <span className="mono">{result.executionId}</span></span><span><strong>Capability</strong> {result.capability}</span><span><strong>Knowledge</strong> {result.knowledgeVersion}</span></div>}
        {result?.knowledgeSources?.length ? <div className="knowledge-panel"><div className="panel-heading"><div><span className="eyebrow">RAG</span><h3>Contexte métier récupéré</h3></div><span className="execution-pill">{result.knowledgeSources.length} sources</span></div><div className="knowledge-chips">{result.knowledgeSources.map((source) => <span className="knowledge-chip" key={source}>{source}</span>)}</div><p>Le moteur IA a exécuté le rapprochement à partir de ces fragments de connaissance métier, plutôt qu'à partir d'un service Java de calcul.</p></div> : null}
        {result?.warnings?.length ? <div className="warnings"><strong>Warnings</strong>{result.warnings.map((warning) => <div key={warning}>{warning}</div>)}</div> : null}
      </section>
    </div>
  )
}
