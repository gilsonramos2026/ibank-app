import { useMemo, useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { LocateFixed, MapPin } from 'lucide-react';
import type { BranchType } from '../types';
import { branchesApi } from '../services/dashboard';
import { Alert, Button, EmptyState, PageHeader, PageLoading } from '../components/ui';
import { BranchCard, BranchesFilters } from '../components/branches';
import { errorMessage } from '../api';
import { distanceKm } from '../lib/format';

export default function Branches() {
  const [q, setQ] = useState('');
  const [type, setType] = useState<BranchType | ''>('');
  const [pos, setPos] = useState<{ lat: number; lng: number } | null>(null);
  const [geoError, setGeoError] = useState('');

  const { data, isLoading, error } = useQuery({
    queryKey: ['branches', q, type],
    queryFn: () => branchesApi.search({ q, type }),
    placeholderData: (prev) => prev,
  });

  // ordena por distancia quando o usuario permite a localizacao
  const list = useMemo(() => {
    const items = (data ?? []).map((b) => ({ ...b, km: pos ? distanceKm(pos.lat, pos.lng, b.latitude, b.longitude) : null }));
    return pos ? items.sort((a, b) => (a.km ?? 0) - (b.km ?? 0)) : items;
  }, [data, pos]);

  function locate() {
    setGeoError('');
    if (!navigator.geolocation) return setGeoError('Seu navegador não suporta geolocalização.');
    navigator.geolocation.getCurrentPosition(
      (p) => setPos({ lat: p.coords.latitude, lng: p.coords.longitude }),
      () => setGeoError('Não foi possível obter sua localização.'),
    );
  }

  return (
    <>
      <PageHeader
        title="Agências e caixas"
        subtitle="Encontre o ponto de atendimento mais próximo."
        action={
          <Button variant="secondary" onClick={locate}>
            <LocateFixed className="size-4" /> Perto de mim
          </Button>
        }
      />
      <BranchesFilters query={q} type={type} onQueryChange={setQ} onTypeChange={setType} />
      {geoError && (
        <Alert kind="error" className="mb-4">
          {geoError}
        </Alert>
      )}
      {isLoading ? (
        <PageLoading />
      ) : error ? (
        <Alert kind="error">{errorMessage(error)}</Alert>
      ) : !list.length ? (
        <EmptyState icon={<MapPin />} title="Nada encontrado" text="Tente outra busca." />
      ) : (
        <div className="grid gap-3 sm:grid-cols-2">
          {list.map((b) => (
            <BranchCard key={b.id} branch={b} />
          ))}
        </div>
      )}
    </>
  );
}