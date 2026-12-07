import { useEffect, useRef, useState } from 'react';
import { CATEGORIES } from './categories.js';
import { pickNext } from './schedule.js';

export default function PlayTab({ words, progress, onGrade }) {
  const [cur, setCur] = useState(() => pickNext(words, progress, null));
  const [answer, setAnswer] = useState('');
  const [tries, setTries] = useState(0);
  const [done, setDone] = useState(false);
  const [msg, setMsg] = useState({ text: '', bad: false });
  const inputRef = useRef(null);

  useEffect(() => {
    inputRef.current?.focus();
  }, [cur]);

  const next = () => {
    setCur(pickNext(words, progress, cur));
    setAnswer('');
    setTries(0);
    setDone(false);
    setMsg({ text: '', bad: false });
  };

  const finish = async (level) => {
    if (done) return;
    setDone(true);
    await onGrade(cur.word, level);
    const text =
      level === 2 ? `Yes: ${cur.word}. Retrieved cleanly.`
      : level === 1 ? `Yes: ${cur.word}. It took help, so it returns soon.`
      : `It was: ${cur.word}. It returns in a few cards.`;
    setMsg({ text, bad: false });
  };

  const check = () => {
    if (done) return;
    const v = answer.toLowerCase().replace(/[^a-z]/g, '');
    if (!v) return;
    if (v.startsWith(cur.acceptedStem)) return finish(tries === 0 ? 2 : 1);
    setTries((t) => t + 1);
    const hit = (cur.nearMisses || []).find((m) => v.startsWith(m.answerStartsWith));
    setMsg({ bad: true, text: hit ? 'Fair guess, but not the target. ' + hit.explanation : 'Not it. Try again.' });
    inputRef.current?.select();
  };

  const showForm = tries >= 2 || done;

  return (
    <div className="card">
      <p className="lead">
        Which single word do these clues point to? Type it from memory. Faded rows are not relevant to this word.
      </p>
      <div className="rows">
        {CATEGORIES.map(([key, label]) =>
          cur.clues[key] === undefined ? (
            <div key={key} className="r na">
              <span className="l">{label}</span>
              <span className="t">not relevant to this word</span>
            </div>
          ) : (
            <div key={key} className="r on">
              <span className="l">{label}</span>
              <span className="t">{cur.clues[key]}</span>
            </div>
          )
        )}
        <div className={'r ' + (showForm ? 'on' : 'na')}>
          <span className="l">Form</span>
          <span className="t">
            {showForm ? `starts with "${cur.word[0]}", ${cur.word.length} letters` : 'first letter appears after two wrong tries'}
          </span>
        </div>
      </div>
      <input
        ref={inputRef}
        value={answer}
        disabled={done}
        autoComplete="off"
        autoCapitalize="off"
        spellCheck={false}
        aria-label="Your answer"
        onChange={(e) => setAnswer(e.target.value)}
        onKeyDown={(e) => e.key === 'Enter' && check()}
      />
      <div className={'msg' + (msg.bad ? ' bad' : '')} role="status">{msg.text}</div>
      <div className="row">
        {done ? (
          <button className="btn main" onClick={next} autoFocus>Next word</button>
        ) : (
          <>
            <button className="btn main" onClick={check}>Check</button>
            <button className="btn" onClick={() => finish(0)}>I give up</button>
          </>
        )}
      </div>
    </div>
  );
}
