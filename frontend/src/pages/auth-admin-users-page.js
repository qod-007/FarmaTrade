import { useEffect, useState } from 'react';
import { useAuth } from '../hooks/auth-hook';
import * as authService from '../services/auth-service';
import { DataTable } from '../components/data-table';
import { StatusBadge } from '../components/status-badge';

export function AuthAdminUsersPage() {
  const { token } = useAuth();
  const [page, setPage] = useState(null);
  const [search, setSearch] = useState('');
  const [error, setError] = useState('');
  const [busyId, setBusyId] = useState(null);

  function load() {
    authService
      .listUsers(token, { search })
      .then(setPage)
      .catch((err) => setError(err.message || 'Could not load users.'));
  }

  useEffect(load, [token]); // eslint-disable-line react-hooks/exhaustive-deps

  async function handleToggle(user) {
    setBusyId(user.id);
    try {
      await authService.setUserStatus(token, user.id, !user.enabled);
      load();
    } catch (err) {
      setError(err.message || 'Could not update status.');
    } finally {
      setBusyId(null);
    }
  }

  const columns = [
    { key: 'fullName', label: 'Name' },
    { key: 'email', label: 'Email' },
    { key: 'role', label: 'Role' },
    { key: 'enabled', label: 'Status', render: (row) => <StatusBadge status={row.enabled ? 'ENABLED' : 'DISABLED'} /> },
    {
      key: 'actions',
      label: '',
      render: (row) => (
        <button type="button" className="btn btn-secondary" disabled={busyId === row.id} onClick={() => handleToggle(row)}>
          {row.enabled ? 'Disable' : 'Enable'}
        </button>
      ),
    },
  ];

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h1 className="page-title">Users</h1>
          <p className="page-subtitle">Search and manage accounts.</p>
        </div>
      </div>

      <div className="field" style={{ maxWidth: 320 }}>
        <input
          className="input"
          placeholder="Search by name or email"
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          onKeyDown={(e) => e.key === 'Enter' && load()}
        />
      </div>

      {error ? <p className="form-error">{error}</p> : null}
      {page === null && !error ? (
        <p className="loading-text">Loading…</p>
      ) : (
        <DataTable columns={columns} rows={page.content} emptyText="No users found." />
      )}
    </div>
  );
}
