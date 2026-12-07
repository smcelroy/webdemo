import { Fragment } from 'react';
import { TIERS } from './categories.js';

export default function WordsTab({ words, progress, onReset }) {
  return (
    <section className="map">
      <h2>Your words (spoilers: these are the answers)</h2>
      <div className="chips">
        {[1, 2, 3].map((tier) => {
          const list = words.filter((w) => w.tier === tier);
          if (!list.length) return null;
          return (
            <Fragment key={tier}>
              <h3 className="tier">{TIERS[tier]}</h3>
              {list.map((w) => {
                const p = progress.words[w.word];
                const box = p?.box ?? 0;
                const cls = box >= 3 ? 'm2' : box > 0 ? 'm1' : 'm0' + (p?.miss ? ' seen' : '');
                return <span key={w.word} className={'chip ' + cls}>{w.word}</span>;
              })}
            </Fragment>
          );
        })}
      </div>
      <p className="lead" style={{ marginTop: 10 }}>
        Outlined: unseen. Red: missed lately. Blue: in progress. Green: solid. Misses return within a few cards.
      </p>
      <button className="reset" onClick={onReset}>Reset progress</button>
    </section>
  );
}
