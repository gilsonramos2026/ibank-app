import { useState } from 'react';
import { PageHeader, Tabs } from '../components/ui';
import { ReportView, StatementView } from '../components/history';

export default function History() {
  const [tab, setTab] = useState<'statement' | 'report'>('statement');

  return (
    <>
      <PageHeader
        title="Extrato e relatório"
        subtitle="Acompanhe tudo que entra e sai das suas contas."
      />
      <div className="mb-5">
        <Tabs
          value={tab}
          onChange={setTab}
          tabs={[
            { value: 'statement', label: 'Extrato' },
            { value: 'report', label: 'Relatório' },
          ]}
        />
      </div>
      {tab === 'statement' ? <StatementView /> : <ReportView />}
    </>
  );
}