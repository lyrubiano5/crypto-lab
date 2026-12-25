const CURRENCY_API_VALUES = {
  Bitcoin: 'BTC',
};

export function getApiCurrency(currency) {
  const apiCurrency = CURRENCY_API_VALUES[currency];

  if (!apiCurrency) {
    throw new Error(`Unsupported currency: ${currency}`);
  }

  return apiCurrency;
}

export function buildLevelsUrl(currency, day) {
  const params = new URLSearchParams({
    currency: getApiCurrency(currency),
    day,
  });

  return `/levels?${params.toString()}`;
}

export async function fetchLevels(currency, day) {
  const response = await fetch(buildLevelsUrl(currency, day));

  if (!response.ok) {
    const error = await response.json();
    throw new Error(error.detail);
  }

  return response.json();
}
