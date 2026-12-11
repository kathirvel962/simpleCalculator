import React, { useEffect, useRef } from 'react';

function Display({
  expression,
  previousExpression,
  result,
  angleMode,
  onToggleAngleMode,
  isLoading,
  error,
}) {
  const expressionRef = useRef(null);

  useEffect(() => {
    if (expressionRef.current) {
      expressionRef.current.scrollLeft = expressionRef.current.scrollWidth;
    }
  }, [expression]);

  return (
    <section className="display-card" aria-label="Calculator display">
      <div className="display-top-bar">
        <div className="angle-toggle" role="group" aria-label="Angle mode">
          <button
            type="button"
            className={`angle-btn ${angleMode === 'DEG' ? 'active' : ''}`}
            onClick={() => onToggleAngleMode('DEG')}
            aria-pressed={angleMode === 'DEG'}
          >
            DEG
          </button>
          <button
            type="button"
            className={`angle-btn ${angleMode === 'RAD' ? 'active' : ''}`}
            onClick={() => onToggleAngleMode('RAD')}
            aria-pressed={angleMode === 'RAD'}
          >
            RAD
          </button>
        </div>

        <div className="display-status">
          {isLoading && <span className="loading-pill">Calculating...</span>}
          <span className="mode-hint">{angleMode === 'DEG' ? 'Degrees' : 'Radians'}</span>
        </div>
      </div>

      <div className="previous-expression" title={previousExpression || ''}>
        {previousExpression ? `${previousExpression} =` : '\u00A0'}
      </div>

      <div
        ref={expressionRef}
        className="current-expression"
        data-testid="expression-display"
        aria-live="polite"
      >
        {expression || '0'}
      </div>

      <div className="result-row">
        {error ? (
          <div className="error-banner" role="alert">
            <span className="error-badge">Error</span>
            <span>{error}</span>
          </div>
        ) : (
          <div className="result-value" data-testid="result-display">
            {result !== '' ? `= ${result}` : '\u00A0'}
          </div>
        )}
      </div>
    </section>
  );
}

export default Display;
