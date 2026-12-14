import { useState } from 'react';
import { ReportTab } from '../components/history/ReportTab';
import { StatementTab } from '../components/history/StatementTab';
import { PageHeader, Tabs } from '../components/ui';

type HistoryTabKey = 'statement' | 'report';

export default function History() {
  const [tab, setTab] = useState<HistoryTabKey>('statement');

  return (
    <div className="space-y-6">
      <PageHeader title="Histórico e relatórios" />

      <Tabs
        value={tab}
        onChange={(v: string) => setTab(v as HistoryTabKey)}
        tabs={[
          { value: 'statement', label: 'Extrato' },
          { value: 'report', label: 'Relatório' },
        ]}
      />

      {tab === 'statement' ? <StatementTab /> : <ReportTab />}
    </div>
  );
}