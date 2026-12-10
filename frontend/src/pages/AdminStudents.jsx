
import { useState } from "react";
import {
  GraduationCap,
  LayoutDashboard,
  Users,
  BookOpen,
  FileText,
  ClipboardCheck,
  Search,
  Plus,
  Pencil,
  Trash2,
  ArrowLeft,
  X,
} from "lucide-react";
import { Link } from "react-router-dom";

const STORAGE_KEY = "edubridge_admin_students";
const COUNTER_KEY = "edubridge_student_id_counter";

const initialStudents = [
  { id: "EDU2026001", name: "Rahul Sharma", email: "rahul@gmail.com", course: "MCA", status: "Active" },
  { id: "EDU2026002", name: "Priya Patel", email: "priya@gmail.com", course: "BCA", status: "Active" },
  { id: "EDU2026003", name: "Aman Verma", email: "aman@gmail.com", course: "MCA", status: "Pending" },
  { id: "EDU2026004", name: "Sneha Singh", email: "sneha@gmail.com", course: "BSc IT", status: "Active" },
  { id: "EDU2026005", name: "Karan Mehta", email: "karan@gmail.com", course: "MCA", status: "Inactive" },
];

function getSavedStudents() {
  try {
    const saved = localStorage.getItem(STORAGE_KEY);
    const students = saved ? JSON.parse(saved) : initialStudents;

    if (!Array.isArray(students)) return initialStudents;

    // Convert old numeric IDs into unique EDU IDs.
    const year = new Date().getFullYear();
    const prefix = `EDU${year}`;

    let highestNumber = 0;

    const migratedStudents = students.map((student) => {
      const oldId = String(student.id ?? "");

      if (oldId.startsWith(prefix)) {
        const number = Number(oldId.slice(prefix.length));
        if (Number.isFinite(number)) {
          highestNumber = Math.max(highestNumber, number);
        }
        return { ...student, id: oldId };
      }

      return { ...student, id: "" };
    });

    migratedStudents.forEach((student) => {
      if (!student.id) {
        highestNumber += 1;
        student.id = `${prefix}${String(highestNumber).padStart(3, "0")}`;
      }
    });

    localStorage.setItem(STORAGE_KEY, JSON.stringify(migratedStudents));
    localStorage.setItem(COUNTER_KEY, String(highestNumber + 1));

    return migratedStudents;
  } catch {
    return initialStudents;
  }
}

function getNextStudentId(students) {
  const year = new Date().getFullYear();
  const prefix = `EDU${year}`;

  const savedCounter = Number(localStorage.getItem(COUNTER_KEY)) || 1;

  const existingNumbers = students
    .filter((student) => String(student.id).startsWith(prefix))
    .map((student) => Number(String(student.id).slice(prefix.length)))
    .filter((number) => Number.isFinite(number));

  const largestNumber = Math.max(0, ...existingNumbers);
  const nextNumber = Math.max(savedCounter, largestNumber + 1);

  localStorage.setItem(COUNTER_KEY, String(nextNumber + 1));

  return `${prefix}${String(nextNumber).padStart(3, "0")}`;
}

function AdminStudents() {
  const [students, setStudents] = useState(getSavedStudents);
  const [search, setSearch] = useState("");
  const [filter, setFilter] = useState("All");
  const [showModal, setShowModal] = useState(false);
  const [editingId, setEditingId] = useState(null);

  const [form, setForm] = useState({
    name: "",
    email: "",
    course: "MCA",
    status: "Active",
  });

  function saveStudents(updatedStudents) {
    setStudents(updatedStudents);
    localStorage.setItem(STORAGE_KEY, JSON.stringify(updatedStudents));
  }

  function openAddModal() {
    setEditingId(null);
    setForm({
      name: "",
      email: "",
      course: "MCA",
      status: "Active",
    });
    setShowModal(true);
  }

  function openEditModal(student) {
    setEditingId(student.id);
    setForm({
      name: student.name,
      email: student.email,
      course: student.course,
      status: student.status,
    });
    setShowModal(true);
  }

  function handleSubmit(e) {
    e.preventDefault();

    const cleanName = form.name.trim();
    const cleanEmail = form.email.trim().toLowerCase();

    const emailExists = students.some(
      (student) =>
        String(student.email).toLowerCase() === cleanEmail &&
        String(student.id) !== String(editingId)
    );

    if (emailExists) {
      alert("A student with this email already exists.");
      return;
    }

    if (editingId !== null) {
      const updatedStudents = students.map((student) =>
        String(student.id) === String(editingId)
          ? {
              ...student,
              name: cleanName,
              email: cleanEmail,
              course: form.course,
              status: form.status,
            }
          : student
      );

      saveStudents(updatedStudents);
    } else {
      const newStudent = {
        id: getNextStudentId(students),
        name: cleanName,
        email: cleanEmail,
        course: form.course,
        status: form.status,
      };

      saveStudents([...students, newStudent]);
    }

    setShowModal(false);
  }

  function deleteStudent(id) {
    const confirmed = window.confirm(
      `Are you sure you want to delete student ${id}?`
    );

    if (!confirmed) return;

    saveStudents(
      students.filter(
        (student) => String(student.id) !== String(id)
      )
    );
  }

  const filteredStudents = students.filter((student) => {
    const searchText = search.toLowerCase();

    const matchesSearch =
      String(student.id).toLowerCase().includes(searchText) ||
      String(student.name).toLowerCase().includes(searchText) ||
      String(student.email).toLowerCase().includes(searchText);

    const matchesFilter =
      filter === "All" || student.status === filter;

    return matchesSearch && matchesFilter;
  });

  const activeCount = students.filter((s) => s.status === "Active").length;
  const pendingCount = students.filter((s) => s.status === "Pending").length;
  const inactiveCount = students.filter((s) => s.status === "Inactive").length;

  return (
    <div className="min-h-screen bg-slate-50 flex">

      {/* Sidebar */}
      <aside className="w-64 bg-blue-950 text-white min-h-screen p-5 hidden md:flex flex-col shrink-0">
        <div className="flex items-center gap-3 mb-12">
          <div className="bg-violet-600 p-2 rounded-xl">
            <GraduationCap size={28} />
          </div>
          <div>
            <h1 className="text-xl font-bold">EduBridge</h1>
            <p className="text-xs text-blue-200">Admin Panel</p>
          </div>
        </div>

        <p className="text-xs text-blue-300 uppercase tracking-wider mb-4">
          Main Menu
        </p>

        <nav className="space-y-2">
          <Link to="/admin-dashboard" className="flex items-center gap-3 p-3 rounded-xl text-blue-200 hover:bg-blue-900">
            <LayoutDashboard size={19} />
            Dashboard
          </Link>

          <Link to="/admin-students" className="flex items-center gap-3 p-3 rounded-xl bg-violet-600">
            <Users size={19} />
            Manage Students
          </Link>

          <Link to="/admin-dashboard#subjects" className="flex items-center gap-3 p-3 rounded-xl text-blue-200 hover:bg-blue-900">
            <BookOpen size={19} />
            Manage Subjects
          </Link>

          <Link to="/admin-dashboard#materials" className="flex items-center gap-3 p-3 rounded-xl text-blue-200 hover:bg-blue-900">
            <FileText size={19} />
            Study Materials
          </Link>

          <Link to="/admin-dashboard#quizzes" className="flex items-center gap-3 p-3 rounded-xl text-blue-200 hover:bg-blue-900">
            <ClipboardCheck size={19} />
            Manage Quizzes
          </Link>
        </nav>

        <Link to="/" className="mt-auto flex items-center gap-3 p-3 rounded-xl text-blue-200 hover:bg-blue-900">
          <ArrowLeft size={19} />
          Back to Home
        </Link>
      </aside>

      {/* Main Content */}
      <main className="flex-1 min-w-0 p-5 md:p-8">

        {/* Header */}
        <header className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4 mb-8">
          <div>
            <h1 className="text-2xl md:text-3xl font-bold text-blue-950">
              Manage Students
            </h1>
            <p className="text-gray-500 mt-1">
              Add, update, search and manage student records.
            </p>
          </div>

          <button
            onClick={openAddModal}
            className="flex items-center justify-center gap-2 bg-violet-600 hover:bg-violet-700 text-white px-5 py-3 rounded-xl font-medium"
          >
            <Plus size={19} />
            Add Student
          </button>
        </header>

        {/* Summary Cards */}
        <section className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-5 mb-8">
          <div className="bg-white border rounded-2xl p-5">
            <div className="flex justify-between">
              <p className="text-gray-500 text-sm">Total Students</p>
              <Users className="text-violet-600" />
            </div>
            <h2 className="text-3xl font-bold text-blue-950 mt-3">{students.length}</h2>
          </div>

          <div className="bg-white border rounded-2xl p-5">
            <p className="text-gray-500 text-sm">Active Students</p>
            <h2 className="text-3xl font-bold text-green-600 mt-3">{activeCount}</h2>
          </div>

          <div className="bg-white border rounded-2xl p-5">
            <p className="text-gray-500 text-sm">Pending Students</p>
            <h2 className="text-3xl font-bold text-orange-600 mt-3">{pendingCount}</h2>
          </div>

          <div className="bg-white border rounded-2xl p-5">
            <p className="text-gray-500 text-sm">Inactive Students</p>
            <h2 className="text-3xl font-bold text-gray-600 mt-3">{inactiveCount}</h2>
          </div>
        </section>

        {/* Student Table */}
        <section className="bg-white border rounded-2xl p-5">
          <div className="flex flex-col md:flex-row md:items-center md:justify-between gap-4 mb-6">
            <div>
              <h2 className="text-xl font-bold text-blue-950">All Students</h2>
              <p className="text-sm text-gray-500 mt-1">
                {filteredStudents.length} student records found
              </p>
            </div>

            <div className="flex flex-col sm:flex-row gap-3">
              <div className="flex items-center gap-2 border rounded-lg px-3 py-2">
                <Search size={18} className="text-gray-400" />
                <input
                  value={search}
                  onChange={(e) => setSearch(e.target.value)}
                  placeholder="Search ID, name or email..."
                  className="outline-none text-sm w-full sm:w-56"
                />
              </div>

              <select
                value={filter}
                onChange={(e) => setFilter(e.target.value)}
                className="border rounded-lg px-3 py-2 text-sm outline-none"
              >
                <option value="All">All Status</option>
                <option value="Active">Active</option>
                <option value="Pending">Pending</option>
                <option value="Inactive">Inactive</option>
              </select>
            </div>
          </div>

          <div className="overflow-x-auto">
            <table className="w-full min-w-[850px] text-left">
              <thead>
                <tr className="border-b text-gray-500 text-sm">
                  <th className="py-4 font-medium">Student ID</th>
                  <th className="py-4 font-medium">Student</th>
                  <th className="py-4 font-medium">Course</th>
                  <th className="py-4 font-medium">Status</th>
                  <th className="py-4 font-medium">Actions</th>
                </tr>
              </thead>

              <tbody>
                {filteredStudents.map((student) => (
                  <tr key={student.id} className="border-b last:border-0 hover:bg-slate-50">
                    <td className="py-4">
                      <span className="text-sm font-semibold text-violet-700">
                        {student.id}
                      </span>
                    </td>

                    <td className="py-4">
                      <p className="font-semibold text-blue-950">{student.name}</p>
                      <p className="text-xs text-gray-500 mt-1">{student.email}</p>
                    </td>

                    <td className="py-4 text-sm text-gray-600">{student.course}</td>

                    <td className="py-4">
                      <span className={`px-3 py-1 rounded-full text-xs font-medium ${
                        student.status === "Active"
                          ? "bg-green-100 text-green-700"
                          : student.status === "Pending"
                          ? "bg-orange-100 text-orange-700"
                          : "bg-gray-100 text-gray-600"
                      }`}>
                        {student.status}
                      </span>
                    </td>

                    <td className="py-4">
                      <div className="flex items-center gap-2">
                        <button
                          onClick={() => openEditModal(student)}
                          title="Edit student"
                          className="p-2 rounded-lg text-blue-600 hover:bg-blue-50"
                        >
                          <Pencil size={17} />
                        </button>

                        <button
                          onClick={() => deleteStudent(student.id)}
                          title="Delete student"
                          className="p-2 rounded-lg text-red-600 hover:bg-red-50"
                        >
                          <Trash2 size={17} />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}

                {filteredStudents.length === 0 && (
                  <tr>
                    <td colSpan="5" className="py-10 text-center text-gray-500">
                      No students found.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </section>

        <p className="text-center text-sm text-gray-400 mt-8">
          © 2026 EduBridge. Learn. Practice. Grow.
        </p>
      </main>

      {/* Add / Edit Modal */}
      {showModal && (
        <div className="fixed inset-0 bg-black/40 flex items-center justify-center p-4 z-50">
          <div className="bg-white rounded-2xl shadow-xl w-full max-w-md p-6">

            <div className="flex items-center justify-between mb-6">
              <div>
                <h2 className="text-xl font-bold text-blue-950">
                  {editingId !== null ? "Edit Student" : "Add New Student"}
                </h2>
                <p className="text-sm text-gray-500 mt-1">
                  Enter the student's details below.
                </p>
              </div>

              <button
                onClick={() => setShowModal(false)}
                className="p-2 rounded-lg hover:bg-gray-100"
              >
                <X size={20} />
              </button>
            </div>

            <form onSubmit={handleSubmit} className="space-y-4">

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Student ID
                </label>
                <input
                  readOnly
                  value={editingId !== null ? editingId : `EDU${new Date().getFullYear()}XXX`}
                  className="w-full border rounded-lg px-4 py-3 bg-gray-100 text-violet-700 font-semibold outline-none"
                />
                <p className="text-xs text-gray-400 mt-1">
                  {editingId !== null
                    ? "Student ID cannot be changed."
                    : "A unique ID will be generated automatically when saved."}
                </p>
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Full Name
                </label>
                <input
                  required
                  value={form.name}
                  onChange={(e) => setForm({ ...form, name: e.target.value })}
                  placeholder="Enter full name"
                  className="w-full border rounded-lg px-4 py-3 outline-none focus:ring-2 focus:ring-violet-300"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Email Address
                </label>
                <input
                  required
                  type="email"
                  value={form.email}
                  onChange={(e) => setForm({ ...form, email: e.target.value })}
                  placeholder="Enter email address"
                  className="w-full border rounded-lg px-4 py-3 outline-none focus:ring-2 focus:ring-violet-300"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Course
                </label>
                <select
                  value={form.course}
                  onChange={(e) => setForm({ ...form, course: e.target.value })}
                  className="w-full border rounded-lg px-4 py-3 outline-none"
                >
                  <option value="MCA">MCA</option>
                  <option value="BCA">BCA</option>
                  <option value="BSc IT">BSc IT</option>
                  <option value="BSc CS">BSc CS</option>
                  <option value="Other">Other</option>
                </select>
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Status
                </label>
                <select
                  value={form.status}
                  onChange={(e) => setForm({ ...form, status: e.target.value })}
                  className="w-full border rounded-lg px-4 py-3 outline-none"
                >
                  <option value="Active">Active</option>
                  <option value="Pending">Pending</option>
                  <option value="Inactive">Inactive</option>
                </select>
              </div>

              <div className="flex gap-3 pt-3">
                <button
                  type="button"
                  onClick={() => setShowModal(false)}
                  className="flex-1 border rounded-lg py-3 text-gray-600 hover:bg-gray-50"
                >
                  Cancel
                </button>

                <button
                  type="submit"
                  className="flex-1 bg-violet-600 hover:bg-violet-700 text-white rounded-lg py-3 font-medium"
                >
                  {editingId !== null ? "Save Changes" : "Add Student"}
                </button>
              </div>

            </form>
          </div>
        </div>
      )}

    </div>
  );
}

export default AdminStudents;
