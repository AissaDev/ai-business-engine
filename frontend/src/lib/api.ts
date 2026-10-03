import type { BusinessCapability, EvaluationDatasetDescriptor, ReconciliationResult, ReconciliationWorkspace } from '../types/domain'

const jsonHeaders = { 'Content-Type': 'application/json' }

export async function getWorkspace(): Promise<ReconciliationWorkspace> {
  const response = await fetch('/api/v1/reconciliation/workspace')
  if (!response.ok) throw new Error(`Workspace error: ${response.status}`)
  return response.json()
}

export async function executeReconciliation(): Promise<ReconciliationResult> {
  const response = await fetch('/api/v1/reconciliation/execute', {
    method: 'POST',
    headers: jsonHeaders,
    body: JSON.stringify({ accountId: 1, from: null, to: null }),
  })
  if (!response.ok) throw new Error(`Reconciliation error: ${response.status}`)
  return response.json()
}

export async function sendChat(message: string): Promise<string> {
  const response = await fetch('/api/v1/chat', {
    method: 'POST',
    headers: jsonHeaders,
    body: JSON.stringify({ message }),
  })
  if (!response.ok) throw new Error(`Chat error: ${response.status}`)
  const body = await response.json()
  return body.message
}

export async function getCapabilities(): Promise<BusinessCapability[]> {
  const response = await fetch('/api/v1/capabilities')
  if (!response.ok) throw new Error(`Capabilities error: ${response.status}`)
  return response.json()
}


export async function getKnowledgeVersions() {
  const response = await fetch('/api/v1/knowledge/versions')
  if (!response.ok) throw new Error(`Knowledge list error: ${response.status}`)
  return response.json()
}

export async function ingestKnowledgeSource(file: File, meta: { capability: string; domain: string; version: string; author: string }) {
  const form = new FormData()
  form.append('file', file)
  form.append('capability', meta.capability)
  form.append('domain', meta.domain)
  form.append('version', meta.version)
  form.append('author', meta.author)
  const response = await fetch('/api/v1/knowledge/versions/intake', { method: 'POST', body: form })
  if (!response.ok) throw new Error(`Knowledge intake error: ${response.status}`)
  return response.json()
}

export async function reviewKnowledgeVersion(id: number, reviewNotes: string) {
  const response = await fetch(`/api/v1/knowledge/versions/${id}/review`, {
    method: 'POST', headers: jsonHeaders, body: JSON.stringify({ reviewNotes }),
  })
  if (!response.ok) throw new Error(`Knowledge review error: ${response.status}`)
  return response.json()
}

export async function publishKnowledgeVersion(id: number) {
  const response = await fetch(`/api/v1/knowledge/versions/${id}/publish`, { method: 'POST' })
  if (!response.ok) throw new Error(`Knowledge publish error: ${response.status}`)
  return response.json()
}


export async function getKnowledgeDocument(id: number) {
  const response = await fetch(`/api/v1/knowledge/versions/${id}/document`)
  if (!response.ok) throw new Error(`Knowledge document error: ${response.status}`)
  return response.json()
}


export async function ingestKnowledgeUpdate(file: File, meta: { capability: string; domain: string; version: string; author: string }) {
  const form = new FormData()
  form.append('file', file)
  form.append('capability', meta.capability)
  form.append('domain', meta.domain)
  form.append('version', meta.version)
  form.append('author', meta.author)
  const response = await fetch('/api/v1/knowledge/versions/intake-update', { method: 'POST', body: form })
  if (!response.ok) throw new Error(`Knowledge update error: ${response.status}`)
  return response.json()
}

export async function getCurrentKnowledgeBase(capability: string) {
  const response = await fetch(`/api/v1/knowledge/base/${encodeURIComponent(capability)}`)
  if (!response.ok) throw new Error(`Knowledge base error: ${response.status}`)
  return response.json()
}


export async function getSafeExecutions() {
  const response = await fetch('/api/v1/safe-executions')
  if (!response.ok) throw new Error(`Safe execution list error: ${response.status}`)
  return response.json()
}

export async function createSafeExecutionPlan(request: { capability: string; parameters: Record<string, string>; requestedBy: string; roles: string[]; writeRequested: boolean; idempotencyKey: string }) {
  const response = await fetch('/api/v1/safe-executions/plan', {
    method: 'POST', headers: jsonHeaders, body: JSON.stringify(request),
  })
  if (!response.ok) throw new Error(`Safe execution plan error: ${response.status}`)
  return response.json()
}

export async function approveSafeExecution(id: number, actor: string, roles: string[]) {
  const response = await fetch(`/api/v1/safe-executions/${id}/approve?actor=${encodeURIComponent(actor)}`, {
    method: 'POST', headers: jsonHeaders, body: JSON.stringify(roles),
  })
  if (!response.ok) throw new Error(`Safe execution approval error: ${response.status}`)
  return response.json()
}

export async function executeSafeExecution(id: number, actor: string, roles: string[]) {
  const response = await fetch(`/api/v1/safe-executions/${id}/execute?actor=${encodeURIComponent(actor)}`, {
    method: 'POST', headers: jsonHeaders, body: JSON.stringify(roles),
  })
  if (!response.ok) throw new Error(`Safe execution execution error: ${response.status}`)
  return response.json()
}

export async function getKnowledgeGraph(capability: string) {
  const response = await fetch(`/api/v1/knowledge/graph/${encodeURIComponent(capability)}`)
  if (!response.ok) throw new Error(`Knowledge graph error: ${response.status}`)
  return response.json()
}

export async function getKnowledgeImpact(nodeKey: string, depth = 4) {
  const response = await fetch(`/api/v1/knowledge/graph/impact?nodeKey=${encodeURIComponent(nodeKey)}&depth=${depth}`)
  if (!response.ok) throw new Error(`Impact analysis error: ${response.status}`)
  return response.json()
}


export async function runEvaluation(dataset = 'bank-reconciliation-v1') {
  const response = await fetch(`/api/v1/evaluations/run?dataset=${encodeURIComponent(dataset)}`, { method: 'POST' })
  if (!response.ok) throw new Error(`Evaluation error: ${response.status}`)
  return response.json()
}


export async function getEvaluationDatasets(): Promise<EvaluationDatasetDescriptor[]> {
  const response = await fetch('/api/v1/evaluations/datasets')
  if (!response.ok) throw new Error(`Evaluation datasets error: ${response.status}`)
  return response.json()
}

export async function getEvaluationRuns() {
  const response = await fetch('/api/v1/evaluations/runs')
  if (!response.ok) throw new Error(`Evaluation history error: ${response.status}`)
  return response.json()
}
