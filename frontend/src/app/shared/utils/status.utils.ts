export function getStatusClass(status: string | null | undefined): string {
  switch (status) {
    case 'Active':
    case 'Settled':
      return 'label-success';
    case 'Pending':
    case 'InReview':
      return 'label-warning';
    case 'Open':
      return 'label-info';
    case 'Cancelled':
    case 'Denied':
      return 'label-danger';
    case 'Expired':
      return 'label-default';
    default:
      return 'label-default';
  }
}

export function getCoverageIcon(type: string | null | undefined): string {
  const icons: Record<string, string> = {
    Auto: 'fa-car',
    Home: 'fa-home',
    Life: 'fa-heart',
    Commercial: 'fa-building',
  };
  return (type && icons[type]) || 'fa-file-text-o';
}

export function getClaimStatusIcon(status: string | null | undefined): string {
  const icons: Record<string, string> = {
    Open: 'fa-folder-open-o',
    InReview: 'fa-clock-o',
    Settled: 'fa-check-circle',
    Denied: 'fa-times-circle',
  };
  return (status && icons[status]) || 'fa-question-circle';
}

export function getClaimStatusDisplayName(status: string | null | undefined): string {
  const names: Record<string, string> = {
    Open: 'Open',
    InReview: 'In Review',
    Settled: 'Settled',
    Denied: 'Denied',
  };
  return (status && names[status]) || status || '';
}
