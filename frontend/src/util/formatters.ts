export const formatAmount = (amount: number, currency: string) =>
  new Intl.NumberFormat('ja-JP', {
    style: 'currency',
    currency: currency.toUpperCase(),
  }).format(amount);

export const formatDate = (value: string) =>
  new Intl.DateTimeFormat('ja-JP', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  }).format(new Date(value));

export const formatFileSize = (size: number) => {
  if (size < 1024) {
    return `${size} B`;
  }

  if (size < 1024 * 1024) {
    return `${(size / 1024).toFixed(1)} KB`;
  }

  return `${(size / (1024 * 1024)).toFixed(1)} MB`;
};

export const statusVariant = (status: string) => {
  if (status === 'SUCCEEDED') {
    return 'default';
  }

  if (status === 'PENDING') {
    return 'secondary';
  }

  return 'outline';
};
