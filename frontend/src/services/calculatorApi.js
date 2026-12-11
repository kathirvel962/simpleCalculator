import axios from 'axios';

const rawBaseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';
const normalizedBaseUrl = rawBaseUrl.replace(/\/+$/, '');

const calculatorClient = axios.create({
  baseURL: `${normalizedBaseUrl}/api/calculator`,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  },
});

const calculationsClient = axios.create({
  baseURL: `${normalizedBaseUrl}/api/calculations`,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  },
});

function extractErrorMessage(error, fallback) {
  if (error.response?.data?.message) {
    return error.response.data.message;
  }
  if (error.code === 'ECONNABORTED') {
    return 'Request timed out. Please try again.';
  }
  if (!error.response) {
    return 'Unable to reach calculator backend. Check that the server is running.';
  }
  return fallback;
}

export async function calculateExpression(expression, angleMode) {
  try {
    const response = await calculatorClient.post('/calculate', {
      expression,
      angleMode,
      saveToHistory: false,
    });
    return response.data;
  } catch (error) {
    throw new Error(extractErrorMessage(error, 'Calculation failed.'));
  }
}

export async function saveCalculation(calculationPayload) {
  try {
    const response = await calculationsClient.post('', calculationPayload);
    return response.data;
  } catch (error) {
    throw new Error(extractErrorMessage(error, 'Failed to save calculation to database.'));
  }
}

export async function fetchHistory() {
  try {
    const response = await calculationsClient.get('');
    return response.data;
  } catch (error) {
    throw new Error(extractErrorMessage(error, 'Failed to load calculation history.'));
  }
}

export async function fetchCalculationById(id) {
  try {
    const response = await calculationsClient.get(`/${id}`);
    return response.data;
  } catch (error) {
    throw new Error(extractErrorMessage(error, 'Failed to load calculation record.'));
  }
}

export async function deleteCalculationById(id) {
  try {
    const response = await calculationsClient.delete(`/${id}`);
    return response.data;
  } catch (error) {
    throw new Error(extractErrorMessage(error, 'Failed to delete calculation entry.'));
  }
}

export async function clearHistory() {
  try {
    const response = await calculationsClient.delete('');
    return response.data;
  } catch (error) {
    throw new Error(extractErrorMessage(error, 'Failed to clear calculation history.'));
  }
}

export async function checkHealth() {
  try {
    const response = await calculatorClient.get('/health');
    return response.data;
  } catch (error) {
    throw new Error(extractErrorMessage(error, 'Backend is unreachable.'));
  }
}
