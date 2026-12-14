import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { errorMessage } from '../api/client';
import { savingsApi } from '../api/savingsApi';
import type { InterestRate } from '../types/savingsStatus';
import { FxRatesTable } from '../components/rates/FxRatesTable';
import { InterestRatesTable } from '../components/rates/InterestRatesTable';
import { Alert, PageHeader, PageLoading, Tabs } from '../components/ui';
import { useRates } from '../hooks';

const RATE_TABS = [
  { value: 'fx' as const, label: 'Câmbio' },
  { value: 'interest' as const, label: 'Juros da poupança' },
];

export default function Rates() {
  const [tab, setTab] = useState<'fx' | 'interest'>('fx');
  const rates = useRates();
  const interest = useQuery<InterestRate[]>({
    queryKey: ['interest-rates'],
    queryFn: savingsApi.rates,
  });

  const loading = tab === 'fx' ? rates.isLoading : interest.isLoading;
  const err = tab === 'fx' ? rates.error : interest.error;

  return (
    <>
      <PageHeader
        title="Taxas e juros"
        subtitle="Cotações de câmbio e rendimento das aplicações."
      />
      <div className="mb-4">
        <Tabs value={tab} onChange={setTab} tabs={RATE_TABS} />
      </div>
      {loading ? (
        <PageLoading />
      ) : err ? (
        <Alert kind="error">{errorMessage(err)}</Alert>
      ) : tab === 'fx' ? (
        <FxRatesTable rates={rates.data} />
      ) : (
        <InterestRatesTable rates={interest.data} />
      )}
    </>
  );
}