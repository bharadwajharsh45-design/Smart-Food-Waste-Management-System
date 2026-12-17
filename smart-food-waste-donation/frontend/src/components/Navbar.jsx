import React from 'react';
import {
  Leaf,
  BarChart3,
  ShoppingBag,
  HeartHandshake,
  Users,
  RefreshCw,
} from 'lucide-react';

const NAV_ITEMS = [
  { id: 'dashboard', label: 'Impact Dashboard', icon: BarChart3 },
  { id: 'ngo', label: 'NGO Marketplace', icon: ShoppingBag },
  { id: 'donor', label: 'Donor Portal', icon: HeartHandshake },
  { id: 'directory', label: 'Register & Directory', icon: Users },
];

export default function Navbar({
  activeTab,
  onTabChange,
  backendOnline,
  onRefresh,
  isRefreshing,
}) {
  return (
    <header className="topbar">
      <div className="topbar-inner">
        <div className="brand" onClick={() => onTabChange('dashboard')}>
          <div className="brand-icon">
            <Leaf size={22} />
          </div>
          <div>
            <div className="brand-title">FoodBridge</div>
            <div className="brand-subtitle">Smart Food Rescue &amp; NGO Network</div>
          </div>
        </div>

        <nav className="nav-tabs" aria-label="Primary navigation">
          {NAV_ITEMS.map(({ id, label, icon: Icon }) => (
            <button
              key={id}
              type="button"
              className={`nav-tab ${activeTab === id ? 'active' : ''}`}
              onClick={() => onTabChange(id)}
            >
              <Icon size={16} />
              <span>{label}</span>
            </button>
          ))}
        </nav>

        <div className="topbar-actions">
          <span
            className={`connection-pill ${backendOnline ? 'online' : 'offline'}`}
            title={
              backendOnline
                ? 'Connected to Spring Boot + MySQL API'
                : 'Spring Boot backend not reachable on port 8080'
            }
          >
            <span className="dot" />
            {backendOnline ? 'API Live' : 'API Offline'}
          </span>

          <button
            type="button"
            className="btn btn-ghost btn-sm"
            onClick={onRefresh}
            disabled={isRefreshing}
            title="Refresh data from server"
          >
            <RefreshCw size={15} className={isRefreshing ? 'spin' : ''} />
            <span>Sync</span>
          </button>
        </div>
      </div>
    </header>
  );
}
