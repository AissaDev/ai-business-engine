import { useEffect, useState } from 'react'
import { getEvaluationDatasets, getEvaluationRuns, runEvaluation } from '../lib/api'
import type { EvaluationDatasetDescriptor, EvaluationRunSummary, EvaluationReport } from '../types/domain'

export function EvaluationPage() {
  const [runs, setRuns] = useState<EvaluationRunSummary[]>([])
  const [report, setReport] = useState<EvaluationReport | null>(null)
  const [running, setRunning] = useState(false)
  const [message, setMessage] = useState('')
  const [datasets, setDatasets] = useState<EvaluationDatasetDescriptor[]>([])
  const [dataset, setDataset] = useState('bank-reconciliation-v1')

  async function refresh() {
    try {
      const [history, availableDatasets] = await Promise.all([getEvaluationRuns(), getEvaluationDatasets()])
      setRuns(history)
      setDatasets(availableDatasets)
      if (availableDatasets.length && !availableDatasets.some((item) => item.datasetKey === dataset)) {
        setDataset(availableDatasets[0].datasetKey)
      }
    } catch (error) {
      setMessage(error instanceof Error ? error.message : 'Erreur de chargement')
    }
  }

  useEffect(() => { void refresh() }, [])

  async function run() {
    setRunning(true)
    setMessage('Évaluation AI en cours…')
    try {
      const result = await runEvaluation(dataset)
      setReport(result)
      setMessage(result.failedCases === 0 ? 'Régression passée.' : `${result.failedCases} cas en échec.`)
      await refresh()
    } catch (error) {
      setMessage(error instanceof Error ? error.message : 'Erreur d’évaluation')
    } finally {
      setRunning(false)
    }
  }

  return (
    <div className="page evaluation-page">
      <div className="page-heading">
        <div>
          <p className="eyebrow">EVALUATION & RELIABILITY</p>
          <h1>Mesurer l’exécution métier de l’IA</h1>
          <p>Un jeu de cas de référence compare la décision AI à l’attendu métier versionné. Chaque run conserve le modèle, la connaissance et les métriques.</p>
        </div>
        <div className="evaluation-controls">
          <label>Jeu de données
            <select value={dataset} onChange={(event) => setDataset(event.target.value)} disabled={running}>
              {datasets.map((item) => <option key={item.datasetKey} value={item.datasetKey}>{item.datasetKey} · {item.capability}</option>)}
            </select>
          </label>
          <button className="primary-button" onClick={() => void run()} disabled={running || !datasets.length}>{running ? 'Évaluation…' : 'Lancer une évaluation'}</button>
        </div>
      </div>

      {message && <div className="notice">{message}</div>}

      {report && <>
        <div className="stats-grid">
          <div className="stat-card"><span className="stat-label">Score</span><span className="stat-value">{Math.round(report.score * 100)}%</span><span className="stat-detail">Cas entièrement corrects</span></div>
          <div className="stat-card"><span className="stat-label">Statut</span><span className="stat-value">{Math.round(report.statusAccuracy * 100)}%</span><span className="stat-detail">MATCHED / REVIEW / UNMATCHED</span></div>
          <div className="stat-card"><span className="stat-label">Correspondance</span><span className="stat-value">{Math.round(report.matchAccuracy * 100)}%</span><span className="stat-detail">Référence attendue</span></div>
          <div className="stat-card"><span className="stat-label">Confiance</span><span className="stat-value">{Math.round(report.meanConfidenceOnCorrect * 100)}%</span><span className="stat-detail">Moyenne des cas réussis</span></div>
        </div>

        <div className="panel">
          <div className="panel-header"><div><span className="eyebrow">RUN</span><h2>{report.datasetKey}</h2></div><span className="status-pill published">Knowledge {report.knowledgeVersion}</span></div>
          <div className="evaluation-meta"><span>Modèle : <strong>{report.model}</strong></span><span>Réussis : <strong>{report.passedCases}/{report.totalCases}</strong></span></div>
          <div className="table-wrap">
            <table>
              <thead><tr><th>Cas</th><th>Attendu</th><th>AI</th><th>Confiance</th><th>Résultat</th><th>Justification</th></tr></thead>
              <tbody>
                {report.cases.map((item) => (
                  <tr key={item.caseId}>
                    <td className="mono">{item.caseId}</td>
                    <td>{item.expectedStatus}{item.expectedAccountingReference ? ` → ${item.expectedAccountingReference}` : ''}</td>
                    <td>{item.actualStatus ?? '—'}{item.actualAccountingReference ? ` → ${item.actualAccountingReference}` : ''}</td>
                    <td>{Math.round(item.confidence * 100)}%</td>
                    <td><span className={`status-pill ${item.passed ? 'executed' : 'failed'}`}>{item.passed ? 'PASS' : 'FAIL'}</span></td>
                    <td>{item.reason}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </>}

      <div className="panel">
        <div className="panel-header"><div><span className="eyebrow">REGRESSION HISTORY</span><h2>Dernières évaluations</h2></div><button className="ghost-button" onClick={() => void refresh()}>Rafraîchir</button></div>
        <div className="table-wrap">
          <table>
            <thead><tr><th>ID</th><th>Date</th><th>Knowledge</th><th>Model</th><th>Score</th><th>Status</th></tr></thead>
            <tbody>
              {runs.map((item) => <tr key={item.id}><td>#{item.id}</td><td>{new Date(item.startedAt).toLocaleString('fr-FR')}</td><td>{item.knowledgeVersion ?? '—'}</td><td>{item.model ?? '—'}</td><td>{Math.round(item.score * 100)}%</td><td><span className={`status-pill ${item.status === 'PASSED' ? 'executed' : 'failed'}`}>{item.status}</span></td></tr>)}
              {!runs.length && <tr><td colSpan={6} className="empty-state">Aucune évaluation exécutée.</td></tr>}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  )
}
