import React from "react";
import { BrowserRouter, Route, Routes } from "react-router-dom";
import Loading from "./pages/Loading";
import Dashboard from "./pages/Dashboard";
import Upload from "./pages/Upload";
import Myfiles from "./pages/Myfiles";
import Subscribe from "./pages/Subscribe";
import Transaction from "./pages/Transaction";
import { ThemeProvider } from "./components/theme-provider";


const App = () => {
  return (
    <>
      <BrowserRouter>
      <ThemeProvider defaultTheme="light" storageKey="vite-ui-theme">
        <Routes>
          <Route path="/" element={<Loading />} />
          <Route path="/dashboard" element={<Dashboard />} />
          <Route path="/upload" element={<Upload />} />
          <Route path="/myfiles" element={<Myfiles />} />
          <Route path="/subscribe" element={<Subscribe />} />
          <Route path="/transaction" element={<Transaction />} />
        </Routes>
        </ThemeProvider>
      </BrowserRouter>
    </>
  );
};

export default App;
