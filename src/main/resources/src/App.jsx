import styles from './App.module.css';
import CounterClass from './components/CounterClass';
import CounterFunctional from './components/CounterFunctional';

function App() {
  return (
    <div className={styles.container}>
      <h1>React + Webpack</h1>
      <p>Edit <code>src/App.jsx</code> and save to reload.</p>
      <CounterClass />
      <CounterFunctional />
    </div>
  );
}

export default App;
