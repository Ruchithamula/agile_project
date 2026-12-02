import { useEffect, useState, useCallback } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { DragDropContext, Droppable, Draggable } from '@hello-pangea/dnd';
import toast from 'react-hot-toast';
import { storiesApi } from '../api/storiesApi';
import { tasksApi } from '../api/tasksApi';
import { projectsApi } from '../api/projectsApi';
import Spinner from '../components/common/Spinner';
import { PriorityBadge } from '../components/common/Badge';
import Avatar from '../components/common/Avatar';
import { formatDate, isOverdue, extractError } from '../utils/helpers';

const COLUMNS = [
  { id: 'TODO',        label: 'To Do',      color: '#94a3b8' },
  { id: 'IN_PROGRESS', label: 'In Progress', color: '#6366f1' },
  { id: 'REVIEW',      label: 'Review',      color: '#f59e0b' },
  { id: 'COMPLETED',   label: 'Completed',   color: '#22c55e' },
];

export default function KanbanBoard() {
  const { projectId } = useParams();
  const navigate = useNavigate();
  const [project, setProject] = useState(null);
  const [taskMap, setTaskMap] = useState({ TODO: [], IN_PROGRESS: [], REVIEW: [], COMPLETED: [] });
  const [loading, setLoading] = useState(true);
  const [storyFilter, setStoryFilter] = useState('');
  const [stories, setStories]         = useState([]);

  const load = useCallback(() => {
    setLoading(true);
    Promise.all([
      projectsApi.getById(projectId),
      storiesApi.getAllByProject(projectId),
    ]).then(async ([pr, sr]) => {
      setProject(pr.data.data);
      const allStories = sr.data.data || [];
      setStories(allStories);

      // Load all tasks for all stories in parallel
      const taskArrays = await Promise.all(
        allStories.map(s => tasksApi.getAllByStory(s.id).then(r => r.data.data || []))
      );
      const allTasks = taskArrays.flat();

      const map = { TODO: [], IN_PROGRESS: [], REVIEW: [], COMPLETED: [] };
      allTasks.forEach(t => { if (map[t.status]) map[t.status].push(t); });
      setTaskMap(map);
    }).catch(() => toast.error('Failed to load board'))
      .finally(() => setLoading(false));
  }, [projectId]);

  useEffect(() => { load(); }, [load]);

  async function onDragEnd(result) {
    const { source, destination, draggableId } = result;
    if (!destination) return;
    if (source.droppableId === destination.droppableId && source.index === destination.index) return;

    const srcCol  = source.droppableId;
    const dstCol  = destination.droppableId;
    const taskId  = Number(draggableId);

    // Optimistic UI update
    const newMap = { ...taskMap };
    const task   = newMap[srcCol].find(t => t.id === taskId);
    if (!task) return;
    newMap[srcCol] = newMap[srcCol].filter(t => t.id !== taskId);
    const updated = { ...task, status: dstCol };
    newMap[dstCol] = [...newMap[dstCol]];
    newMap[dstCol].splice(destination.index, 0, updated);
    setTaskMap(newMap);

    try {
      await tasksApi.updateStatus(taskId, dstCol);
      toast.success(`Task moved to ${COLUMNS.find(c => c.id === dstCol)?.label}`);
    } catch (err) {
      toast.error(extractError(err));
      load(); // revert on failure
    }
  }

  const filteredMap = storyFilter
    ? Object.fromEntries(COLUMNS.map(c => [c.id, taskMap[c.id].filter(t => String(t.storyId) === storyFilter)]))
    : taskMap;

  if (loading) return <Spinner center />;

  return (
    <div>
      <div className="page-header">
        <div>
          <div style={{ fontSize: 13, color: 'var(--gray-400)', marginBottom: 4, cursor: 'pointer' }} onClick={() => navigate(`/projects/${projectId}`)}>← {project?.name}</div>
          <div className="page-header-title">Kanban Board</div>
          <div style={{ fontSize: 13, color: 'var(--gray-500)', marginTop: 2 }}>Drag tasks between columns to update their status.</div>
        </div>
      </div>

      {/* Filter by story */}
      <div className="filter-bar" style={{ marginBottom: 20 }}>
        <select className="filter-select" value={storyFilter} onChange={e => setStoryFilter(e.target.value)}>
          <option value="">All Stories</option>
          {stories.map(s => <option key={s.id} value={s.id}>{s.title}</option>)}
        </select>
        <button className="btn btn-secondary btn-sm" onClick={load}>↻ Refresh</button>
      </div>

      <DragDropContext onDragEnd={onDragEnd}>
        <div className="kanban-board">
          {COLUMNS.map(col => (
            <div key={col.id} className="kanban-column">
              <div className="kanban-column-header">
                <span className="kanban-column-title" style={{ color: col.color }}>{col.label}</span>
                <span className="kanban-column-count">{filteredMap[col.id]?.length || 0}</span>
              </div>
              <Droppable droppableId={col.id}>
                {(provided, snapshot) => (
                  <div
                    ref={provided.innerRef}
                    {...provided.droppableProps}
                    className="kanban-drop-zone"
                    style={{ background: snapshot.isDraggingOver ? '#e0e7ff' : 'transparent', borderRadius: 8, minHeight: 80, transition: 'background .2s' }}
                  >
                    {filteredMap[col.id]?.map((task, index) => (
                      <Draggable key={String(task.id)} draggableId={String(task.id)} index={index}>
                        {(prov, snap) => (
                          <div
                            ref={prov.innerRef}
                            {...prov.draggableProps}
                            {...prov.dragHandleProps}
                            className="kanban-card"
                            style={{ ...prov.draggableProps.style, opacity: snap.isDragging ? .9 : 1 }}
                          >
                            <div className="kanban-card-title">{task.title}</div>
                            {task.storyTitle && (
                              <div style={{ fontSize: 11, color: 'var(--gray-400)', marginBottom: 6 }}>📖 {task.storyTitle}</div>
                            )}
                            <div className="kanban-card-meta">
                              <PriorityBadge priority={task.priority} />
                              {task.assignedUser && <Avatar user={task.assignedUser} size="sm" />}
                            </div>
                            {task.dueDate && (
                              <div style={{ fontSize: 11, marginTop: 6, color: isOverdue(task.dueDate, task.status) ? 'var(--danger)' : 'var(--gray-400)' }}>
                                {isOverdue(task.dueDate, task.status) ? '⚠️ Overdue · ' : '📅 '}{formatDate(task.dueDate)}
                              </div>
                            )}
                          </div>
                        )}
                      </Draggable>
                    ))}
                    {provided.placeholder}
                    {filteredMap[col.id]?.length === 0 && (
                      <div style={{ textAlign: 'center', color: 'var(--gray-300)', fontSize: 13, padding: '24px 0' }}>
                        Drop tasks here
                      </div>
                    )}
                  </div>
                )}
              </Droppable>
            </div>
          ))}
        </div>
      </DragDropContext>
    </div>
  );
}
