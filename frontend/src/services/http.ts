export const extractData = <T>(promise: Promise<{ data: T }>) => promise.then((r) => r.data);

export function cleanParams<T extends object>(filters: T): Record<string, string | number> {
  const params: Record<string, string | number> = {};
  Object.entries(filters).forEach(([key, value]) => {
    if (value !== undefined && value !== '' && value !== null) {
      params[key] = value as string | number;
    }
  });
  return params;
}