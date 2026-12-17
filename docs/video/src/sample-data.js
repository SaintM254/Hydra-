// Fictional, deterministic data for repeatable product animation renders.
// Change these values to match the story you want to tell.
export const profile = {
  name: 'Hydra+ Member',
  goalMl: 2800,
  startMl: 1200,
  addMl: 350,
  drink: 'Water',
};

// 30 days, oldest first. The last entry matches the opening Home screen.
export const monthTotalsMl = [
  2850, 2500, 2800, 3100, 2000, 2900, 2750, 2400, 3200, 2800,
  2250, 2800, 3000, 1750, 2850, 2650, 2100, 3100, 2800, 2300,
  2950, 2800, 1900, 3000, 2100, 2800, 3050, 2500, 2800, 1200,
];

export const beverages = [
  {name: 'Water', factor: 100}, {name: 'Tea', factor: 95},
  {name: 'Coffee', factor: 80}, {name: 'Milk', factor: 110},
  {name: 'Sports Drink', factor: 105}, {name: 'Juice', factor: 90},
];

export const containers = [
  {name: 'Glass', ml: 250}, {name: 'Bottle', ml: 350},
  {name: 'Flask', ml: 500}, {name: 'Large Bottle', ml: 750},
];

export const formatMl = (amount) => `${Math.round(amount).toLocaleString('en-US')}ml`;
export const percent = (amount, goal) => Math.round((amount / goal) * 100);
