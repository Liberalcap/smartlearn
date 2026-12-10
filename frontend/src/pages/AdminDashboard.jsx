
import {
  GraduationCap,
  LayoutDashboard,
  Users,
  BookOpen,
  FileText,
  ClipboardCheck,
  Bell,
  Search,
  Plus,
  TrendingUp,
  UserPlus,
  BookPlus,
  Settings,
  LogOut,
  MoreVertical,
  ArrowUpRight,
} from "lucide-react";

const stats = [
  {
    title: "Total Students",
    value: "1,248",
    change: "+12.5%",
    icon: Users,
    color: "bg-blue-100 text-blue-700",
  },
  {
    title: "Total Subjects",
    value: "24",
    change: "+4 new",
    icon: BookOpen,
    color: "bg-violet-100 text-violet-700",
  },
  {
    title: "Study Materials",
    value: "356",
    change: "+18 this month",
    icon: FileText,
    color: "bg-green-100 text-green-700",
  },
  {
    title: "Active Quizzes",
    value: "18",
    change: "5 completed",
    icon: ClipboardCheck,
    color: "bg-orange-100 text-orange-700",
  },
];

const students = [
  { name: "Rahul Sharma", email: "rahul@gmail.com", course: "MCA", status: "Active" },
  { name: "Priya Patel", email: "priya@gmail.com", course: "BCA", status: "Active" },
  { name: "Aman Verma", email: "aman@gmail.com", course: "MCA", status: "Pending" },
  { name: "Sneha Singh", email: "sneha@gmail.com", course: "BSc IT", status: "Active" },
];

const activities = [
  { title: "New student registered", detail: "Rahul Sharma joined EduBridge", time: "10 min ago" },
  { title: "New study material added", detail: "Java Programming Notes", time: "1 hour ago" },
  { title: "Quiz created", detail: "Database Management System", time: "3 hours ago" },
  { title: "Subject updated", detail: "Advanced Java", time: "Yesterday" },
];

function AdminDashboard() {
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
          <a href="#overview" className="flex items-center gap-3 p-3 rounded-xl bg-violet-600 text-white">
            <LayoutDashboard size={19} />
            Dashboard
          </a>

          <a href="#students" className="flex items-center gap-3 p-3 rounded-xl text-blue-200 hover:bg-blue-900">
            <Users size={19} />
            Manage Students
          </a>

          <a href="#subjects" className="flex items-center gap-3 p-3 rounded-xl text-blue-200 hover:bg-blue-900">
            <BookOpen size={19} />
            Manage Subjects
          </a>

          <a href="#materials" className="flex items-center gap-3 p-3 rounded-xl text-blue-200 hover:bg-blue-900">
            <FileText size={19} />
            Study Materials
          </a>

          <a href="#quizzes" className="flex items-center gap-3 p-3 rounded-xl text-blue-200 hover:bg-blue-900">
            <ClipboardCheck size={19} />
            Manage Quizzes
          </a>
        </nav>

        <div className="mt-auto space-y-2">
          <a href="#settings" className="flex items-center gap-3 p-3 rounded-xl text-blue-200 hover:bg-blue-900">
            <Settings size={19} />
            Settings
          </a>
          <a href="/" className="flex items-center gap-3 p-3 rounded-xl text-blue-200 hover:bg-blue-900">
            <LogOut size={19} />
            Back to Home
          </a>
        </div>
      </aside>

      {/* Main Content */}
      <main className="flex-1 min-w-0 p-5 md:p-8">

        {/* Header */}
        <header className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4 mb-8">
          <div>
            <h1 className="text-2xl md:text-3xl font-bold text-blue-950">
              Admin Dashboard
            </h1>
            <p className="text-gray-500 mt-1">
              Welcome back! Here's what's happening on EduBridge.
            </p>
          </div>

          <div className="flex items-center gap-3">
            <button className="p-3 bg-white border rounded-xl text-gray-600 hover:bg-gray-100">
              <Bell size={20} />
            </button>
            <div className="flex items-center gap-3 bg-white border rounded-xl p-2 pr-4">
              <div className="w-9 h-9 rounded-full bg-violet-100 text-violet-700 flex items-center justify-center font-bold">
                A
              </div>
              <div>
                <p className="text-sm font-semibold text-blue-950">Admin</p>
                <p className="text-xs text-gray-500">Administrator</p>
              </div>
            </div>
          </div>
        </header>

        {/* Welcome Banner */}
        <section id="overview" className="bg-gradient-to-r from-blue-950 to-violet-700 rounded-2xl p-7 md:p-9 text-white mb-8">
          <p className="text-blue-200 text-sm mb-2">ADMINISTRATION PANEL</p>
          <h2 className="text-2xl md:text-3xl font-bold mb-2">
            Hello, Admin! 👋
          </h2>
          <p className="text-blue-100 text-sm md:text-base">
            Manage your educational platform from one place.
          </p>
          <p className="text-blue-200 text-xs mt-5">
            Learn. Practice. Grow.
          </p>
        </section>

        {/* Statistics */}
        <section className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-5 mb-9">
          {stats.map((item) => {
            const Icon = item.icon;
            return (
              <div key={item.title} className="bg-white border border-gray-100 rounded-2xl p-5 shadow-sm">
                <div className="flex justify-between items-center mb-5">
                  <div className={`p-3 rounded-xl ${item.color}`}>
                    <Icon size={22} />
                  </div>
                  <span className="text-xs text-green-600 font-medium">
                    {item.change}
                  </span>
                </div>
                <p className="text-gray-500 text-sm">{item.title}</p>
                <h3 className="text-3xl font-bold text-blue-950 mt-1">
                  {item.value}
                </h3>
              </div>
            );
          })}
        </section>

        {/* Quick Actions */}
        <section className="mb-9">
          <h2 className="text-xl font-bold text-blue-950 mb-4">Quick Actions</h2>

          <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4">
            <a href="#students" className="bg-white border rounded-xl p-5 hover:shadow-md transition">
              <UserPlus className="text-violet-600 mb-3" size={25} />
              <h3 className="font-semibold text-blue-950">View Students</h3>
              <p className="text-xs text-gray-500 mt-1">Manage registered students</p>
            </a>

            <a href="#subjects" className="bg-white border rounded-xl p-5 hover:shadow-md transition">
              <BookPlus className="text-violet-600 mb-3" size={25} />
              <h3 className="font-semibold text-blue-950">Manage Subjects</h3>
              <p className="text-xs text-gray-500 mt-1">Organise learning subjects</p>
            </a>

            <a href="#materials" className="bg-white border rounded-xl p-5 hover:shadow-md transition">
              <FileText className="text-violet-600 mb-3" size={25} />
              <h3 className="font-semibold text-blue-950">Add Materials</h3>
              <p className="text-xs text-gray-500 mt-1">Manage notes and resources</p>
            </a>

            <a href="#quizzes" className="bg-white border rounded-xl p-5 hover:shadow-md transition">
              <ClipboardCheck className="text-violet-600 mb-3" size={25} />
              <h3 className="font-semibold text-blue-950">Manage Quizzes</h3>
              <p className="text-xs text-gray-500 mt-1">Organise online assessments</p>
            </a>
          </div>
        </section>

        {/* Students Table */}
        <section id="students" className="bg-white border rounded-2xl p-5 mb-8">
          <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3 mb-5">
            <div>
              <h2 className="text-xl font-bold text-blue-950">Recent Students</h2>
              <p className="text-sm text-gray-500">Recently registered students</p>
            </div>

            <button className="flex items-center justify-center gap-2 bg-violet-600 hover:bg-violet-700 text-white px-4 py-2 rounded-lg text-sm">
              <Plus size={17} />
              Add Student
            </button>
          </div>

          <div className="flex items-center gap-2 border rounded-lg px-3 py-2 mb-5 max-w-sm">
            <Search size={18} className="text-gray-400" />
            <input
              type="text"
              placeholder="Search students..."
              className="outline-none text-sm w-full"
            />
          </div>

          <div className="overflow-x-auto">
            <table className="w-full text-left min-w-[600px]">
              <thead>
                <tr className="text-sm text-gray-500 border-b">
                  <th className="py-3 font-medium">Student</th>
                  <th className="py-3 font-medium">Course</th>
                  <th className="py-3 font-medium">Status</th>
                  <th className="py-3 font-medium">Action</th>
                </tr>
              </thead>

              <tbody>
                {students.map((student) => (
                  <tr key={student.email} className="border-b last:border-0">
                    <td className="py-4">
                      <p className="font-semibold text-blue-950">{student.name}</p>
                      <p className="text-xs text-gray-500">{student.email}</p>
                    </td>
                    <td className="py-4 text-sm text-gray-600">{student.course}</td>
                    <td className="py-4">
                      <span className={`text-xs px-3 py-1 rounded-full ${
                        student.status === "Active"
                          ? "bg-green-100 text-green-700"
                          : "bg-orange-100 text-orange-700"
                      }`}>
                        {student.status}
                      </span>
                    </td>
                    <td className="py-4">
                      <button className="text-gray-500 hover:text-violet-600">
                        <MoreVertical size={19} />
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>

        {/* Management Sections */}
        <section className="grid grid-cols-1 lg:grid-cols-3 gap-5 mb-8">
          <div id="subjects" className="bg-white border rounded-2xl p-5">
            <BookOpen className="text-violet-600 mb-3" size={26} />
            <h3 className="font-bold text-blue-950">Subject Management</h3>
            <p className="text-sm text-gray-500 mt-2">
              Organise and maintain subjects available on EduBridge.
            </p>
            <p className="text-2xl font-bold text-blue-950 mt-4">24 Subjects</p>
            <span className="text-xs text-violet-600 font-medium">Management section</span>
          </div>

          <div id="materials" className="bg-white border rounded-2xl p-5">
            <FileText className="text-violet-600 mb-3" size={26} />
            <h3 className="font-bold text-blue-950">Study Materials</h3>
            <p className="text-sm text-gray-500 mt-2">
              Organise notes, PDFs and other learning resources.
            </p>
            <p className="text-2xl font-bold text-blue-950 mt-4">356 Materials</p>
            <span className="text-xs text-violet-600 font-medium">Management section</span>
          </div>

          <div id="quizzes" className="bg-white border rounded-2xl p-5">
            <ClipboardCheck className="text-violet-600 mb-3" size={26} />
            <h3 className="font-bold text-blue-950">Quiz Management</h3>
            <p className="text-sm text-gray-500 mt-2">
              Organise quizzes and monitor online assessments.
            </p>
            <p className="text-2xl font-bold text-blue-950 mt-4">18 Quizzes</p>
            <span className="text-xs text-violet-600 font-medium">Management section</span>
          </div>
        </section>

        {/* Recent Activity */}
        <section className="bg-white border rounded-2xl p-5 mb-8">
          <div className="flex items-center justify-between mb-5">
            <div>
              <h2 className="text-xl font-bold text-blue-950">Recent Activity</h2>
              <p className="text-sm text-gray-500">Latest updates on your platform</p>
            </div>
            <TrendingUp className="text-violet-600" />
          </div>

          <div className="space-y-5">
            {activities.map((activity, index) => (
              <div key={index} className="flex items-start gap-3">
                <div className="w-9 h-9 rounded-full bg-violet-100 text-violet-600 flex items-center justify-center shrink-0">
                  <ArrowUpRight size={18} />
                </div>
                <div className="flex-1">
                  <p className="font-semibold text-sm text-blue-950">{activity.title}</p>
                  <p className="text-xs text-gray-500 mt-1">{activity.detail}</p>
                </div>
                <span className="text-xs text-gray-400 whitespace-nowrap">{activity.time}</span>
              </div>
            ))}
          </div>
        </section>

        <footer className="text-center text-sm text-gray-400 py-4">
          © 2026 EduBridge. Learn. Practice. Grow.
        </footer>

      </main>
    </div>
  );
}

export default AdminDashboard;
