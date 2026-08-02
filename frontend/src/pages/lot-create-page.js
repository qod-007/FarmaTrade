import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { MapContainer, TileLayer, Marker, useMapEvents } from 'react-leaflet';
import L from 'leaflet';
import 'leaflet/dist/leaflet.css';
import markerIcon2x from 'leaflet/dist/images/marker-icon-2x.png';
import markerIcon from 'leaflet/dist/images/marker-icon.png';
import markerShadow from 'leaflet/dist/images/marker-shadow.png';
import { useAuth } from '../hooks/auth-hook';
import * as lotService from '../services/lot-service';
import * as biddingService from '../services/bidding-service';

delete L.Icon.Default.prototype._getIconUrl;
L.Icon.Default.mergeOptions({
  iconRetinaUrl: markerIcon2x,
  iconUrl: markerIcon,
  shadowUrl: markerShadow,
});

const INDIA_CENTER = [20.5937, 78.9629];
// The backend requires an endTime for fixed-price lots too, even though there's no natural
// "auction end." Treated as a listing expiry rather than a bidding deadline.
const FIXED_PRICE_LISTING_DAYS = 30;

// Reverse-geocodes a map click into a short "City, State" style name, using Nominatim -- the
// same free OpenStreetMap geocoding service logistics-service already uses on the backend for
// forward geocoding, so this is a consistent choice rather than a new dependency. Nominatim's
// own reverse endpoint returns a very long, full-postal-address display_name; this instead
// builds a short name from the structured address fields, matching the "e.g. Nashik, MH" style
// the location field already asks for.
async function reverseGeocode(lat, lng) {
  try {
    const response = await fetch(
      `https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat=${lat}&lon=${lng}&zoom=10`,
      { headers: { Accept: 'application/json' } }
    );
    if (!response.ok) {
      return null;
    }
    const data = await response.json();
    const address = data.address || {};
    const place = address.city || address.town || address.village || address.county || address.state_district;
    const state = address.state;
    if (place && state) {
      return `${place}, ${state}`;
    }
    return place || state || data.display_name || null;
  } catch {
    return null;
  }
}

function LocationPicker({ position, onPick }) {
  useMapEvents({
    click(event) {
      onPick(event.latlng);
    },
  });
  return position ? <Marker position={position} /> : null;
}

export function LotCreatePage() {
  const { user, token } = useAuth();
  const navigate = useNavigate();

  const [cropName, setCropName] = useState('');
  const [grade, setGrade] = useState('A');
  const [quantity, setQuantity] = useState('');
  const [unit, setUnit] = useState('KG');
  const [saleType, setSaleType] = useState('AUCTION');
  const [basePrice, setBasePrice] = useState('');
  const [fixedPrice, setFixedPrice] = useState('');
  const [auctionDurationMinutes, setAuctionDurationMinutes] = useState('60');
  const [locationName, setLocationName] = useState('');
  const [position, setPosition] = useState(null);
  const [locatingName, setLocatingName] = useState(false);
  const [image, setImage] = useState(null);
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  async function handleMapPick(latlng) {
    setPosition(latlng);
    setLocatingName(true);
    const name = await reverseGeocode(latlng.lat, latlng.lng);
    setLocatingName(false);
    // Always reflects the pin's current spot -- if the farmer clicks again to fine-tune the
    // location, the name updates to match rather than staying stuck on the first click. They
    // can still freely edit the text field afterward if the auto-filled name isn't quite right.
    if (name) {
      setLocationName(name);
    }
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setError('');

    if (!position) {
      setError("Click the map to set the lot's location.");
      return;
    }

    setSubmitting(true);
    try {
      const lot = await lotService.createLot(
        {
          farmerId: user.id,
          cropName,
          grade,
          quantity,
          unit,
          saleType,
          basePrice: saleType === 'AUCTION' ? basePrice : undefined,
          fixedPrice: saleType === 'FIXED_PRICE' ? fixedPrice : undefined,
          auctionDurationMinutes: saleType === 'AUCTION' ? auctionDurationMinutes : undefined,
          latitude: position.lat,
          longitude: position.lng,
          locationName,
        },
        image,
        token
      );

      const endTime =
        saleType === 'AUCTION'
          ? new Date(Date.now() + Number(auctionDurationMinutes) * 60 * 1000).toISOString()
          : new Date(Date.now() + FIXED_PRICE_LISTING_DAYS * 24 * 60 * 60 * 1000).toISOString();

      // The lot only exists in lot-service so far — it isn't biddable/purchasable until
      // bidding-service also has an Auction row for it. startingPrice is required by
      // bidding-service even for FIXED_PRICE lots (its own @NotNull, separate from the
      // optional fixedPrice field) — for fixed-price, it's just set equal to fixedPrice.
      await biddingService.createAuction(
        {
          lotId: lot.id,
          farmerId: user.id,
          lotType: saleType,
          startingPrice: saleType === 'AUCTION' ? Number(basePrice) : Number(fixedPrice),
          fixedPrice: saleType === 'FIXED_PRICE' ? Number(fixedPrice) : undefined,
          endTime,
        },
        token
      );

      navigate('/farmer/dashboard');
    } catch (err) {
      setError(err.message || 'Could not create the lot.');
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h1 className="page-title">Create a lot</h1>
          <p className="page-subtitle">List produce for auction or fixed-price sale.</p>
        </div>
      </div>

      <div className="card">
        <div className="card-body">
          <form className="form" style={{ maxWidth: 'none' }} onSubmit={handleSubmit}>
            <div className="field">
              <label className="field-label" htmlFor="cropName">Crop</label>
              <input id="cropName" className="input" value={cropName} onChange={(e) => setCropName(e.target.value)} required />
            </div>

            <div className="field">
              <label className="field-label" htmlFor="grade">Grade</label>
              <select id="grade" className="select" value={grade} onChange={(e) => setGrade(e.target.value)}>
                <option value="A">A — Premium</option>
                <option value="B">B — Standard</option>
                <option value="C">C — Below standard</option>
              </select>
            </div>

            <div className="field">
              <label className="field-label" htmlFor="quantity">Quantity</label>
              <input
                id="quantity"
                className="input"
                type="number"
                min="0"
                step="0.01"
                value={quantity}
                onChange={(e) => setQuantity(e.target.value)}
                required
              />
            </div>

            <div className="field">
              <label className="field-label" htmlFor="unit">Unit</label>
              <select id="unit" className="select" value={unit} onChange={(e) => setUnit(e.target.value)}>
                <option value="KG">KG</option>
                <option value="TON">TON</option>
                <option value="QUINTAL">QUINTAL</option>
              </select>
            </div>

            <div className="field">
              <span className="field-label">Sale mode</span>
              <div className="role-tabs">
                <button type="button" className={saleType === 'AUCTION' ? 'active' : ''} onClick={() => setSaleType('AUCTION')}>
                  Auction
                </button>
                <button type="button" className={saleType === 'FIXED_PRICE' ? 'active' : ''} onClick={() => setSaleType('FIXED_PRICE')}>
                  Fixed price
                </button>
              </div>
            </div>

            {saleType === 'AUCTION' ? (
              <>
                <div className="field">
                  <label className="field-label" htmlFor="basePrice">Base price (₹)</label>
                  <input
                    id="basePrice"
                    className="input"
                    type="number"
                    min="0.01"
                    step="0.01"
                    value={basePrice}
                    onChange={(e) => setBasePrice(e.target.value)}
                    required
                  />
                  <span className="field-hint">Minimum bid the auction starts from.</span>
                </div>
                <div className="field">
                  <label className="field-label" htmlFor="auctionDurationMinutes">Auction duration (minutes)</label>
                  <input
                    id="auctionDurationMinutes"
                    className="input"
                    type="number"
                    min="1"
                    value={auctionDurationMinutes}
                    onChange={(e) => setAuctionDurationMinutes(e.target.value)}
                    required
                  />
                </div>
              </>
            ) : (
              <div className="field">
                <label className="field-label" htmlFor="fixedPrice">Fixed price (₹)</label>
                <input
                  id="fixedPrice"
                  className="input"
                  type="number"
                  min="0.01"
                  step="0.01"
                  value={fixedPrice}
                  onChange={(e) => setFixedPrice(e.target.value)}
                  required
                />
                <span className="field-hint">First buyer who pays this price wins instantly.</span>
              </div>
            )}

            <div className="field">
              <label className="field-label" htmlFor="locationName">Lot location</label>
              <input
                id="locationName"
                className="input"
                value={locationName}
                onChange={(e) => setLocationName(e.target.value)}
                placeholder="e.g. Nashik, MH"
                required
              />
              <span className="field-hint">Click the map to set the exact pickup point.</span>
              <div style={{ height: 260, marginTop: 8, borderRadius: 'var(--radius)', overflow: 'hidden' }}>
                <MapContainer center={INDIA_CENTER} zoom={5} style={{ height: '100%', width: '100%' }}>
                  <TileLayer attribution="&copy; OpenStreetMap contributors" url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png" />
                  <LocationPicker position={position} onPick={handleMapPick} />
                </MapContainer>
              </div>
              {position ? (
                <span className="field-hint">
                  {locatingName ? 'Looking up location name…' : null} Lat: {position.lat.toFixed(4)}, Lng: {position.lng.toFixed(4)}
                </span>
              ) : null}
            </div>

            <div className="field">
              <label className="field-label" htmlFor="image">Photo (optional)</label>
              <input id="image" type="file" accept="image/*" onChange={(e) => setImage(e.target.files?.[0] || null)} />
            </div>

            {error ? <p className="form-error">{error}</p> : null}

            <button type="submit" className="btn btn-primary" disabled={submitting}>
              {submitting ? 'Creating…' : 'Create lot'}
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}
