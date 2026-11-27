import { Route, Routes } from 'react-router-dom';
import { Layout } from './components/Layout';
import { ComparePage } from './pages/ComparePage';
import { NotFoundPage } from './pages/NotFoundPage';
import { RunPage } from './pages/RunPage';
import { ScenarioEditPage } from './pages/ScenarioEditPage';
import { ScenarioPage } from './pages/ScenarioPage';
import { ScenariosPage } from './pages/ScenariosPage';

export function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route index element={<ScenariosPage />} />
        <Route path="scenarios/nouveau" element={<ScenarioEditPage />} />
        <Route path="scenarios/:id" element={<ScenarioPage />} />
        <Route path="scenarios/:id/modifier" element={<ScenarioEditPage />} />
        <Route path="executions/:id" element={<RunPage />} />
        <Route path="comparer" element={<ComparePage />} />
        <Route path="*" element={<NotFoundPage />} />
      </Route>
    </Routes>
  );
}
