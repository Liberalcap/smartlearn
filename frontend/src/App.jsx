
import { BrowserRouter, Routes, Route } from "react-router-dom";

import Home from "./pages/Home";
import Login from "./pages/Login";
import Register from "./pages/Register";
import StudentDashboard from "./pages/StudentDashboard";
import Subjects from "./pages/Subjects";
import StudyMaterials from "./pages/StudyMaterials";
import OnlineQuizzes from "./pages/OnlineQuizzes";
import MyResults from "./pages/MyResults";
import AdminDashboard from "./pages/AdminDashboard";
import AdminStudents from "./pages/AdminStudents";

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />

        <Route path="/student-dashboard" element={<StudentDashboard />} />
        <Route path="/subjects" element={<Subjects />} />
        <Route path="/study-materials" element={<StudyMaterials />} />
        <Route path="/online-quizzes" element={<OnlineQuizzes />} />
        <Route path="/my-results" element={<MyResults />} />

        <Route path="/admin-dashboard" element={<AdminDashboard />} />
        <Route path="/admin-students" element={<AdminStudents />} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;
