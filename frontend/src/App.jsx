import React, { useCallback, useEffect, useState } from 'react';
import Header from './components/Header';
import Display from './components/Display';
import ScientificPad from './components/ScientificPad';
import BasicPad from './components/BasicPad';
import HistoryPanel from './components/HistoryPanel';
import {
  calculateExpression,
  checkHealth,
  clearHistory,
  deleteCalculationById,
  fetchHistory,
  saveCalculation,
} from './services/calculatorApi';

const FUNCTION_PREFIXES = [
  'sin⁻¹(',
  'cos⁻¹(',
  'tan⁻¹(',
  'arcsin(',
  'arccos(',
  'arctan(',
  'sqrt(',
  'cbrt(',
  'sin(',
  'cos(',
  'tan(',
  'log(',
  'exp(',
  'ln(',
  'e^(',
  '√(',
  '∛(',
];

const OPERATORS = new Set(['+', '-', '×', '÷', '*', '/', '^']);

function isOperatorChar(ch) {
  return OPERATORS.has(ch);
}

function wrapForPower(value) {
  if (value.startsWith('-') || /[+\-×÷*/^]/.test(value)) {
    return `(${value})`;
  }
  return value;
}

function toggleSignInExpression(expr) {
  if (!expr) {
    return '-';
  }
  if (expr === '-') {
    return '';
  }

  // Match trailing (-number)
  const wrappedNegMatch = expr.match(/^(.*)\(-(\d+\.?\d*|\.\d+)\)$/);
  if (wrappedNegMatch) {
    return `${wrappedNegMatch[1]}${wrappedNegMatch[2]}`;
  }

  // Match standalone negative number
  const leadingNegMatch = expr.match(/^-(\d+\.?\d*|\.\d+)$/);
  if (leadingNegMatch) {
    return leadingNegMatch[1];
  }

  // Match trailing positive number after an operator or '('
  const trailingAfterOpMatch = expr.match(/^(.*[+\-×÷*/^(])(\d+\.?\d*|\.\d+)$/);
  if (trailingAfterOpMatch) {
    return `${trailingAfterOpMatch[1]}(-${trailingAfterOpMatch[2]})`;
  }

  // Match standalone positive number
  if (/^(\d+\.?\d*|\.\d+)$/.test(expr)) {
    return `-${expr}`;
  }

  // Fallback: wrap entire expression
  if (expr.startsWith('-(') && expr.endsWith(')')) {
    return expr.slice(2, -1);
  }
  return `-(${expr})`;
}

function applyReciprocalToExpression(expr) {
  if (!expr) {
    return '1/(';
  }
  const lastChar = expr.slice(-1);
  if (isOperatorChar(lastChar) || lastChar === '(') {
    return `${expr}1/(`;
  }
  const trailingNumMatch = expr.match(/^(.*?)(\d+\.?\d*|\.\d+)$/);
  if (trailingNumMatch) {
    return `${trailingNumMatch[1]}1/(${trailingNumMatch[2]})`;
  }
  return `1/(${expr})`;
}

function deleteLastToken(expr) {
  if (!expr) {
    return '';
  }
  for (const prefix of FUNCTION_PREFIXES) {
    if (expr.endsWith(prefix)) {
      return expr.slice(0, -prefix.length);
    }
  }
  return expr.slice(0, -1);
}

function hasDecimalInCurrentNumber(expr) {
  const match = expr.match(/(\d*\.?\d*)$/);
  return match ? match[0].includes('.') : false;
}

function App() {
  const [expression, setExpression] = useState('');
  const [previousExpression, setPreviousExpression] = useState('');
  const [result, setResult] = useState('');
  const [angleMode, setAngleMode] = useState('DEG');
  const [justEvaluated, setJustEvaluated] = useState(false);

  const [history, setHistory] = useState([]);
  const [isLoading, setIsLoading] = useState(false);
  const [isClearingHistory, setIsClearingHistory] = useState(false);
  const [deletingId, setDeletingId] = useState(null);
  const [error, setError] = useState(null);
  const [healthStatus, setHealthStatus] = useState('checking');
  const [showHistoryMobile, setShowHistoryMobile] = useState(false);

  const loadInitialData = useCallback(async () => {
    try {
      await checkHealth();
      setHealthStatus('online');
      const items = await fetchHistory();
      setHistory(items);
    } catch {
      setHealthStatus('offline');
    }
  }, []);

  useEffect(() => {
    loadInitialData();
    const intervalId = setInterval(async () => {
      try {
        await checkHealth();
        setHealthStatus('online');
      } catch {
        setHealthStatus('offline');
      }
    }, 30000);
    return () => clearInterval(intervalId);
  }, [loadInitialData]);

  const handleEvaluate = useCallback(async () => {
    const exprToEval = expression.trim() || result;
    if (!exprToEval) {
      return;
    }

    setIsLoading(true);
    setError(null);

    try {
      const response = await calculateExpression(exprToEval, angleMode);
      setHealthStatus('online');
      setPreviousExpression(response.expression);
      setResult(response.formattedResult);
      setExpression(response.formattedResult);
      setJustEvaluated(true);

      const saved = await saveCalculation({
        firstOperand: response.firstOperand ?? null,
        secondOperand: response.secondOperand ?? null,
        operation: response.operation || 'EXPRESSION',
        expression: response.expression,
        result: response.result,
        formattedResult: response.formattedResult,
        angleMode: response.angleMode,
      });

      setHistory((prev) => [saved, ...prev.filter((item) => item.id !== saved.id)]);
    } catch (err) {
      setError(err.message || 'Unable to calculate expression.');
      setJustEvaluated(false);
    } finally {
      setIsLoading(false);
    }
  }, [expression, result, angleMode]);

  const handleClear = useCallback(() => {
    setExpression('');
    setPreviousExpression('');
    setResult('');
    setError(null);
    setJustEvaluated(false);
  }, []);

  const handleDelete = useCallback(() => {
    setError(null);
    if (justEvaluated) {
      setJustEvaluated(false);
    }
    setExpression((prev) => deleteLastToken(prev));
  }, [justEvaluated]);

  const handleButtonClick = useCallback(
    (btn) => {
      setError(null);

      switch (btn.action) {
        case 'clear':
          handleClear();
          return;
        case 'delete':
          handleDelete();
          return;
        case 'equals':
          handleEvaluate();
          return;
        case 'digit':
          if (justEvaluated) {
            setExpression(btn.value);
            setJustEvaluated(false);
          } else {
            setExpression((prev) => prev + btn.value);
          }
          return;
        case 'decimal':
          if (justEvaluated) {
            setExpression('0.');
            setJustEvaluated(false);
            return;
          }
          setExpression((prev) => {
            if (hasDecimalInCurrentNumber(prev)) {
              return prev;
            }
            const last = prev.slice(-1);
            if (!prev || isOperatorChar(last) || last === '(') {
              return `${prev}0.`;
            }
            return `${prev}.`;
          });
          return;
        case 'operator':
          setExpression((prev) => {
            const base = justEvaluated && result ? result : prev;
            if (!base) {
              return btn.value === '-' ? '-' : '';
            }
            const last = base.slice(-1);
            if (isOperatorChar(last)) {
              // Allow unary minus after *, /, ^, or replace previous binary operator
              if (btn.value === '-' && (last === '×' || last === '÷' || last === '*' || last === '/' || last === '^')) {
                return `${base}-`;
              }
              return `${base.slice(0, -1)}${btn.value}`;
            }
            if (last === '(' && btn.value !== '-') {
              return base;
            }
            return `${base}${btn.value}`;
          });
          setJustEvaluated(false);
          return;
        case 'postfix':
          setExpression((prev) => {
            const base = justEvaluated && result ? result : prev;
            if (!base) {
              return '';
            }
            const last = base.slice(-1);
            if (isOperatorChar(last) || last === '(') {
              return base;
            }
            return `${base}${btn.value}`;
          });
          setJustEvaluated(false);
          return;
        case 'square':
        case 'cube': {
          const expSuffix = btn.action === 'square' ? '^2' : '^3';
          setExpression((prev) => {
            if (justEvaluated && result) {
              return `${wrapForPower(result)}${expSuffix}`;
            }
            if (!prev) {
              return '';
            }
            const last = prev.slice(-1);
            if (isOperatorChar(last) || last === '(') {
              return prev;
            }
            return `${prev}${expSuffix}`;
          });
          setJustEvaluated(false);
          return;
        }
        case 'func':
        case 'exp':
        case 'constant':
          if (justEvaluated) {
            setExpression(btn.value);
            setJustEvaluated(false);
          } else {
            setExpression((prev) => prev + btn.value);
          }
          return;
        case 'paren':
          if (justEvaluated && btn.value === '(') {
            setExpression('(');
            setJustEvaluated(false);
          } else {
            setExpression((prev) => prev + btn.value);
            setJustEvaluated(false);
          }
          return;
        case 'negate':
          setExpression((prev) => {
            const base = justEvaluated && result ? result : prev;
            return toggleSignInExpression(base);
          });
          setJustEvaluated(false);
          return;
        case 'reciprocal':
          setExpression((prev) => {
            if (justEvaluated && result) {
              return `1/(${result})`;
            }
            return applyReciprocalToExpression(prev);
          });
          setJustEvaluated(false);
          return;
        default:
          return;
      }
    },
    [handleClear, handleDelete, handleEvaluate, justEvaluated, result]
  );

  const handleDeleteHistoryEntry = async (id) => {
    setDeletingId(id);
    setError(null);
    try {
      await deleteCalculationById(id);
      setHistory((prev) => prev.filter((item) => item.id !== id));
    } catch (err) {
      setError(err.message || 'Failed to delete calculation entry.');
    } finally {
      setDeletingId(null);
    }
  };

  const handleClearHistory = async () => {
    setIsClearingHistory(true);
    setError(null);
    try {
      await clearHistory();
      setHistory([]);
    } catch (err) {
      setError(err.message || 'Failed to clear history.');
    } finally {
      setIsClearingHistory(false);
    }
  };

  const handleSelectHistory = (entry) => {
    setError(null);
    setExpression(entry.expression);
    setPreviousExpression(entry.expression);
    setResult(entry.formattedResult);
    setAngleMode(entry.angleMode || 'DEG');
    setJustEvaluated(false);
    setShowHistoryMobile(false);
  };

  // Global keyboard support
  useEffect(() => {
    const onKeyDown = (event) => {
      if (event.ctrlKey || event.metaKey || event.altKey) {
        return;
      }
      const tag = event.target?.tagName;
      if (tag === 'INPUT' || tag === 'TEXTAREA') {
        return;
      }

      const { key } = event;

      if (key >= '0' && key <= '9') {
        event.preventDefault();
        handleButtonClick({ action: 'digit', value: key });
      } else if (key === '.') {
        event.preventDefault();
        handleButtonClick({ action: 'decimal', value: '.' });
      } else if (key === '+') {
        event.preventDefault();
        handleButtonClick({ action: 'operator', value: '+' });
      } else if (key === '-') {
        event.preventDefault();
        handleButtonClick({ action: 'operator', value: '-' });
      } else if (key === '*') {
        event.preventDefault();
        handleButtonClick({ action: 'operator', value: '×' });
      } else if (key === '/') {
        event.preventDefault();
        handleButtonClick({ action: 'operator', value: '÷' });
      } else if (key === '^') {
        event.preventDefault();
        handleButtonClick({ action: 'operator', value: '^' });
      } else if (key === '%') {
        event.preventDefault();
        handleButtonClick({ action: 'postfix', value: '%' });
      } else if (key === '!') {
        event.preventDefault();
        handleButtonClick({ action: 'postfix', value: '!' });
      } else if (key === '(' || key === ')') {
        event.preventDefault();
        handleButtonClick({ action: 'paren', value: key });
      } else if (key === 'Enter' || key === '=') {
        event.preventDefault();
        handleEvaluate();
      } else if (key === 'Backspace') {
        event.preventDefault();
        handleDelete();
      } else if (key === 'Escape' || key === 'Delete') {
        event.preventDefault();
        handleClear();
      } else if (/^[a-zA-Z]$/.test(key)) {
        event.preventDefault();
        setError(null);
        if (justEvaluated) {
          setExpression(key);
          setJustEvaluated(false);
        } else {
          setExpression((prev) => prev + key);
        }
      }
    };

    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [handleButtonClick, handleClear, handleDelete, handleEvaluate, justEvaluated]);

  return (
    <div className="app-shell">
      <div className="app-container">
        <Header
          healthStatus={healthStatus}
          historyCount={history.length}
          showHistoryMobile={showHistoryMobile}
          onToggleHistoryMobile={() => setShowHistoryMobile((prev) => !prev)}
        />

        <main className="calculator-layout">
          <div className="calculator-card">
            <Display
              expression={expression}
              previousExpression={previousExpression}
              result={result}
              angleMode={angleMode}
              onToggleAngleMode={setAngleMode}
              isLoading={isLoading}
              error={error}
            />

            <div className="keypads-wrapper">
              <ScientificPad onButtonClick={handleButtonClick} disabled={isLoading} />
              <BasicPad onButtonClick={handleButtonClick} disabled={isLoading} />
            </div>

            <div className="keyboard-hint-bar">
              <span>Keyboard: 0–9, + - * / ^ % ! ( )</span>
              <span>Enter = Calculate · Backspace = Delete · Esc = Clear</span>
            </div>
          </div>

          <HistoryPanel
            history={history}
            isClearing={isClearingHistory}
            deletingId={deletingId}
            onSelectEntry={handleSelectHistory}
            onDeleteEntry={handleDeleteHistoryEntry}
            onClearHistory={handleClearHistory}
            isVisibleMobile={showHistoryMobile}
          />
        </main>
      </div>
    </div>
  );
}

export default App;
