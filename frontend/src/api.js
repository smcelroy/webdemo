const json = (r) => {
  if (!r.ok) throw new Error('HTTP ' + r.status);
  return r.json();
};

export const getWords = () => fetch('/api/words').then(json);
export const getProgress = () => fetch('/api/progress').then(json);
export const grade = (word, level) =>
  fetch('/api/grade', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ word, level }),
  }).then(json);
export const resetProgress = () => fetch('/api/reset', { method: 'POST' }).then(json);
