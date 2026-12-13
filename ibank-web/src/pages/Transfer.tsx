import { useState } from 'react';
import { useLocation } from 'react-router-dom';
import { useMutation, useQuery } from '@tanstack/react-query';
import { errorMessage } from '../api/client';
import type { Beneficiary, Transfer as TransferDto } from '../types';
import { TransferDoneView } from '../components/transfers/TransferDoneView';
import { TransferFormStep } from '../components/transfers/TransferFormStep';
import { TransferOtpStep } from '../components/transfers/TransferOtpStep';
import { useActiveAccounts, useRefreshMoney } from '../hooks';
import { accountsApi, beneficiariesApi } from '../api';
import { transfersApi } from '../api/transfers';

type Step = 'form' | 'otp' | 'done';
type Mode = 'ibank' | 'external';

function isExternalBank(bankName?: string | null) {
  return !!bankName && bankName.toLowerCase() !== 'ibank';
}

export default function Transfer() {
  const location = useLocation();
  const initialBeneficiary = (location.state as { beneficiary?: Beneficiary } | null)
    ?.beneficiary;

  const refresh = useRefreshMoney();
  const { accounts } = useActiveAccounts();
  const { data: beneficiaries } = useQuery<Beneficiary[]>({
    queryKey: ['beneficiaries'],
    queryFn: beneficiariesApi.list,
  });

  const [step, setStep] = useState<Step>('form');
  const [mode, setMode] = useState<Mode>(() =>
    isExternalBank(initialBeneficiary?.bankName) ? 'external' : 'ibank'
  );
  const [fromId, setFromId] = useState<number>(0);
  const [toNumber, setToNumber] = useState(() => initialBeneficiary?.accountNumber ?? '');
  const [bankName, setBankName] = useState(() =>
    isExternalBank(initialBeneficiary?.bankName) ? (initialBeneficiary?.bankName ?? '') : ''
  );
  const [recipientName, setRecipientName] = useState(() => initialBeneficiary?.name ?? '');
  const [amount, setAmount] = useState('');
  const [note, setNote] = useState('');
  const [save, setSave] = useState(false);
  const [transfer, setTransfer] = useState<TransferDto | null>(null);
  const [otp, setOtp] = useState('');
  const [error, setError] = useState('');

  const fillFrom = (b: Beneficiary) => {
    setToNumber(b.accountNumber);
    setRecipientName(b.name);
    const external = isExternalBank(b.bankName);
    setMode(external ? 'external' : 'ibank');
    setBankName(external ? (b.bankName ?? '') : '');
  };

  const from = accounts.find((a) => a.id === fromId) ?? accounts[0];
  const lookupEnabled = mode === 'ibank' && /^\d{6,20}$/.test(toNumber);
  const lookup = useQuery({
    queryKey: ['lookup', toNumber],
    queryFn: () => accountsApi.lookup(toNumber),
    enabled: lookupEnabled,
    retry: false,
  });

  const initiate = useMutation({
    mutationFn: () =>
      transfersApi.initiate({
        fromAccountId: from.id,
        toAccountNumber: toNumber,
        bankName: mode === 'external' ? bankName : undefined,
        recipientName: mode === 'external' ? recipientName : undefined,
        amount: Number(amount),
        note: note || undefined,
        saveBeneficiary: save,
      }),
    onSuccess: (t) => {
      setTransfer(t);
      setOtp('');
      setError('');
      setStep('otp');
    },
    onError: (e) => setError(errorMessage(e)),
  });

  const confirm = useMutation({
    mutationFn: () => transfersApi.confirm(transfer!.id, otp),
    onSuccess: (t) => {
      setTransfer(t);
      setError('');
      setStep('done');
      return Promise.all([refresh(), beneficiariesApi.list()]);
    },
    onError: (e) => setError(errorMessage(e)),
  });

  const resend = useMutation({
    mutationFn: () => transfersApi.resendOtp(transfer!.id),
    onSuccess: (t) => {
      setTransfer(t);
      setError('');
    },
    onError: (e) => setError(errorMessage(e)),
  });

  const cancel = useMutation({
    mutationFn: () => transfersApi.cancel(transfer!.id),
    onSettled: () => {
      setTransfer(null);
      setStep('form');
    },
  });

  function reset() {
    setStep('form');
    setTransfer(null);
    setToNumber('');
    setRecipientName('');
    setBankName('');
    setAmount('');
    setNote('');
    setSave(false);
    setOtp('');
    setError('');
  }

  const formValid =
    !!from &&
    Number(amount) > 0 &&
    /^\d{6,20}$/.test(toNumber) &&
    (mode === 'ibank' ? lookup.isSuccess : !!bankName.trim() && !!recipientName.trim());

  if (step === 'done' && transfer) {
    return <TransferDoneView transfer={transfer} onReset={reset} />;
  }

  if (step === 'otp' && transfer) {
    return (
      <TransferOtpStep
        transfer={transfer}
        otp={otp}
        error={error}
        confirmPending={confirm.isPending}
        resendPending={resend.isPending}
        cancelPending={cancel.isPending}
        onOtpChange={setOtp}
        onConfirm={() => confirm.mutate()}
        onResend={() => resend.mutate()}
        onCancel={() => cancel.mutate()}
      />
    );
  }

  return (
    <TransferFormStep
      beneficiaries={beneficiaries}
      accounts={accounts}
      fromId={fromId}
      from={from}
      mode={mode}
      toNumber={toNumber}
      bankName={bankName}
      recipientName={recipientName}
      amount={amount}
      note={note}
      save={save}
      error={error}
      lookupEnabled={lookupEnabled}
      lookup={lookup}
      formValid={formValid}
      submitting={initiate.isPending}
      onSelectBeneficiary={fillFrom}
      onFromIdChange={setFromId}
      onModeChange={setMode}
      onToNumberChange={setToNumber}
      onBankNameChange={setBankName}
      onRecipientNameChange={setRecipientName}
      onAmountChange={setAmount}
      onNoteChange={setNote}
      onSaveChange={setSave}
      onSubmit={() => {
        setError('');
        initiate.mutate();
      }}
    />
  );
}