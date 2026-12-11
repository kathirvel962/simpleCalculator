import React from 'react';

const SCIENTIFIC_BUTTONS = [
  { label: 'sin', action: 'func', value: 'sin(', title: 'Sine' },
  { label: 'cos', action: 'func', value: 'cos(', title: 'Cosine' },
  { label: 'tan', action: 'func', value: 'tan(', title: 'Tangent' },
  { label: 'log', action: 'func', value: 'log(', title: 'Logarithm base 10' },
  { label: 'ln', action: 'func', value: 'ln(', title: 'Natural logarithm' },

  { label: 'sin⁻¹', action: 'func', value: 'sin⁻¹(', title: 'Inverse sine' },
  { label: 'cos⁻¹', action: 'func', value: 'cos⁻¹(', title: 'Inverse cosine' },
  { label: 'tan⁻¹', action: 'func', value: 'tan⁻¹(', title: 'Inverse tangent' },
  { label: '√', action: 'func', value: '√(', title: 'Square root' },
  { label: '∛', action: 'func', value: '∛(', title: 'Cube root' },

  { label: 'x²', action: 'square', title: 'Square' },
  { label: 'x³', action: 'cube', title: 'Cube' },
  { label: 'xʸ', action: 'operator', value: '^', title: 'Power' },
  { label: 'eˣ', action: 'exp', value: 'e^(', title: 'Exponential' },
  { label: '1/x', action: 'reciprocal', title: 'Reciprocal' },

  { label: 'n!', action: 'postfix', value: '!', title: 'Factorial' },
  { label: 'π', action: 'constant', value: 'π', title: 'Pi constant' },
  { label: 'e', action: 'constant', value: 'e', title: "Euler's number" },
  { label: '(', action: 'paren', value: '(', title: 'Open parenthesis' },
  { label: ')', action: 'paren', value: ')', title: 'Close parenthesis' },
];

function ScientificPad({ onButtonClick, disabled }) {
  return (
    <div className="keypad-section scientific-section" aria-label="Scientific functions">
      <div className="section-label">Scientific</div>
      <div className="scientific-grid">
        {SCIENTIFIC_BUTTONS.map((btn) => (
          <button
            key={btn.label}
            type="button"
            className={`calc-btn btn-scientific ${
              btn.action === 'constant' ? 'btn-constant' : ''
            }`}
            title={btn.title}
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

export default ScientificPad;
