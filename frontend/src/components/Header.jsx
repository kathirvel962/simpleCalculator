import React from 'react';

function Header({ healthStatus, historyCount, showHistoryMobile, onToggleHistoryMobile }) {
  const statusLabel =
    healthStatus === 'online'
      ? 'API Online'
      : healthStatus === 'checking'
        ? 'Connecting...'
        : 'API Offline';

  return (
    <header className="app-header">
      <div className="brand">
        <div className="brand-icon" aria-hidden="true">
          <span>fx</span>
        </div>
        <div>
          <h1 className="brand-title">Scientific Calculator</h1>
          <p className="brand-subtitle">Precision math powered by Spring Boot &amp; React</p>
        </div>
      </div>

      <div className="header-actions">
        <div className={`health-badge health-${healthStatus}`} title="Backend API status">
          <span className="health-dot" />
          <span>{statusLabel}</span>
        </div>

        <button
          type="button"
          className="history-toggle-btn"
          onClick={onToggleHistoryMobile}
          aria-expanded={showHistoryMobile}
        >
          <span>History</span>
          <span className="history-count-pill">{historyCount}</span>
        </button>
      </div>
    </header>
  );
}

export default Header;
