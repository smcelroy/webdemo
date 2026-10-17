const path = require('path');
const HtmlWebpackPlugin = require('html-webpack-plugin');

module.exports = (env, argv) => {
  const isDev = argv.mode === 'development';

  return {
    entry: './src/index.js',

    output: {
      path: path.resolve(__dirname, '../src/main/resources/static'),
      filename: isDev ? '[name].bundle.js' : '[name].[contenthash].bundle.js',
      clean: true,
      publicPath: '/',
    },

    resolve: {
      extensions: ['.js', '.jsx'],    // lets you import without file extensions
    },

    module: {
      rules: [
        // JavaScript / JSX — transpiled by Babel
        {
          test: /\.(js|jsx)$/,
          exclude: /node_modules/,
          use: {
            loader: 'babel-loader',
          },
        },
        // CSS — injected into <style> tags in dev, extracted in prod
        {
          test: /\.css$/i,
          use: ['style-loader', 'css-loader'],
        },
        // Images & fonts — served as static assets
        {
          test: /\.(png|jpg|jpeg|gif|svg|woff|woff2|eot|ttf|otf)$/i,
          type: 'asset/resource',
        },
      ],
    },

    plugins: [
      new HtmlWebpackPlugin({
        template: './public/index.html',  // uses your HTML file as the base
//        favicon: './public/favicon.ico',   // remove this line if you have no favicon
      }),
    ],

    devServer: {
      static: './dist',
      port: 3000,
      hot: true,           // hot module replacement
      historyApiFallback: true,  // needed for React Router
    },

    devtool: isDev ? 'eval-source-map' : 'source-map',

    // Split vendor code into a separate chunk for better caching
    optimization: {
      splitChunks: {
        chunks: 'all',
      },
    },
  };
};
