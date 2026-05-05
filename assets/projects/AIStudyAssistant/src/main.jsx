import React, { useEffect, useMemo, useState } from 'react';
import { createRoot } from 'react-dom/client';
import './styles.css';

const navItems = [
  { id: 'dashboard', label: 'Dashboard', icon: 'H' },
  { id: 'assistant', label: 'AI Assistant', icon: '?' },
  { id: 'summarizer', label: 'Summarizer', icon: 'N' },
  { id: 'quiz', label: 'Quiz Generator', icon: 'Q' },
  { id: 'planner', label: 'Planner', icon: 'T' },
  { id: 'progress', label: 'Progress', icon: 'P' },
  { id: 'settings', label: 'Settings', icon: 'S' },
];

const sampleTasks = [
  { id: crypto.randomUUID(), title: 'Review Java OOP notes', deadline: '2026-05-10', complete: false },
  { id: crypto.randomUUID(), title: 'Prepare database quiz flashcards', deadline: '2026-05-12', complete: true },
];

function load(key, fallback) {
  try {
    const saved = localStorage.getItem(key);
    return saved ? JSON.parse(saved) : fallback;
  } catch {
    return fallback;
  }
}

function save(key, value) {
  localStorage.setItem(key, JSON.stringify(value));
}

function keywordsFrom(text) {
  const stopWords = new Set(['the', 'and', 'for', 'with', 'that', 'this', 'from', 'what', 'how', 'why', 'are', 'you', 'into', 'about', 'explain']);
  return text
    .toLowerCase()
    .replace(/[^a-z0-9\s]/g, ' ')
    .split(/\s+/)
    .filter((word) => word.length > 3 && !stopWords.has(word));
}

function topicName(word) {
  const map = {
    java: 'Java Programming',
    inheritance: 'Java OOP',
    polymorphism: 'Java OOP',
    database: 'Database Systems',
    sql: 'SQL Practice',
    algorithm: 'Algorithms',
    calculus: 'Calculus',
    network: 'Computer Networks',
    machine: 'Machine Learning',
  };
  return map[word] || word.charAt(0).toUpperCase() + word.slice(1);
}

function localAnswer(question) {
  const topics = keywordsFrom(question).slice(0, 3).map(topicName);
  const mainTopic = topics[0] || 'the topic';

  return `Here is a focused study answer about ${mainTopic}:

1. Start with the core definition, then connect it to a real example.
2. Identify the main rule or process involved.
3. Practice by explaining it in your own words and solving one short exercise.

For your question, the important ideas to revise are: ${topics.join(', ') || 'key concepts, examples, and common exam questions'}.

Recommendation: create a two-minute summary card for ${mainTopic}, then test yourself without looking at the notes.`;
}

function localSummary(text) {
  const sentences = text.match(/[^.!?]+[.!?]+/g) || [text];
  const short = sentences.slice(0, 3).map((sentence) => sentence.trim());
  const terms = [...new Set(keywordsFrom(text).slice(0, 6).map(topicName))];

  return `Short summary:
${short.map((sentence) => `- ${sentence}`).join('\n')}

Key terms: ${terms.join(', ') || 'No key terms detected'}.

Study tip: turn each key term into one flashcard question.`;
}

async function requestAi(mode, input) {
  const response = await fetch('/api/ai', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ mode, input }),
  });

  const data = await response.json().catch(() => ({}));

  if (!response.ok) {
    throw new Error(data.error || 'AI API is not available. Start the backend server and add your API key.');
  }

  return data.text;
}

function App() {
  const [activePage, setActivePage] = useState('dashboard');
  const [theme, setTheme] = useState(() => load('study-theme', 'light'));
  const [questions, setQuestions] = useState(() => load('study-questions', []));
  const [notes, setNotes] = useState(() => load('study-notes', []));
  const [tasks, setTasks] = useState(() => load('study-tasks', sampleTasks));
  const [quizzes, setQuizzes] = useState(() => load('study-quizzes', []));

  useEffect(() => save('study-theme', theme), [theme]);
  useEffect(() => save('study-questions', questions), [questions]);
  useEffect(() => save('study-notes', notes), [notes]);
  useEffect(() => save('study-tasks', tasks), [tasks]);
  useEffect(() => save('study-quizzes', quizzes), [quizzes]);

  const topicStats = useMemo(() => {
    const counts = {};
    questions.forEach((item) => {
      keywordsFrom(item.question).forEach((word) => {
        const topic = topicName(word);
        counts[topic] = (counts[topic] || 0) + 1;
      });
    });
    return Object.entries(counts)
      .sort((a, b) => b[1] - a[1])
      .slice(0, 5);
  }, [questions]);

  const completedCount = tasks.filter((task) => task.complete).length;

  return (
    <div className={`app ${theme}`}>
      <aside className="sidebar">
        <div className="brand">
          <span className="brand-mark">AI</span>
          <div>
            <strong>Study Assistant</strong>
            <small>Smart learning workspace</small>
          </div>
        </div>

        <nav className="nav-list" aria-label="Main navigation">
          {navItems.map((item) => (
            <button
              key={item.id}
              className={activePage === item.id ? 'active' : ''}
              onClick={() => setActivePage(item.id)}
              type="button"
            >
              <span>{item.icon}</span>
              {item.label}
            </button>
          ))}
        </nav>
      </aside>

      <main className="main">
        <header className="topbar">
          <div>
            <p className="eyebrow">University ready</p>
            <h1>{navItems.find((item) => item.id === activePage)?.label}</h1>
          </div>
          <button className="theme-button" type="button" onClick={() => setTheme(theme === 'light' ? 'dark' : 'light')}>
            {theme === 'light' ? 'Dark' : 'Light'} mode
          </button>
        </header>

        {activePage === 'dashboard' && (
          <Dashboard
            totalTasks={tasks.length}
            completedCount={completedCount}
            notesCount={notes.length}
            questions={questions}
            quizzes={quizzes}
            topicStats={topicStats}
          />
        )}
        {activePage === 'assistant' && <Assistant questions={questions} setQuestions={setQuestions} topicStats={topicStats} />}
        {activePage === 'summarizer' && <Summarizer notes={notes} setNotes={setNotes} />}
        {activePage === 'quiz' && <QuizGenerator quizzes={quizzes} setQuizzes={setQuizzes} notes={notes} />}
        {activePage === 'planner' && <Planner tasks={tasks} setTasks={setTasks} />}
        {activePage === 'progress' && (
          <Progress tasks={tasks} questions={questions} notes={notes} quizzes={quizzes} topicStats={topicStats} />
        )}
        {activePage === 'settings' && (
          <Settings
            theme={theme}
            setTheme={setTheme}
            setQuestions={setQuestions}
            setNotes={setNotes}
            setTasks={setTasks}
            setQuizzes={setQuizzes}
          />
        )}
      </main>
    </div>
  );
}

function Dashboard({ totalTasks, completedCount, notesCount, questions, quizzes, topicStats }) {
  const recommendation = topicStats[0]?.[0] ? `Revise ${topicStats[0][0]} this week.` : 'Ask a question to unlock topic recommendations.';
  const progress = totalTasks ? Math.round((completedCount / totalTasks) * 100) : 0;

  return (
    <section className="grid dashboard-grid">
      <StatCard label="Total tasks" value={totalTasks} />
      <StatCard label="Completed" value={completedCount} />
      <StatCard label="Saved notes" value={notesCount} />
      <StatCard label="Saved questions" value={questions.length} />
      <StatCard label="Generated quizzes" value={quizzes.length} />

      <article className="panel wide">
        <div className="panel-heading">
          <h2>Smart Recommendations</h2>
        </div>
        <p className="recommendation">{recommendation}</p>
        <div className="progress-meter" aria-label={`Task progress ${progress}%`}>
          <span style={{ width: `${progress}%` }} />
        </div>
        <p className="muted">{progress}% of study tasks completed.</p>
        <div className="topic-row">
          {topicStats.length ? (
            topicStats.map(([topic, count]) => (
              <span className="topic-chip" key={topic}>
                {topic} - {count}
              </span>
            ))
          ) : (
            <span className="muted">Frequently asked topics will appear here.</span>
          )}
        </div>
      </article>
    </section>
  );
}

function StatCard({ label, value }) {
  return (
    <article className="panel stat">
      <span>{label}</span>
      <strong>{value}</strong>
    </article>
  );
}

function Assistant({ questions, setQuestions, topicStats }) {
  const [question, setQuestion] = useState('');
  const [answer, setAnswer] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  async function askQuestion(event) {
    event.preventDefault();
    if (!question.trim()) return;
    const currentQuestion = question.trim();
    setLoading(true);
    setError('');

    try {
      const text = await requestAi('answer', currentQuestion);
      const item = { id: crypto.randomUUID(), question: currentQuestion, answer: text, createdAt: new Date().toISOString() };
      setQuestions([item, ...questions]);
      setAnswer(text);
      setQuestion('');
    } catch (apiError) {
      const fallbackAnswer = localAnswer(currentQuestion);
      const item = { id: crypto.randomUUID(), question: currentQuestion, answer: fallbackAnswer, createdAt: new Date().toISOString() };
      setQuestions([item, ...questions]);
      setAnswer(fallbackAnswer);
      setError('');
      setQuestion('');
    } finally {
      setLoading(false);
    }
  }

  return (
    <section className="grid two-column">
      <article className="panel">
        <div className="panel-heading">
          <h2>Ask an academic question</h2>
        </div>
        <form onSubmit={askQuestion} className="stack">
          <textarea
            value={question}
            onChange={(event) => setQuestion(event.target.value)}
            placeholder="Example: Explain Java inheritance"
            rows="6"
          />
          <button className="primary" type="submit" disabled={loading}>
            {loading ? 'Thinking...' : 'Ask AI'}
          </button>
        </form>
        {error && <p className="error-box">{error}</p>}
        {answer && <pre className="response-box">{answer}</pre>}
      </article>

      <article className="panel">
        <div className="panel-heading">
          <h2>Previous questions</h2>
        </div>
        <div className="history-list">
          {questions.length ? (
            questions.map((item) => (
              <button className="history-item" key={item.id} type="button" onClick={() => setAnswer(item.answer)}>
                <strong>{item.question}</strong>
                <span>{new Date(item.createdAt).toLocaleString()}</span>
              </button>
            ))
          ) : (
            <p className="muted">Your saved questions will appear here.</p>
          )}
        </div>
        <div className="mini-section">
          <h3>Frequently asked topics</h3>
          <div className="topic-row">
            {topicStats.map(([topic]) => (
              <span className="topic-chip" key={topic}>{topic}</span>
            ))}
          </div>
        </div>
      </article>
    </section>
  );
}

function Summarizer({ notes, setNotes }) {
  const [content, setContent] = useState('');
  const [summary, setSummary] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  function uploadNotes(event) {
    const file = event.target.files?.[0];
    if (!file) return;

    if (file.type === 'application/pdf') {
      setError('PDF selected. For this version, copy the PDF text and paste it here, or upload a .txt/.md notes file.');
      return;
    }

    const reader = new FileReader();
    reader.onload = () => {
      setContent(String(reader.result || ''));
      setError('');
    };
    reader.onerror = () => setError('Could not read this file. Try a plain text notes file.');
    reader.readAsText(file);
  }

  async function summarize(event) {
    event.preventDefault();
    if (!content.trim()) return;
    setLoading(true);
    setError('');

    try {
      const text = await requestAi('summary', content.trim());
      setSummary(text);
      setNotes([{ id: crypto.randomUUID(), source: content.trim(), summary: text, createdAt: new Date().toISOString() }, ...notes]);
    } catch (apiError) {
      setSummary('');
      setError(apiError.message);
    } finally {
      setLoading(false);
    }
  }

  function downloadSummary() {
    const blob = new Blob([summary], { type: 'text/plain' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = 'study-summary.txt';
    link.click();
    URL.revokeObjectURL(url);
  }

  return (
    <section className="grid two-column">
      <article className="panel">
        <div className="panel-heading">
          <h2>Paste study notes</h2>
        </div>
        <form className="stack" onSubmit={summarize}>
          <label className="file-upload">
            <span>Upload notes file</span>
            <input type="file" accept=".txt,.md,.csv,.pdf,text/plain,text/markdown" onChange={uploadNotes} />
          </label>
          <textarea
            value={content}
            onChange={(event) => setContent(event.target.value)}
            placeholder="Paste lecture notes, textbook paragraphs, or revision material..."
            rows="11"
          />
          <button className="primary" type="submit" disabled={loading}>
            {loading ? 'Summarizing...' : 'Summarize notes'}
          </button>
        </form>
        {error && <p className="error-box">{error}</p>}
      </article>

      <article className="panel">
        <div className="panel-heading">
          <h2>Summary</h2>
          {summary && (
            <div className="button-row">
              <button type="button" onClick={() => navigator.clipboard.writeText(summary)}>Copy</button>
              <button type="button" onClick={downloadSummary}>Download</button>
            </div>
          )}
        </div>
        {summary ? <pre className="response-box">{summary}</pre> : <p className="muted">Your summary will appear here.</p>}
        <div className="mini-section">
          <h3>Stored notes</h3>
          <div className="history-list">
            {notes.length ? (
              notes.slice(0, 4).map((note) => (
                <button className="history-item" type="button" key={note.id} onClick={() => setSummary(note.summary)}>
                  <strong>Saved summary</strong>
                  <span>{new Date(note.createdAt).toLocaleString()}</span>
                </button>
              ))
            ) : (
              <p className="muted">Saved summaries will appear here.</p>
            )}
          </div>
        </div>
      </article>
    </section>
  );
}

function QuizGenerator({ quizzes, setQuizzes, notes }) {
  const [source, setSource] = useState('');
  const [quiz, setQuiz] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  async function generateQuiz(event) {
    event.preventDefault();
    if (!source.trim()) return;
    setLoading(true);
    setError('');

    try {
      const text = await requestAi('quiz', source.trim());
      const item = { id: crypto.randomUUID(), source: source.trim(), quiz: text, createdAt: new Date().toISOString() };
      setQuiz(text);
      setQuizzes([item, ...quizzes]);
    } catch (apiError) {
      setQuiz('');
      setError(apiError.message);
    } finally {
      setLoading(false);
    }
  }

  function useLatestNotes() {
    const latest = notes[0];
    if (latest) setSource(latest.source || latest.summary);
  }

  return (
    <section className="grid two-column">
      <article className="panel">
        <div className="panel-heading">
          <h2>Create a quiz</h2>
          <button type="button" onClick={useLatestNotes} disabled={!notes.length}>
            Use latest notes
          </button>
        </div>
        <form className="stack" onSubmit={generateQuiz}>
          <textarea
            value={source}
            onChange={(event) => setSource(event.target.value)}
            placeholder="Enter a topic or paste notes. Example: Photosynthesis, Java inheritance, SQL joins..."
            rows="10"
          />
          <button className="primary" type="submit" disabled={loading}>
            {loading ? 'Generating...' : 'Generate quiz'}
          </button>
        </form>
        {error && <p className="error-box">{error}</p>}
      </article>

      <article className="panel">
        <div className="panel-heading">
          <h2>Quiz output</h2>
          {quiz && <button type="button" onClick={() => navigator.clipboard.writeText(quiz)}>Copy</button>}
        </div>
        {quiz ? <pre className="response-box">{quiz}</pre> : <p className="muted">Your AI-generated quiz will appear here.</p>}
        <div className="mini-section">
          <h3>Saved quizzes</h3>
          <div className="history-list">
            {quizzes.length ? (
              quizzes.map((item) => (
                <button className="history-item" key={item.id} type="button" onClick={() => setQuiz(item.quiz)}>
                  <strong>{item.source.slice(0, 70)}{item.source.length > 70 ? '...' : ''}</strong>
                  <span>{new Date(item.createdAt).toLocaleString()}</span>
                </button>
              ))
            ) : (
              <p className="muted">Generated quizzes will be saved here.</p>
            )}
          </div>
        </div>
      </article>
    </section>
  );
}

function Planner({ tasks, setTasks }) {
  const [title, setTitle] = useState('');
  const [deadline, setDeadline] = useState('');
  const [editingId, setEditingId] = useState(null);

  function submitTask(event) {
    event.preventDefault();
    if (!title.trim() || !deadline) return;

    if (editingId) {
      setTasks(tasks.map((task) => (task.id === editingId ? { ...task, title: title.trim(), deadline } : task)));
      setEditingId(null);
    } else {
      setTasks([{ id: crypto.randomUUID(), title: title.trim(), deadline, complete: false }, ...tasks]);
    }

    setTitle('');
    setDeadline('');
  }

  function editTask(task) {
    setTitle(task.title);
    setDeadline(task.deadline);
    setEditingId(task.id);
  }

  return (
    <section className="grid two-column">
      <article className="panel">
        <div className="panel-heading">
          <h2>{editingId ? 'Edit task' : 'Add study task'}</h2>
        </div>
        <form className="task-form" onSubmit={submitTask}>
          <input value={title} onChange={(event) => setTitle(event.target.value)} placeholder="Task title" />
          <input type="date" value={deadline} onChange={(event) => setDeadline(event.target.value)} />
          <button className="primary" type="submit">{editingId ? 'Save task' : 'Add task'}</button>
        </form>
      </article>

      <article className="panel">
        <div className="panel-heading">
          <h2>Study plan</h2>
        </div>
        <div className="task-list">
          {tasks.map((task) => (
            <div className={`task-item ${task.complete ? 'done' : ''}`} key={task.id}>
              <label>
                <input
                  type="checkbox"
                  checked={task.complete}
                  onChange={() => setTasks(tasks.map((item) => (item.id === task.id ? { ...item, complete: !item.complete } : item)))}
                />
                <span>
                  <strong>{task.title}</strong>
                  <small>Due {task.deadline}</small>
                </span>
              </label>
              <div className="button-row">
                <button type="button" onClick={() => editTask(task)}>Edit</button>
                <button type="button" className="danger" onClick={() => setTasks(tasks.filter((item) => item.id !== task.id))}>Delete</button>
              </div>
            </div>
          ))}
        </div>
      </article>
    </section>
  );
}

function Progress({ tasks, questions, notes, quizzes, topicStats }) {
  const completed = tasks.filter((task) => task.complete).length;
  const taskProgress = tasks.length ? Math.round((completed / tasks.length) * 100) : 0;
  const activityScore = Math.min(100, questions.length * 10 + notes.length * 15 + quizzes.length * 20 + completed * 10);

  return (
    <section className="grid two-column">
      <article className="panel">
        <div className="panel-heading">
          <h2>Learning progress</h2>
        </div>
        <div className="progress-block">
          <div>
            <strong>{taskProgress}%</strong>
            <span>Task completion</span>
          </div>
          <div className="progress-meter">
            <span style={{ width: `${taskProgress}%` }} />
          </div>
        </div>
        <div className="progress-block">
          <div>
            <strong>{activityScore}%</strong>
            <span>Study activity score</span>
          </div>
          <div className="progress-meter">
            <span style={{ width: `${activityScore}%` }} />
          </div>
        </div>
      </article>

      <article className="panel">
        <div className="panel-heading">
          <h2>Study activity</h2>
        </div>
        <div className="activity-list">
          <span>Questions asked: <strong>{questions.length}</strong></span>
          <span>Notes summarized: <strong>{notes.length}</strong></span>
          <span>Quizzes generated: <strong>{quizzes.length}</strong></span>
          <span>Tasks completed: <strong>{completed}</strong></span>
        </div>
        <div className="mini-section">
          <h3>Focus topics</h3>
          <div className="topic-row">
            {topicStats.length ? (
              topicStats.map(([topic, count]) => (
                <span className="topic-chip" key={topic}>{topic} - {count}</span>
              ))
            ) : (
              <p className="muted">Ask questions to build a progress profile.</p>
            )}
          </div>
        </div>
      </article>
    </section>
  );
}

function Settings({ theme, setTheme, setQuestions, setNotes, setTasks, setQuizzes }) {
  function resetDemoData() {
    setQuestions([]);
    setNotes([]);
    setTasks(sampleTasks);
    setQuizzes([]);
  }

  return (
    <section className="grid two-column">
      <article className="panel">
        <div className="panel-heading">
          <h2>Appearance</h2>
        </div>
        <div className="setting-row">
          <span>Theme preference</span>
          <button className="theme-button" type="button" onClick={() => setTheme(theme === 'light' ? 'dark' : 'light')}>
            {theme === 'light' ? 'Switch to dark' : 'Switch to light'}
          </button>
        </div>
      </article>
      <article className="panel">
        <div className="panel-heading">
          <h2>Data</h2>
        </div>
        <p className="muted">Questions, summaries, tasks, and theme preferences are saved in this browser.</p>
        <button className="danger solid" type="button" onClick={resetDemoData}>Reset workspace</button>
      </article>
    </section>
  );
}

createRoot(document.getElementById('root')).render(<App />);
