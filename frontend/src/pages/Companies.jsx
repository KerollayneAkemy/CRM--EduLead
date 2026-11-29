import { useEffect, useState } from 'react';
import { api } from '../api';

const emptyForm = {
    nome: '',
    plano: 'ESSENCIAL',
    nomeGestor: '',
    emailGestor: '',
    senhaGestor: ''
};

const planName = plan => plan === 'PROFISSIONAL' ? 'Profissional' : 'Essencial';

export default function Companies({ notice }) {
    const [companies, setCompanies] = useState([]);
    const [form, setForm] = useState(emptyForm);
    const [editing, setEditing] = useState(null);
    const [busy, setBusy] = useState(false);
    const [updatingId, setUpdatingId] = useState(null);

    const load = async () => {
        try {
            setCompanies(await api('/empresas'));
        } catch (error) {
            notice(error.message);
        }
    };

    useEffect(() => {
        window.scrollTo(0, 0);
        load();
    }, []);

    const updateForm = (field, value) => setForm(current => ({ ...current, [field]: value }));

    async function submit(event) {
        event.preventDefault();
        setBusy(true);
        try {
            await api('/empresas', { method: 'POST', body: JSON.stringify(form) });
            setForm(emptyForm);
            await load();
            notice('Empresa e gestor inicial cadastrados.');
        } catch (error) {
            notice(error.message);
        } finally {
            setBusy(false);
        }
    }

    async function updateCompany(company, changes, message) {
        setUpdatingId(company.id);
        try {
            await api(`/empresas/${company.id}`, {
                method: 'PUT',
                body: JSON.stringify({
                    nome: changes.nome ?? company.nome,
                    plano: changes.plano ?? company.plano,
                    ativo: changes.ativo ?? company.ativo
                })
            });
            setEditing(null);
            await load();
            notice(message);
        } catch (error) {
            notice(error.message);
        } finally {
            setUpdatingId(null);
        }
    }

    function toggleCompany(company) {
        const activating = company.ativo === false;
        if (!activating && !window.confirm(`Desativar ${company.nome}? As contas desta empresa não poderão acessar o sistema.`)) {
            return;
        }
        updateCompany(company, { ativo: activating }, activating ? 'Empresa ativada.' : 'Empresa desativada.');
    }

    function saveEdit(event) {
        event.preventDefault();
        updateCompany(editing, { nome: editing.nome.trim(), plano: editing.plano }, 'Empresa atualizada.');
    }

    return (
        <section className="company-page management-page">
            <div className="title-row">
                <div>
                    <p className="eyebrow">ADMINISTRAÇÃO DA PLATAFORMA</p>
                    <h1>Empresas</h1>
                    <p>Cadastre organizações isoladas e crie o gestor inicial de cada uma.</p>
                </div>
            </div>

            <div className="company-management-grid">
                <form className="company-form" onSubmit={submit}>
                    <div className="company-form-heading">
                        <span aria-hidden="true">▦</span>
                        <div>
                            <h2>Nova empresa</h2>
                            <p>O e-mail do gestor será exclusivo desta empresa.</p>
                        </div>
                    </div>

                    <label>Nome da empresa
                        <input value={form.nome} onChange={event => updateForm('nome', event.target.value)} placeholder="Ex.: Escola Horizonte" required />
                    </label>
                    <label>Plano
                        <select value={form.plano} onChange={event => updateForm('plano', event.target.value)}>
                            <option value="ESSENCIAL">Essencial</option>
                            <option value="PROFISSIONAL">Profissional</option>
                        </select>
                    </label>

                    <div className="company-form-divider"><span>Gestor inicial</span></div>

                    <label>Nome completo
                        <input value={form.nomeGestor} onChange={event => updateForm('nomeGestor', event.target.value)} required />
                    </label>
                    <label>E-mail de acesso
                        <input type="email" value={form.emailGestor} onChange={event => updateForm('emailGestor', event.target.value)} required />
                    </label>
                    <label>Senha inicial
                        <input type="password" minLength="8" value={form.senhaGestor} onChange={event => updateForm('senhaGestor', event.target.value)} placeholder="Ao menos 8 caracteres" required />
                    </label>

                    <button disabled={busy}>{busy ? 'Cadastrando...' : 'Cadastrar empresa'}</button>
                </form>

                <section className="company-list-panel">
                    <div className="records-panel-head">
                        <div>
                            <h2>Empresas cadastradas</h2>
                            <span>{companies.length} organização(ões)</span>
                        </div>
                    </div>

                    <div className="company-cards">
                        {companies.map(company => {
                            const isInactive = company.ativo === false;
                            const isUpdating = updatingId === company.id;
                            return (
                                <article className={`company-card ${isInactive ? 'is-inactive' : ''}`} key={company.id}>
                                    <div className="company-mark" aria-hidden="true">{(company.nome || 'E').trim().charAt(0).toUpperCase()}</div>
                                    <div className="company-card-content">
                                        <div className="company-card-title">
                                            <h3>{company.nome}</h3>
                                            <span className={isInactive ? 'status-off' : 'status-on'}>{isInactive ? 'Inativa' : 'Ativa'}</span>
                                        </div>
                                        <p>Plano {planName(company.plano)}</p>
                                    </div>
                                    <div className="company-card-actions">
                                        <button type="button" className="company-edit" onClick={() => setEditing({ ...company })} disabled={isUpdating}>Editar</button>
                                        <button type="button" className={isInactive ? 'company-activate' : 'company-deactivate'} onClick={() => toggleCompany(company)} disabled={isUpdating}>
                                            {isUpdating ? 'Salvando...' : isInactive ? 'Ativar' : 'Desativar'}
                                        </button>
                                    </div>
                                </article>
                            );
                        })}

                        {!companies.length && <div className="empty-state">Nenhuma empresa cadastrada ainda.</div>}
                    </div>
                </section>
            </div>

            {editing && (
                <div className="modal company-edit-modal" role="dialog" aria-modal="true" aria-labelledby="company-edit-title" onMouseDown={() => setEditing(null)}>
                    <section onMouseDown={event => event.stopPropagation()}>
                        <button type="button" className="company-modal-close" aria-label="Fechar edição" onClick={() => setEditing(null)}>×</button>
                        <p className="eyebrow">CONFIGURAÇÃO DA EMPRESA</p>
                        <h2 id="company-edit-title">Editar empresa</h2>
                        <p className="company-edit-copy">Atualize o nome exibido e o plano contratado.</p>
                        <form className="company-edit-form" onSubmit={saveEdit}>
                            <label>Nome da empresa
                                <input value={editing.nome} onChange={event => setEditing(current => ({ ...current, nome: event.target.value }))} required autoFocus />
                            </label>
                            <label>Plano
                                <select value={editing.plano || 'ESSENCIAL'} onChange={event => setEditing(current => ({ ...current, plano: event.target.value }))}>
                                    <option value="ESSENCIAL">Essencial</option>
                                    <option value="PROFISSIONAL">Profissional</option>
                                </select>
                            </label>
                            <div className="company-edit-actions">
                                <button type="button" className="company-cancel" onClick={() => setEditing(null)}>Cancelar</button>
                                <button disabled={updatingId === editing.id}>{updatingId === editing.id ? 'Salvando...' : 'Salvar alterações'}</button>
                            </div>
                        </form>
                    </section>
                </div>
            )}
        </section>
    );
}
