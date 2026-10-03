import { useEffect, useState } from 'react'
import { createSafeExecutionPlan, approveSafeExecution, executeSafeExecution, getSafeExecutions } from '../lib/api'
import type { SafeExecutionPlan } from '../types/domain'

export function SafeExecutionPage() {
  const [plans, setPlans] = useState<SafeExecutionPlan[]>([])
  const [loading, setLoading] = useState(false)
  const [message, setMessage] = useState('')

  async function refresh() {
    setLoading(true)
    try {
      setPlans(await getSafeExecutions())
    } catch (error) {
      setMessage(error instanceof Error ? error.message : 'Erreur')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { void refresh() }, [])

  async function createPlan() {
    setMessage('Création de la décision AI…')
    try {
      await createSafeExecutionPlan({
        capability: 'build_bank_reconciliation',
        parameters: {},
        requestedBy: 'alice',
        roles: ['WRITE_RECONCILIATION'],
        writeRequested: true,
        idempotencyKey: `demo-reconciliation-${new Date().toISOString().slice(0, 16)}`,
      })
      setMessage('Plan créé. Une approbation humaine est requise.')
      await refresh()
    } catch (error) {
      setMessage(error instanceof Error ? error.message : 'Erreur')
    }
  }

  async function approve(plan: SafeExecutionPlan) {
    setMessage('Approbation…')
    try {
      await approveSafeExecution(plan.id, 'bob', ['APPROVE_AI_ACTION'])
      setMessage(`Plan #${plan.id} approuvé par bob.`)
      await refresh()
    } catch (error) {
      setMessage(error instanceof Error ? error.message : 'Erreur')
    }
  }

  async function execute(plan: SafeExecutionPlan) {
    setMessage('Exécution transactionnelle…')
    try {
      const updated = await executeSafeExecution(plan.id, 'bob', ['WRITE_RECONCILIATION'])
      setMessage(updated.status === 'STALE'
        ? 'Plan devenu obsolète : la connaissance métier a changé. Il faut recalculer et réapprouver.'
        : `Plan #${plan.id} exécuté.`)
      await refresh()
    } catch (error) {
      setMessage(error instanceof Error ? error.message : 'Erreur')
    }
  }

  return (
    <div className="page safe-page">
      <div className="page-heading">
        <div>
          <p className="eyebrow">SAFE EXECUTION</p>
          <h1>AI → décision → action contrôlée</h1>
          <p>Le LLM produit la décision métier. Le runtime contrôle risque, permissions, approbation, fraîcheur de la connaissance, idempotence et écriture.</p>
        </div>
        <button className="primary-button" onClick={createPlan}>Proposer un rapprochement à appliquer</button>
      </div>

      {message && <div className="notice">{message}</div>}

      <div className="execution-flow">
        {['AI Decision', 'Risk', 'Permissions', 'Approval', 'Freshness', 'Transaction', 'Audit'].map((step) => <div key={step} className="flow-step">{step}</div>)}
      </div>

      <div className="panel">
        <div className="panel-header"><div><span className="eyebrow">EXECUTION PLANS</span><h2>Historique récent</h2></div><button className="ghost-button" onClick={() => void refresh()} disabled={loading}>Rafraîchir</button></div>
        <div className="table-wrap">
          <table>
            <thead><tr><th>ID</th><th>Capability</th><th>Risk</th><th>Status</th><th>Knowledge</th><th>Requested by</th><th>Action</th></tr></thead>
            <tbody>
              {plans.map((plan) => (
                <tr key={plan.id}>
                  <td>#{plan.id}</td>
                  <td>{plan.capability}</td>
                  <td><span className={`status-pill ${plan.riskLevel.toLowerCase()}`}>{plan.riskLevel}</span></td>
                  <td><span className={`status-pill ${plan.status.toLowerCase()}`}>{plan.status}</span></td>
                  <td>{plan.knowledgeVersion ?? '—'}</td>
                  <td>{plan.requestedBy}</td>
                  <td className="actions-cell">
                    {plan.status === 'PENDING_APPROVAL' && <button className="small-button" onClick={() => void approve(plan)}>Approuver</button>}
                    {plan.status === 'APPROVED' && <button className="small-button" onClick={() => void execute(plan)}>Exécuter</button>}
                  </td>
                </tr>
              ))}
              {!plans.length && <tr><td colSpan={7} className="empty-state">Aucun plan d'exécution.</td></tr>}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  )
}
