// The server keeps due numbers; a word never graded yet is due at its position in the list
// (the list is already ordered by tier), so Tier 1 words come first.
export function pickNext(words, progress, current) {
  let best = null;
  words.forEach((w, i) => {
    if (current && w.word === current.word) return;
    const due = progress.words[w.word]?.due ?? i;
    if (best === null || due < best.due) best = { word: w, due };
  });
  return best.word;
}
