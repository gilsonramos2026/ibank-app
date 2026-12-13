export const termLabel = (months: number) =>
  months === 1
    ? '1 mês'
    : months % 12 === 0
      ? `${months / 12} ${months === 12 ? 'ano' : 'anos'}`
      : `${months} meses`;