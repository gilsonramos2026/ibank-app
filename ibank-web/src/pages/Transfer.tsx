import { useState } from 'react';
import { useLocation } from 'react-router-dom';
import { useMutation, useQuery } from '@tanstack/react-query';
import {
  errorMessage,
} from '../api'; // ajuste para '../services/...' se os endpoints estiverem em services
import type { Beneficiary, Transfer as TransferDto } from '../types';
import { useActiveAccounts, useRefreshMoney } from '../hooks/useAccounts';
import {
  TransferDoneStep,
  TransferFormStep,
  TransferOtpStep,
  type Mode,
  type Step,
} from '../components/transfers';
import { biometricErrorMessage, biometricsSupported, getFingerprintAssertion } from '../lib/webauthn';
import { beneficiariesApi, transfersApi } from '../services/transfer';
import { accountsApi } from '../services/account';
import { biometricsApi } from '../services/auth';

export default function Transfer() {
  const location = useLocation();
  const refresh = useRefreshMoney();
  const { accounts } = useActiveAccounts();
  const { data: beneficiaries } = useQuery({
    queryKey: ['beneficiaries'],
    queryFn: beneficiariesApi.list,
  });

  const [step, setStep] = useState<Step>('form');
  const [mode, setMode] = useState<Mode>('ibank');
  const [fromId, setFromId] = useState<number>(0);
  const [toNumber, setToNumber] = useState('');
  const [bankName, setBankName] = useState('');
  const [recipientName, setRecipientName] = useState('');
  const [amount, setAmount] = useState('');
  const [note, setNote] = useState('');
  const [save, setSave] = useState(false);
  const [transfer, setTransfer] = useState<TransferDto | null>(null);
  const [otp, setOtp] = useState('');
  const [error, setError] = useState('');
  const [appliedBeneficiaryKey, setAppliedBeneficiaryKey] = useState<string | null>(null);

  const fillFrom = (b: Beneficiary) => {
    setToNumber(b.accountNumber);
    setRecipientName(b.name);
    const external = !!b.bankName && b.bankName.toLowerCase() !== 'ibank';
    setMode(external ? 'external' : 'ibank');
    setBankName(external ? (b.bankName ?? '') : '');
  };

  const stateBeneficiary = (location.state as { beneficiary?: Beneficiary } | null)?.beneficiary;
  const beneficiaryKey = stateBeneficiary
    ? `${stateBeneficiary.id ?? ''}:${stateBeneficiary.accountNumber}:${stateBeneficiary.bankName ?? ''}:${stateBeneficiary.name}`
    : null;

  if (beneficiaryKey && beneficiaryKey !== appliedBeneficiaryKey && stateBeneficiary) {
    setAppliedBeneficiaryKey(beneficiaryKey);
    fillFrom(stateBeneficiary);
  }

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

  const { data: fingerprints } = useQuery({
    queryKey: ['biometrics'],
    queryFn: biometricsApi.list,
    enabled: step === 'otp' && biometricsSupported(),
  });

  const fingerprint = useMutation({
    mutationFn: async () => {
      const options = await biometricsApi.transferOptions(transfer!.id);
      const assertion = await getFingerprintAssertion(options);
      return biometricsApi.confirmTransfer(transfer!.id, assertion);
    },
    onSuccess: (t) => {
      setTransfer(t);
      setError('');
      setStep('done');
      return Promise.all([refresh(), beneficiariesApi.list()]);
    },
    onError: (e) => setError(biometricErrorMessage(e) ?? errorMessage(e)),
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
    return <TransferDoneStep transfer={transfer} onReset={reset} />;
  }

  if (step === 'otp' && transfer) {
    return (
      <TransferOtpStep
        transfer={transfer}
        otp={otp}
        error={error}
        hasFingerprints={!!fingerprints?.length}
        fingerprintPending={fingerprint.isPending}
        confirmPending={confirm.isPending}
        resendPending={resend.isPending}
        cancelPending={cancel.isPending}
        onOtpChange={setOtp}
        onFingerprintConfirm={() => {
          setError('');
          fingerprint.mutate();
        }}
        onSubmit={(e) => {
          e.preventDefault();
          confirm.mutate();
        }}
        onResend={() => resend.mutate()}
        onCancel={() => cancel.mutate()}
      />
    );
  }

  return (
    <TransferFormStep
      beneficiaries={beneficiaries}
      accounts={accounts}
      fromAccount={from}
      mode={mode}
      toNumber={toNumber}
      bankName={bankName}
      recipientName={recipientName}
      amount={amount}
      note={note}
      save={save}
      error={error}
      submitting={initiate.isPending}
      formValid={formValid}
      lookupEnabled={lookupEnabled}
      lookupError={lookup.isError}
      lookupData={lookup.data}
      onSelectBeneficiary={fillFrom}
      onFromAccountChange={setFromId}
      onModeChange={setMode}
      onToNumberChange={setToNumber}
      onBankNameChange={setBankName}
      onRecipientNameChange={setRecipientName}
      onAmountChange={setAmount}
      onNoteChange={setNote}
      onSaveChange={setSave}
      onSubmit={(e) => {
        e.preventDefault();
        setError('');
        initiate.mutate();
      }}
    />
  );
}