import React from 'react';

const BASIC_BUTTONS = [
  { label: 'AC', action: 'clear', variant: 'danger', title: 'Clear all (Esc)' },
  { label: 'DEL', action: 'delete', variant: 'warning', title: 'Delete last (Backspace)' },
  { label: '+/-', action: 'negate', variant: 'utility', title: 'Toggle sign' },
  { label: '%', action: 'postfix', value: '%', variant: 'utility', title: 'Percentage' },

  { label: '7', action: 'digit', value: '7', variant: 'digit' },
  { label: '8', action: 'digit', value: '8', variant: 'digit' },
  { label: '9', action: 'digit', value: '9', variant: 'digit' },
  { label: '÷', action: 'operator', value: '÷', variant: 'operator', title: 'Divide (/)' },

  { label: '4', action: 'digit', value: '4', variant: 'digit' },
  { label: '5', action: 'digit', value: '5', variant: 'digit' },
  { label: '6', action: 'digit', value: '6', variant: 'digit' },
  { label: '×', action: 'operator', value: '×', variant: 'operator', title: 'Multiply (*)' },

  { label: '1', action: 'digit', value: '1', variant: 'digit' },
  { label: '2', action: 'digit', value: '2', variant: 'digit' },
  { label: '3', action: 'digit', value: '3', variant: 'digit' },
  { label: '−', action: 'operator', value: '-', variant: 'operator', title: 'Subtract (-)' },

  { label: '0', action: 'digit', value: '0', variant: 'digit' },
  { label: '.', action: 'decimal', value: '.', variant: 'digit' },
  { label: '=', action: 'equals', variant: 'equals', title: 'Calculate (Enter)' },
  { label: '+', action: 'operator', value: '+', variant: 'operator', title: 'Add (+)' },
];

function BasicPad({ onButtonClick, disabled }) {
  return (
    <div className="keypad-section basic-section" aria-label="Basic calculator keys">
      <div className="section-label">Basic</div>
      <div className="basic-grid">
        {BASIC_BUTTONS.map((btn) => (
          <button
            key={btn.label}
            type="button"
            className={`calc-btn btn-${btn.variant}`}
            title={btn.title || btn.label}
            disabled={disabled}
            onClick={() => onButtonClick(btn)}
          >
            {btn.label}
          </button>
        ))}
      </div>
    </div>
  );
}

export default BasicPad;
