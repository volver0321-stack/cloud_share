export const extractArrayData = <T>(
  data: unknown,
  fallbackKeys: string[] = [],
): T[] => {
  if (Array.isArray(data)) {
    return data as T[];
  }

  if (data && typeof data === 'object') {
    for (const key of fallbackKeys) {
      const value = (data as Record<string, unknown>)[key];
      if (Array.isArray(value)) {
        return value as T[];
      }
    }
  }

  return [];
};
