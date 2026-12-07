import { useEffect, useState } from 'react';
import { getWords, getProgress, grade, resetProgress } from './api.js';
import PlayTab from './PlayTab.jsx';
import WordsTab from './WordsTab.jsx';
import DemoTab from './DemoTab.jsx';

export default function App() {
  const [words, setWords] = useState(null);
  const [progress, setProgress] = useState({ n: 0, words: {} });
  const [tab, setTab] = useState('play');
  const [error, setError] = useState(null);

  useEffect(() => {
    Promise.all([getWords(), getProgress()])
      .then(([w, p]) => {
        setWords(w);
        setProgress(p);
      })
      .catch(() => setError('Could not reach the server. Is the Spring Boot app running on port 8080?'));
  }, []);

  const onGrade = async (word, level) => setProgress(await grade(word, level));
  const onReset = async () => setProgress(await resetProgress());

  if (error) return <main><p className="msg bad">{error}</p></main>;
  if (!words) return <main><p className="lead">Loading words…</p></main>;

  const solid = words.filter((w) => (progress.words[w.word]?.box ?? 0) >= 3).length;

  return (
    <main>
      <header>
        <h1>Near Miss</h1>
        <div className="stats">{solid} of {words.length} solid</div>
      </header>
      <div className="tabs">
        <button className="tab" aria-pressed={tab === 'play'} onClick={() => setTab('play')}>Play</button>
        <button className="tab" aria-pressed={tab === 'words'} onClick={() => setTab('words')}>Words</button>
        <button className="tab" aria-pressed={tab === 'demo'} onClick={() => setTab('demo')}>Batch + OAuth demo</button>
      </div>
      {tab === 'demo' ? (
        <DemoTab />
      ) : tab === 'play' ? (
        <>
          <div className="bar"><i style={{ width: (solid / words.length) * 100 + '%' }} /></div>
          <PlayTab words={words} progress={progress} onGrade={onGrade} />
        </>
      ) : (
        <WordsTab words={words} progress={progress} onReset={onReset} />
      )}
    </main>
  );
}
