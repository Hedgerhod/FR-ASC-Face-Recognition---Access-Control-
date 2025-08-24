// Polyfill global for sockjs-client
(window as unknown as typeof globalThis).global = window;

import { createRoot } from "react-dom/client";
import "./index.css";
import "./style/fullCalendar.css";
import { RouterProvider } from "react-router-dom";
import { Provider } from "react-redux";
import { router } from "./router";
import { PersistGate } from "redux-persist/integration/react";
import { store, persistor } from "./store/store";
import Loading from "./common/Loading";
import NotificationProvider from "./common/NotificationProvider";

createRoot(document.getElementById("root")!).render(
    <Provider store={store}>
        <PersistGate loading={<Loading></Loading>} persistor={persistor}>
            <NotificationProvider>
                <RouterProvider router={router}></RouterProvider>
            </NotificationProvider>
        </PersistGate>
    </Provider>
);
