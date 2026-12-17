import { Search } from "lucide-react";
import { Input, Tabs } from "../ui";
import type { BranchType } from "../../types";

interface BranchesFiltersProps {
  query: string;
  type: BranchType | "";
  onQueryChange: (value: string) => void;
  onTypeChange: (value: BranchType | "") => void;
}

export function BranchesFilters({
  query,
  type,
  onQueryChange,
  onTypeChange,
}: BranchesFiltersProps) {
  return (
    <div className="mb-4 flex flex-wrap items-center gap-3">
      <div className="relative min-w-60 flex-1">
        <Search
          className="pointer-events-none absolute left-3.5 top-3.5 size-4 text-slate-400"
          aria-hidden
        />
        <Input
          aria-label="Buscar"
          placeholder="Buscar por nome, rua ou cidade"
          value={query}
          onChange={(e) => onQueryChange(e.target.value)}
          className="[&_input]:pl-10"
        />
      </div>
      <Tabs<BranchType | "">
        value={type}
        onChange={onTypeChange}
        tabs={[
          { value: "", label: "Todos" },
          { value: "BRANCH", label: "Agências" },
          { value: "ATM", label: "Caixas" },
        ]}
      />
    </div>
  );
}
