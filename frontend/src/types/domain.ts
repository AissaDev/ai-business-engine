export type BankTransaction = {
  id: number
  externalId: string
  transactionDate: string
  label: string
  amount: number
  currency: string
  reconciled: boolean
}

export type AccountingEntry = {
  id: number
  entryReference: string
  entryDate: string
  account: string
  label: string
  amount: number
  currency: string
  reconciled: boolean
}

export type ReconciliationWorkspace = {
  bankTransactions: BankTransaction[]
  accountingEntries: AccountingEntry[]
  reconciledCount: number
  pendingCount: number
}

export type ReconciliationLine = {
  bankTransactionId: number
  accountingEntryId: number | null
  status: 'MATCHED' | 'REVIEW' | 'UNMATCHED'
  confidence: number
  reason: string
}

export type ReconciliationResult = {
  executionId: string
  capability: string
  knowledgeVersion: string
  model: string
  summary: string
  overallConfidence: number
  lines: ReconciliationLine[]
  warnings: string[]
  knowledgeSources: string[]
}

export type BusinessCapability = {
  name: string
  domain: string
  description: string
  knowledgeVersion: string
  executionMode: string
  parameters: string
  examples: string
}


export type SafeExecutionPlan = {
  id: number
  idempotencyKey: string
  capability: string
  riskLevel: string
  status: string
  writeRequested: boolean
  requiresApproval: boolean
  requestedBy: string
  approvedBy: string | null
  executionId: string | null
  knowledgeVersion: string | null
  model: string | null
  createdAt: string
  approvedAt: string | null
  executedAt: string | null
  rejectionReason: string | null
  failureReason: string | null
  decisionJson: string
  audit: Array<{ id: number; eventType: string; actor: string; occurredAt: string; details: string }>
}


export type EvaluationRunSummary = {
  id: number
  datasetKey: string
  capability: string
  knowledgeVersion: string | null
  model: string | null
  status: string
  totalCases: number
  passedCases: number
  failedCases: number
  score: number
  statusAccuracy: number
  matchAccuracy: number
  meanConfidenceOnCorrect: number
  startedAt: string
  finishedAt: string | null
}

export type EvaluationCaseResult = {
  caseId: string
  bankExternalId: string
  expectedStatus: string
  actualStatus: string | null
  expectedAccountingReference: string | null
  actualAccountingReference: string | null
  confidence: number
  statusCorrect: boolean
  matchCorrect: boolean
  passed: boolean
  reason: string
}

export type EvaluationReport = {
  datasetKey: string
  capability: string
  knowledgeVersion: string
  model: string
  totalCases: number
  passedCases: number
  failedCases: number
  score: number
  statusAccuracy: number
  matchAccuracy: number
  meanConfidenceOnCorrect: number
  cases: EvaluationCaseResult[]
  warnings: string[]
}


export type EvaluationDatasetDescriptor = {
  datasetKey: string
  capability: string
  description: string
  caseCount: number
}
