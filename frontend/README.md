# Frontend

This is a very simple frontend written in Javascript, using React. It connects to the backend using WebSockets to receive messages. It also sends messages to the backend to execute code blocks.

In React, we have components that are the building blocks of the application. These components are written in Javascript and are responsible for the rendering of the application. The components are written in the [components](./src/components/) directory.

The [App.js](./src/App.js) file is the entry point of the application. It contains the main component of the application. It is responsible for the rendering of the other components.

The main component of the application is the [HomePage.js](./src/components/HomePage.js) component. This component is responsible for the rendering of the other components. It is the parent component of the application.

The form to send the code block is in the [CodeBlockForm.js](./src/components/CodeBlockForm.js) component. This component is responsible for the rendering of the form to send the code block.

The [ExecutedBlocksList.js](./src/components/ExecutedBlocksList.js) component is responsible for the rendering of the list of executed code blocks.

The [LogsBox.js](./src/components/LogsBox.js) component is responsible for the rendering of the logs of the executed code blocks.

We use what is called a "context" in React to share the link of the backend. The context is defined in the [BackendContext.js](./src/contexts/BackendContext.js) file. This context is used to share the link of the backend between the components. The value is set in [App.js](./src/App.js) and is used in the child components.


## Available Scripts

In the project directory, you can run:

### `npm start`

Runs the app in the development mode.\
Open [http://localhost:8081](http://localhost:8081) to view it in your browser.

The page will reload when you make changes.\
You may also see any lint errors in the console.

### `npm run build`

Builds the app for production to the `build` folder.\
It correctly bundles React in production mode and optimizes the build for the best performance.

The build is minified and the filenames include the hashes.\
Your app is ready to be deployed!

See the section about [deployment](https://facebook.github.io/create-react-app/docs/deployment) for more information.

### `npm run eject`

**Note: this is a one-way operation. Once you `eject`, you can't go back!**

If you aren't satisfied with the build tool and configuration choices, you can `eject` at any time. This command will remove the single build dependency from your project.

Instead, it will copy all the configuration files and the transitive dependencies (webpack, Babel, ESLint, etc) right into your project so you have full control over them. All of the commands except `eject` will still work, but they will point to the copied scripts so you can tweak them. At this point you're on your own.

You don't have to ever use `eject`. The curated feature set is suitable for small and middle deployments, and you shouldn't feel obligated to use this feature. However we understand that this tool wouldn't be useful if you couldn't customize it when you are ready for it.

## Learn More

You can learn more in the [Create React App documentation](https://facebook.github.io/create-react-app/docs/getting-started).

To learn React, check out the [React documentation](https://reactjs.org/).

### Code Splitting

This section has moved here: [https://facebook.github.io/create-react-app/docs/code-splitting](https://facebook.github.io/create-react-app/docs/code-splitting)

### Analyzing the Bundle Size

This section has moved here: [https://facebook.github.io/create-react-app/docs/analyzing-the-bundle-size](https://facebook.github.io/create-react-app/docs/analyzing-the-bundle-size)

### Making a Progressive Web App

This section has moved here: [https://facebook.github.io/create-react-app/docs/making-a-progressive-web-app](https://facebook.github.io/create-react-app/docs/making-a-progressive-web-app)

### Advanced Configuration

This section has moved here: [https://facebook.github.io/create-react-app/docs/advanced-configuration](https://facebook.github.io/create-react-app/docs/advanced-configuration)

### Deployment

This section has moved here: [https://facebook.github.io/create-react-app/docs/deployment](https://facebook.github.io/create-react-app/docs/deployment)

### `npm run build` fails to minify

This section has moved here: [https://facebook.github.io/create-react-app/docs/troubleshooting#npm-run-build-fails-to-minify](https://facebook.github.io/create-react-app/docs/troubleshooting#npm-run-build-fails-to-minify)
