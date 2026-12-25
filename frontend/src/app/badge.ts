const tones: Record<string, string> = {
  DRAFT: 'info',
  COMPLETED: 'good',
  CANCELLED: 'muted',
  ACTIVE: 'good',
  INACTIVE: 'muted',
  CASH: 'info',
  CARD: 'progress'
};

export function badgeTone(code: string): string {
  return tones[code] ?? 'muted';
}
