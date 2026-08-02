import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../hooks/auth-hook';
import * as lotService from '../services/lot-service';
import { StatTile, StatTileRow } from '../components/stat-tile';
import { DataTable } from '../components/data-table';
import { StatusBadge } from '../components/status-badge';
import { formatCurrency } from '../utils/format-currency';

export function LotDashboardPage() {
  const { user, token } = useAuth();
  const [lots, setLots] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    let cancelled = false;
    lotService
      .getLotsByFarmer(user.id, token)
      .then((data) => {
        if (!cancelled) setLots(data);
      })
      .catch((err) => {
        if (!cancelled) setError(err.message || 'Could not load your lots.');
      });
    return () => {
      cancelled = true;
    };
  }, [user.id, token]);

  const listed = lots?.filter((lot) => lot.status === 'LISTED' || lot.status === 'ACTIVE').length ?? 0;
  const sold = lots?.filter((lot) => lot.status === 'SOLD') ?? [];
  const expired = lots?.filter((lot) => lot.status === 'EXPIRED' || lot.status === 'CANCELLED').length ?? 0;
  const revenue = sold.reduce((sum, lot) => sum + Number(lot.currentHighestBid ?? lot.fixedPrice ?? 0), 0);

  const columns = [
    { key: 'cropName', label: 'Crop' },
    { key: 'grade', label: 'Grade' },
    { key: 'quantity', label: 'Qty' },
    { key: 'saleType', label: 'Mode', render: (row) => (row.saleType === 'AUCTION' ? 'Auction' : 'Fixed price') },
    {
      key: 'price',
      label: 'Price / Bid',
      render: (row) => formatCurrency(row.saleType === 'AUCTION' ? row.currentHighestBid ?? row.basePrice : row.fixedPrice),
    },
    { key: 'status', label: 'Status', render: (row) => <StatusBadge status={row.status} /> },
  ];

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h1 className="page-title">Your lots</h1>
          <p className="page-subtitle">Manage your produce listings.</p>
        </div>
        <Link to="/farmer/create-lot" className="btn btn-primary">
          Create lot
        </Link>
      </div>

      <StatTileRow>
        <StatTile label="Listed" value={listed} />
        <StatTile label="Sold" value={sold.length} />
        <StatTile label="Expired" value={expired} />
        <StatTile label="Revenue" value={formatCurrency(revenue)} />
      </StatTileRow>

      {error ? <p className="form-error">{error}</p> : null}
      {lots === null && !error ? (
        <p className="loading-text">Loading…</p>
      ) : (
        <DataTable columns={columns} rows={lots} emptyText="No lots yet — create your first one." />
      )}
    </div>
  );
}
