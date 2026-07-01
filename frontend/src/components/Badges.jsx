export function StatusBadge({ status }) {
  const map = {
    OPEN: 'badge-open',
    IN_PROGRESS: 'badge-in-progress',
    COMPLETED: 'badge-completed',
    CLOSED: 'badge-closed',
  };
  return <span className={`badge ${map[status] || ''}`}>{status?.replace('_', ' ')}</span>;
}

export function PriorityBadge({ priority }) {
  const map = {
    LOW: 'badge-low',
    MEDIUM: 'badge-medium',
    HIGH: 'badge-high',
    URGENT: 'badge-urgent',
  };
  return <span className={`badge ${map[priority] || ''}`}>{priority}</span>;
}
