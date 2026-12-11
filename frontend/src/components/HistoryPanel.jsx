import React from 'react';

function HistoryPanel({
  history,
  isClearing,
  deletingId,
  onSelectEntry,
  onDeleteEntry,
  onClearHistory,
  isVisibleMobile,
}) {
  return (
    <aside
      className={`history-panel ${isVisibleMobile ? 'mobile-visible' : ''}`}
      aria-label="Calculation history"
    >
      <div className="history-header">
        <div>
          <h2 className="history-title">History</h2>
          <p className="history-subtitle">Click an item to reuse it</p>
        </div>

        <button
          type="button"
          className="clear-history-btn"
          onClick={onClearHistory}
          disabled={history.length === 0 || isClearing}
        >
          {isClearing ? 'Clearing...' : 'Clear'}
        </button>
      </div>

      {history.length === 0 ? (
        <div className="history-empty">
          <div className="history-empty-icon" aria-hidden="true">
            ∑
          </div>
          <p>No calculations yet.</p>
          <span>Your evaluated expressions will appear here.</span>
        </div>
      ) : (
        <ul className="history-list">
          {history.map((item) => (
            <li key={item.id} className="history-item-row">
              <button
                type="button"
                className="history-item"
                onClick={() => onSelectEntry(item)}
                title="Click to load this calculation"
              >
                <div className="history-item-top">
                  <span className="history-expr">{item.expression}</span>
                  <span className="history-mode-tag">{item.angleMode}</span>
                </div>
                <div className="history-res">= {item.formattedResult}</div>
              </button>

              <button
                type="button"
                className="history-delete-btn"
                onClick={() => onDeleteEntry(item.id)}
                disabled={deletingId === item.id || isClearing}
                aria-label={`Delete calculation ${item.expression}`}
                title="Delete this entry"
              >
                {deletingId === item.id ? '…' : '×'}
              </button>
            </li>
          ))}
        </ul>
      )}
    </aside>
  );
}

export default HistoryPanel;
