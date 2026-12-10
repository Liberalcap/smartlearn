
import {
  BookOpen, FileText, ClipboardCheck, Trophy,
  Bell, User, TrendingUp, ArrowRight
} from "lucide-react";

import { Link } from "react-router-dom";
import StudentSidebar from "../components/StudentSidebar";

function StudentDashboard() {
  return (
    <div className="min-h-screen bg-slate-50 flex">
      <StudentSidebar />

      <main className="flex-1 p-6 md:p-10 min-w-0">

        <div className="flex justify-between items-center mb-10">
          <div>
            <h2 className="text-3xl font-bold text-blue-950">
              Student Dashboard
            </h2>
            <p className="text-gray-500 mt-2">
              Welcome back! Here's your learning overview.
            </p>
          </div>

          <div className="flex items-center gap-4">
            <Bell className="text-gray-500" />
            <div className="bg-violet-100 p-3 rounded-full">
              <User className="text-violet-700" />
            </div>
          </div>
        </div>

        <div className="bg-gradient-to-r from-blue-950 to-violet-700 rounded-2xl p-8 text-white mb-8">
          <h2 className="text-2xl font-bold">Hello, Student! 👋</h2>
          <p className="text-blue-100 mt-2">
            Keep learning, keep practising and achieve your goals.
          </p>
          <p className="text-sm text-blue-200 mt-5">
            Your learning journey continues with EduBridge.
          </p>
        </div>

        <div className="grid sm:grid-cols-2 lg:grid-cols-4 gap-5 mb-10">
          <StatCard icon={<BookOpen />} title="My Subjects" value="6" color="bg-blue-100 text-blue-700" />
          <StatCard icon={<FileText />} title="Study Materials" value="24" color="bg-purple-100 text-purple-700" />
          <StatCard icon={<ClipboardCheck />} title="Available Quizzes" value="8" color="bg-green-100 text-green-700" />
          <StatCard icon={<Trophy />} title="Quizzes Completed" value="5" color="bg-orange-100 text-orange-700" />
        </div>

        <h2 className="text-2xl font-bold text-blue-950 mb-5">
          Quick Access
        </h2>

        <div className="grid md:grid-cols-3 gap-5 mb-10">
          <QuickCard to="/subjects" icon={<BookOpen />} title="Explore Subjects" description="View your available subjects and syllabus." />
          <QuickCard to="/study-materials" icon={<FileText />} title="Study Materials" description="Access notes, PDFs and learning resources." />
          <QuickCard to="/online-quizzes" icon={<ClipboardCheck />} title="Attempt Quiz" description="Test your knowledge with online quizzes." />
        </div>

        <div className="bg-white rounded-2xl p-6 shadow-sm border border-gray-100">
          <div className="flex justify-between items-center mb-6">
            <h2 className="text-xl font-bold text-blue-950">Recent Activity</h2>
            <TrendingUp className="text-violet-600" />
          </div>

          <Activity title="Java Programming" description="Study material viewed" />
          <Activity title="Database Management" description="Quiz completed" />
          <Activity title="Web Development" description="Study material viewed" />
        </div>
      </main>
    </div>
  );
}

function StatCard({ icon, title, value, color }) {
  return (
    <div className="bg-white p-6 rounded-2xl shadow-sm border border-gray-100">
      <div className={`${color} w-12 h-12 rounded-xl flex items-center justify-center`}>
        {icon}
      </div>
      <h3 className="text-gray-500 mt-5">{title}</h3>
      <p className="text-3xl font-bold text-blue-950 mt-1">{value}</p>
    </div>
  );
}

function QuickCard({ to, icon, title, description }) {
  return (
    <Link to={to} className="block bg-white p-6 rounded-2xl border border-gray-100 shadow-sm hover:shadow-lg transition">
      <div className="text-violet-600 mb-4">{icon}</div>
      <h3 className="text-lg font-bold text-blue-950">{title}</h3>
      <p className="text-gray-500 text-sm mt-2">{description}</p>
      <div className="flex items-center gap-2 text-violet-600 font-semibold text-sm mt-5">
        Explore <ArrowRight size={16} />
      </div>
    </Link>
  );
}

function Activity({ title, description }) {
  return (
    <div className="border-b border-gray-100 pb-4 mb-5">
      <h3 className="font-semibold text-blue-950">{title}</h3>
      <p className="text-sm text-gray-500 mt-1">{description}</p>
    </div>
  );
}

export default StudentDashboard;
