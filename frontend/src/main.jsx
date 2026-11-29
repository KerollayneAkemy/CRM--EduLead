import { useEffect, useState } from 'react';
import { createRoot } from 'react-dom/client';
import './style.css';
import { api } from './api';

import Header from './components/Header';
import Sidebar from './components/Sidebar';
import Profile from './components/Profile';

import Login from './pages/Login';
import Dashboard from './pages/Dashboard';
import Pipeline from './pages/Pipeline';
import LeadList from './pages/LeadList';
import LeadForm from './pages/LeadForm';
import Records from './pages/Records';
import ArchivedCourses from './pages/ArchivedCourses';
import Tasks from './pages/Tasks';
import UserProfile from './pages/UserProfile';
import Presentation from './pages/Presentation';
import Assistant from './pages/Assistant';
import Companies from './pages/Companies';

function App() {
    const [session, setSession] = useState(() =>
        JSON.parse(localStorage.getItem('edulead-session') || 'null')
    );
    const [presentation, setPresentation] = useState(() =>
        !session && localStorage.getItem('edulead-onboarding-seen') !== 'true'
    );

    function openLogin() {
        localStorage.setItem('edulead-onboarding-seen', 'true');
        setPresentation(false);
    }

    if (presentation && !session) {
        return <Presentation onBack={openLogin} />;
    }

    return session ? (
        <CRM
            session={session}
            logout={() => {
                localStorage.removeItem('edulead-session');
                setSession(null);
            }}
        />
    ) : (
        <Login onLogin={setSession} onPresentation={() => setPresentation(true)} />
    );
}

function CRM({ logout, session }) {
    const isManager = ['GESTOR', 'GESTORA', 'ADMIN'].includes(
        session?.usuario?.cargo
    );
    const isPlatformAdmin = session?.usuario?.administradorPlataforma === true;
    const [page, setPage] = useState('Dashboard');
    const [menuOpen, setMenuOpen] = useState(false);
    const [leads, setLeads] = useState([]);
    const [courses, setCourses] = useState([]);
    const [users, setUsers] = useState([]);
    const [dash, setDash] = useState({});
    const [toast, setToast] = useState('');
    const [selected, setSelected] = useState(null);

    const notice = m => {
        setToast(m);
        setTimeout(() => setToast(''), 3000);
    };

    const load = async () => {
        try {
            const [a, b, c, d] = await Promise.all([
                api('/interessados'),
                api('/cursos'),
                isManager
                    ? api('/usuarios')
                    : Promise.resolve([session.usuario]),
                api('/dashboard')
            ]);

            setLeads(a);
            setCourses(b);
            setUsers(c);
            setDash(d);
        } catch (e) {
            notice(e.message);
        }
    };

    useEffect(() => {
        load();
    }, []);

    const nav = p => {
        setSelected(null);
        setPage(p);
    };

    const common = {
        leads,
        courses,
        users,
        load,
        notice,
        nav
    };

    return (
        <>
            <Header
                user={session?.usuario}
                logout={logout}
                onHome={() => nav('Dashboard')}
                onProfile={() => nav('Meu perfil')}
                onAssistant={() => nav('Assistente')}
                onToggleMenu={() => setMenuOpen(!menuOpen)}
            />

            <Sidebar
                page={page}
                nav={nav}
                isManager={isManager}
                isPlatformAdmin={isPlatformAdmin}
                isOpen={menuOpen}
                onClose={() => setMenuOpen(false)}
            />

            <main>
                {page === 'Dashboard' && (
                    <Dashboard dash={dash} leads={leads} courses={courses} nav={nav} />
                )}

                {page === 'Meu perfil' && <UserProfile notice={notice} />}

                {page === 'Assistente' && <Assistant notice={notice} />}

                {page === 'Funil' && <Pipeline {...common} />}

                {page === 'Interessados' && (
                    <LeadList {...common} open={setSelected} />
                )}

                {page === 'Novo interessado' && <LeadForm {...common} />}

                {isManager && page === 'Cursos' && (
                    <Records
                        {...common}
                        type="Cursos"
                        path="/cursos"
                        fields={['nome', 'descricao']}
                    />
                )}

                {isManager && page === 'Cursos arquivados' && (
                    <ArchivedCourses {...common} />
                )}

                {isManager && page === 'Usuários' && (
                    <Records
                        {...common}
                        type="Usuários"
                        path="/usuarios"
                        fields={['nome', 'email', 'senha', 'cargo']}
                    />
                )}

                {isPlatformAdmin && page === 'Empresas' && <Companies notice={notice} />}

                {page === 'Tarefas' && <Tasks {...common} />}

                {selected && (
                    <Profile
                        lead={selected}
                        session={session}
                        close={() => setSelected(null)}
                        notice={notice}
                        courses={courses}
                        users={users}
                        load={load}
                    />
                )}
            </main>

            {toast && <div className="toast">✓ {toast}</div>}
        </>
    );
}

createRoot(document.getElementById('root')).render(<App />);
