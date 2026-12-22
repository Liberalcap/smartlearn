
import {
  GraduationCap, LayoutDashboard, BookOpen,
  FileText, ClipboardCheck, Trophy, LogOut
} from "lucide-react";
import { Link, useLocation } from "react-router-dom";

function StudentSidebar() {
  const location = useLocation();

  const links = [
    { name: "Dashboard", path: "/student-dashboard", icon: LayoutDashboard },
    { name: "My Subjects", path: "/subjects", icon: BookOpen },
    { name: "Study Materials", path: "/study-materials", icon: FileText },
    { name: "Online Quizzes", path: "/online-quizzes", icon: ClipboardCheck },
    { name: "My Results", path: "/my-results", icon: Trophy }
  ];

  return (
    <aside className="w-64 min-h-screen bg-blue-950 text-white p-6 hidden md:block shrink-0">
      <div className="flex items-center gap-3 mb-12">
        <GraduationCap size={35} />
        <div>
          <h1 className="text-2xl font-bold">EduBridge</h1>
          <p className="text-xs text-blue-200">Learn. Practice. Grow.</p>
        </div>
      </div>

      <nav className="space-y-3">
        {links.map((link) => {
          const Icon = link.icon;
          const active = location.pathname === link.path;

          return (
            <Link
              key={link.path}
              to={link.path}
              className={`flex items-center gap-3 p-3 rounded-xl transition ${
                active
                  ? "bg-violet-600 text-white"
                  : "text-blue-200 hover:bg-blue-900"
              }`}
            >
              <Icon size={20} />
              {link.name}
            </Link>
          );
        })}
      </nav>

      <div className="mt-20">
        <Link to="/" className="flex items-center gap-3 p-3 text-blue-200 hover:bg-blue-900 rounded-xl">
          <LogOut size={20} />
          Back to Home
        </Link>
      </div>
    </aside>
  );
}

export default StudentSidebar;
