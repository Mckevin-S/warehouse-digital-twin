import { NavLink, Outlet } from 'react-router-dom';

export function Layout() {
  return (
    <>
      <header className="topbar">
        <div className="topbar-inner">
          <NavLink to="/" className="brand">
            Quai 7
          </NavLink>
          <span className="brand-tag">Jumeau numérique d'entrepôt logistique</span>
          <nav aria-label="Navigation principale">
            <NavLink to="/" end>
              Scénarios
            </NavLink>
            <NavLink to="/scenarios/nouveau">Nouveau scénario</NavLink>
          </nav>
        </div>
      </header>
      <main>
        <Outlet />
      </main>
    </>
  );
}
