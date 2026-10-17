# React + Webpack Template

A minimal React 18 app bundled with Webpack 5 and Babel.

## Getting Started

```bash
npm install
npm start        # dev server on http://localhost:3000
```

## Scripts

| Command | Description |
|---|---|
| `npm start` | Dev server with HMR on port 3000 |
| `npm run build` | Production build → `/dist` |
| `npm run build:dev` | Development build → `/dist` |

## Project Structure

```
├── public/
│   └── index.html        # HTML template
├── src/
│   ├── index.js          # Entry point
│   ├── index.css         # Global styles
│   ├── App.jsx           # Root component
│   └── App.module.css    # Component-scoped CSS
├── babel.config.js
├── webpack.config.js
└── package.json
```

## Features

- React 18 with `createRoot`
- Webpack 5 with code splitting & content hashing
- Babel with `@babel/preset-env` + `@babel/preset-react`
- CSS Modules support
- Static asset handling (images, fonts)
- Hot Module Replacement in dev
- `historyApiFallback` for React Router support
- Source maps in both dev and prod
