import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { savingsApi } from '../services/savings'; // ajuste o caminho se estiver em '../api/endpoints' ou outro service
import { errorMessage } from '../api';
import { Alert, PageHeader, PageLoading, Tabs } from '../components/ui';
import { useRates } from '../hooks/useRates'; // ajuste para '../lib/hooks' se o hook estiver lá
import { FxRatesTable } from '../components/rates/FxRatesTable';
import { InterestRatesTable, type SavingsRate } from '../components/rates/InterestRatesTable';

export default function Rates() {
  const [tab, setTab] = useState<'fx' | 'interest'>('fx');
  const rates = useRates();
  const interest = useQuery<SavingsRate[]>({
    queryKey: ['interest-rates'],
    queryFn: savingsApi.rates,
  });

  const loading = tab === 'fx' ? rates.isLoading : interest.isLoading;
  const err = tab === 'fx' ? rates.error : interest.error;

  return (
    <>
      <PageHeader title="Taxas e juros" subtitle="Cotações de câmbio e rendimento das aplicações." />
      <div className="mb-4">
        <Tabs
          value={tab}
          onChange={setTab}
          tabs={[
            { value: 'fx', label: 'Câmbio' },
            { value: 'interest', label: 'Juros da poupança' },
          ]}
        />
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