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
    const [busy, setBusy] = useState(false);

    const load = async () => {
        try {
            setCompanies(await api('/empresas'));
        } catch (error) {
            notice(error.message);
        }
    };

    useEffect(() => {
        load();
    }, []);

    async function submit(event) {
        event.preventDefault();
        setBusy(true);
        try {
            await api('/empresas', {
                method: 'POST',
                body: JSON.stringify(form)
            });
            setForm(emptyForm);
            await load();
            notice('Empresa e gestor inicial cadastrados.');
        } catch (error) {
            notice(error.message);
        } finally {
            setBusy(false);
        }
    }

    async function updateCompany(company, changes) {
        try {
            await api(`/empresas/${company.id}`, {
                method: 'PUT',
                body: JSON.stringify({
                    nome: company.nome,
                    plano: company.plano,
                    ativo: company.ativo,
                    ...changes
                })
            });
            await load();
            notice('Empresa atualizada.');
        } catch (error) {
            notice(error.message);
        }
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

                    <label>
                        Nome da empresa
                        <input
                            value={form.nome}
                            onChange={event => setForm({ ...form, nome: event.target.value })}
                            placeholder="Ex.: Escola Horizonte"
                            required
                        />
                    </label>

                    <label>
                        Plano
                        <select
                            value={form.plano}
                            onChange={event => setForm({ ...form, plano: event.target.value })}
                        >
                            <option value="ESSENCIAL">Essencial</option>
                            <option value="PROFISSIONAL">Profissional</option>
                        </select>
                    </label>

                    <div className="company-form-divider"><span>Gestor inicial</span></div>

                    <label>
                        Nome completo
                        <input
                            value={form.nomeGestor}
                            onChange={event => setForm({ ...form, nomeGestor: event.target.value })}
                            required
                        />
                    </label>

                    <label>
                        E-mail de acesso
                        <input
                            type="email"
                            value={form.emailGestor}
                            onChange={event => setForm({ ...form, emailGestor: event.target.value })}
                            required
                        />
                    </label>

                    <label>
                        Senha inicial
                        <input
                            type="password"
                            minLength="8"
                            value={form.senhaGestor}
                            onChange={event => setForm({ ...form, senhaGestor: event.target.value })}
                            placeholder="Ao menos 8 caracteres"
                            required
                        />
                    </label>

                    <button disabled={busy}>
                        {busy ? 'Cadastrando...' : 'Cadastrar empresa'}
                    </button>
                </form>

                <section className="company-list-panel">
                    <div className="records-panel-head">
                        <div>
                            <h2>Empresas cadastradas</h2>
                            <span>{companies.length} organização(ões)</span>
                        </div>
                    </div>

                    <div className="company-cards">
                        {companies.map(company => (
                            <article className={`company-card ${company.ativo === false ? 'is-inactive' : ''}`} key={company.id}>
                                <div className="company-mark" aria-hidden="true">
                                    {(company.nome || 'E').trim().charAt(0).toUpperCase()}
                                </div>
                                <div className="company-card-content">
                                    <div className="company-card-title">
                                        <h3>{company.nome}</h3>
                                        <span className={company.ativo === false ? 'status-off' : 'status-on'}>
                                            {company.ativo === false ? 'Inativa' : 'Ativa'}
                                        </span>
                                    </div>
                                    <p>Plano {planName(company.plano)}</p>
                                </div>
                                <div className="company-card-actions">
                                    <select
                                        aria-label={`Plano da empresa ${company.nome}`}
                                        value={company.plano || 'ESSENCIAL'}
                                        onChange={event => updateCompany(company, { plano: event.target.value })}
                                    >
                                        <option value="ESSENCIAL">Essencial</option>
                                        <option value="PROFISSIONAL">Profissional</option>
                                    </select>
                                    <button
                                        type="button"
                                        className={company.ativo === false ? 'company-activate' : 'company-deactivate'}
                                        onClick={() => updateCompany(company, { ativo: company.ativo === false })}
                                    >
                                        {company.ativo === false ? 'Ativar' : 'Desativar'}
                                    </button>
                                </div>
                            </article>
                        ))}

                        {!companies.length && (
                            <div className="empty-state">Nenhuma empresa cadastrada ainda.</div>
                        )}
                    </div>
                </section>
            </div>
        </section>
    );
}
