import { priorityBadge, taskStatusBadge, storyStatusBadge, projectStatusBadge, formatStatus } from '../../utils/helpers';

export function PriorityBadge({ priority }) {
  return <span className={`badge ${priorityBadge(priority)}`}>{formatStatus(priority)}</span>;
}

export function TaskStatusBadge({ status }) {
  return <span className={`badge ${taskStatusBadge(status)}`}>{formatStatus(status)}</span>;
}

export function StoryStatusBadge({ status }) {
  return <span className={`badge ${storyStatusBadge(status)}`}>{formatStatus(status)}</span>;
}

export function ProjectStatusBadge({ status }) {
  return <span className={`badge ${projectStatusBadge(status)}`}>{formatStatus(status)}</span>;
}
