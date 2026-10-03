import { useEffect, useState } from 'react'
import {
  getKnowledgeVersions,
  publishKnowledgeVersion,
  reviewKnowledgeVersion,
  ingestKnowledgeSource,
  ingestKnowledgeUpdate,
  getCurrentKnowledgeBase,
  getKnowledgeDocument,
} from '../lib/api'

type KnowledgeVersion = {
  id: number
  capability: string
  domain: string
  version: string
  status: string
  sourceName: string
  sourceType: string
  checksumSha256: string
  author: string | null
  createdAt: string
  reviewedAt: string | null
  publishedAt: string | null
  model: string
}

export function KnowledgeStudioPage() {
  const [items, setItems] = useState<KnowledgeVersion[]>([])
  const [capability, setCapability] = useState('build_bank_reconciliation')
  const [domain, setDomain] = useState('finance')
  const [version, setVersion] = useState('1.1.0')
  const [author, setAuthor] = useState('expert-metier')
  const [file, setFile] = useState<File | null>(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [preview, setPreview] = useState<unknown | null>(null)
  const [base, setBase] = useState<any | null>(null)
  const [updateFile, setUpdateFile] = useState<File | null>(null)
  const [updateVersion, setUpdateVersion] = useState('1.1.0')

  async function refresh() {
    try {
      setItems(await getKnowledgeVersions())
      setError('')
    } catch (e) {
      setError(String(e))
    }
  }

  useEffect(() => { void refresh(); void loadBase() }, [capability])

  async function loadBase() {
    try {
      setBase(await getCurrentKnowledgeBase(capability))
    } catch (e) {
      setError(String(e))
    }
  }

  async function ingest() {
    if (!file || loading) return
    setLoading(true)
    setError('')
    try {
      await ingestKnowledgeSource(file, { capability, domain, version, author })
      setFile(null)
      await refresh()
      await loadBase()
    } catch (e) {
      setError(String(e))
    } finally {
      setLoading(false)
    }
  }

  async function addKnowledgeUpdate() {
    if (!updateFile || loading) return
    setLoading(true)
    setError('')
    try {
      await ingestKnowledgeUpdate(updateFile, { capability, domain, version: updateVersion, author })
      setUpdateFile(null)
      await refresh()
    } catch (e) {
      setError(String(e))
    } finally {
      setLoading(false)
    }
  }

  async function review(id: number) {
    setLoading(true)
    setError('')
    try {
      await reviewKnowledgeVersion(id, 'Revue humaine effectuée dans Knowledge Studio.')
      await refresh()
    } catch (e) {
      setError(String(e))
    } finally {
      setLoading(false)
    }
  }

  async function publish(id: number) {
    setLoading(true)
    setError('')
    try {
      await publishKnowledgeVersion(id)
      await refresh()
      await loadBase()
    } catch (e) {
      setError(String(e))
    } finally {
      setLoading(false)
    }
  }

  async function previewDocument(id: number) {
    setLoading(true)
    setError('')
    try {
      setPreview(await getKnowledgeDocument(id))
    } catch (e) {
      setError(String(e))
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <span className="eyebrow">KNOWLEDGE ENGINEERING</span>
          <h1>Knowledge Studio</h1>
          <p>
            Importer une spécification métier, la transformer en connaissance structurée,
            la faire relire puis publier une version utilisable par le moteur AI/RAG.
          </p>
        </div>
      </div>

      <div className="knowledge-grid">
        <section className="workspace-card knowledge-editor">
          <div className="panel-heading">
            <div><span className="eyebrow">INTAKE</span><h2>Nouvelle connaissance</h2></div>
            <span className="ai-badge">AI EXTRACTION</span>
          </div>
          <div className="knowledge-form">
            <label>Capability<input value={capability} onChange={e => setCapability(e.target.value)} /></label>
            <label>Domaine<input value={domain} onChange={e => setDomain(e.target.value)} /></label>
            <label>Version<input value={version} onChange={e => setVersion(e.target.value)} /></label>
            <label>Expert / auteur<input value={author} onChange={e => setAuthor(e.target.value)} /></label>
            <label>Source métier<input type="file" accept=".md,.txt,.json" onChange={e => setFile(e.target.files?.[0] ?? null)} /></label>
            <div className="knowledge-form-actions">
              <span className="mono">{file ? file.name : 'Aucun fichier sélectionné'}</span>
              <button className="primary-button" onClick={() => void ingest()} disabled={!file || loading}>Ingest / Extraire</button>
            </div>
          </div>
        </section>

        <section className="workspace-card knowledge-editor">
          <div className="panel-heading">
            <div><span className="eyebrow">INCREMENTAL KNOWLEDGE</span><h2>Ajouter une nouvelle connaissance</h2></div>
            <span className="ai-badge">MERGE WITH CURRENT BASE</span>
          </div>
          <p>Une nouvelle note, règle, exception ou expertise est fusionnée avec la dernière version publiée pour produire une nouvelle version DRAFT. L'ancienne version reste historisée.</p>
          <div className="knowledge-form">
            <label>Nouvelle version<input value={updateVersion} onChange={e => setUpdateVersion(e.target.value)} /></label>
            <label>Source complémentaire<input type="file" accept=".md,.txt,.json" onChange={e => setUpdateFile(e.target.files?.[0] ?? null)} /></label>
            <div className="knowledge-form-actions">
              <span className="mono">{updateFile ? updateFile.name : 'Aucune nouvelle connaissance sélectionnée'}</span>
              <button className="primary-button" onClick={() => void addKnowledgeUpdate()} disabled={!updateFile || loading}>Intégrer la connaissance</button>
            </div>
          </div>
        </section>

        <section className="workspace-card">
          <div className="panel-heading">
            <div><span className="eyebrow">LIFECYCLE</span><h2>Versions métier</h2></div>
            <button className="primary-button" onClick={() => void refresh()} disabled={loading}>Rafraîchir</button>
          </div>
          <div className="table-wrap">
            <table>
              <thead><tr><th>Capability</th><th>Version</th><th>Source</th><th>Statut</th><th>Actions</th></tr></thead>
              <tbody>
                {items.map(item => (
                  <tr key={item.id}>
                    <td><div className="mono">{item.capability}</div><div>{item.domain}</div></td>
                    <td className="mono">{item.version}</td>
                    <td><div>{item.sourceName}</div><div className="mono">{item.checksumSha256.slice(0, 12)}…</div></td>
                    <td><span className={`status ${item.status.toLowerCase()}`}>{item.status}</span></td>
                    <td>
                      <div className="inline-actions">
                        <button onClick={() => void previewDocument(item.id)} disabled={loading}>Aperçu</button>{item.status === 'DRAFT' && <button onClick={() => void review(item.id)} disabled={loading}>Review</button>}
                        {item.status === 'REVIEWED' && <button onClick={() => void publish(item.id)} disabled={loading}>Publier</button>}
                      </div>
                    </td>
                  </tr>
                ))}
                {!items.length && <tr><td colSpan={5}>Aucune version importée.</td></tr>}
              </tbody>
            </table>
          </div>
        </section>
      </div>

      {base && <section className="workspace-card knowledge-preview"><div className="panel-heading"><div><span className="eyebrow">AUTHORITATIVE BASE</span><h2>Base de connaissance publiée</h2></div><button className="primary-button" onClick={() => void loadBase()}>Rafraîchir</button></div><div className="knowledge-panel"><p>{base.items.length} éléments actuellement publiés pour <span className="mono">{base.capability}</span>.</p><pre>{JSON.stringify(base.items, null, 2)}</pre></div></section>}

      {preview && <section className="workspace-card knowledge-preview"><div className="panel-heading"><div><span className="eyebrow">PREVIEW</span><h2>Connaissance structurée</h2></div><button className="primary-button" onClick={() => setPreview(null)}>Fermer</button></div><pre>{JSON.stringify(preview, null, 2)}</pre></section>}
      {error && <div className="error-banner">{error}</div>}
      <div className="knowledge-panel">
        <h3>Principe</h3>
        <p>DRAFT → REVIEWED → PUBLISHED. Seule une version publiée devient une source autoritative pour l’exécution métier et le RAG.</p>
      </div>
    </div>
  )
}
