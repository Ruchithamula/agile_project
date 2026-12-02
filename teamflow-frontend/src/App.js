import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { Toaster } from 'react-hot-toast';
import { AuthProvider } from './context/AuthContext';
import PrivateRoute from './components/common/PrivateRoute';
import AppShell from './components/layout/AppShell';

// Auth pages
import Login from './pages/Login';
import Register from './pages/Register';

// App pages
import Dashboard from './pages/Dashboard';
import ProjectsList from './pages/ProjectsList';
import ProjectDetails from './pages/ProjectDetails';
import StoriesList from './pages/StoriesList';
import StoryDetails from './pages/StoryDetails';
import KanbanBoard from './pages/KanbanBoard';
import MyTasks from './pages/MyTasks';
import TeamMembers from './pages/TeamMembers';
import Notifications from './pages/Notifications';
import Profile from './pages/Profile';

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Toaster
          position="top-right"
          toastOptions={{
            duration: 3500,
            style: { fontSize: '14px', maxWidth: '380px' },
            success: { iconTheme: { primary: '#22c55e', secondary: '#fff' } },
            error:   { iconTheme: { primary: '#ef4444', secondary: '#fff' } },
          }}
        />
        <Routes>
          {/* Public */}
          <Route path="/login"    element={<Login />} />
          <Route path="/register" element={<Register />} />

          {/* Protected — wrapped in AppShell (sidebar + topbar) */}
          <Route element={<PrivateRoute><AppShell /></PrivateRoute>}>
            <Route path="/"                                   element={<Navigate to="/dashboard" replace />} />
            <Route path="/dashboard"                          element={<Dashboard />} />
            <Route path="/projects"                           element={<ProjectsList />} />
            <Route path="/projects/:id"                       element={<ProjectDetails />} />
            <Route path="/projects/:projectId/stories"        element={<StoriesList />} />
            <Route path="/stories/:id"                        element={<StoryDetails />} />
            <Route path="/projects/:projectId/kanban"         element={<KanbanBoard />} />
            <Route path="/my-tasks"                           element={<MyTasks />} />
            <Route path="/team"                               element={<TeamMembers />} />
            <Route path="/notifications"                      element={<Notifications />} />
            <Route path="/profile"                            element={<Profile />} />
          </Route>

          <Route path="*" element={<Navigate to="/dashboard" replace />} />
        </Routes>
      </AuthProvider>
    </BrowserRouter>
  );
}
