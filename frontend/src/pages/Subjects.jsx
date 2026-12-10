
import { useState } from "react";
import { BookOpen, Search, ArrowRight, X } from "lucide-react";
import StudentSidebar from "../components/StudentSidebar";

const subjects = [
  { name: "Java Programming", code: "MCA101", description: "Learn Java, OOP and application development.", topics: ["Java Basics", "Classes and Objects", "Inheritance", "Exception Handling"] },
  { name: "Advanced Database Management Systems", code: "MCA102", description: "Learn databases, SQL and database management.", topics: ["DBMS Concepts", "SQL", "Normalization", "Transactions"] },
  { name: "Software Engineering", code: "MCA103", description: "Understand software development and testing.", topics: ["SDLC", "Software Models", "Requirement Analysis", "Testing"] },
  { name: "Web Development", code: "MCA104", description: "Learn modern website development technologies.", topics: ["HTML", "CSS", "JavaScript", "React"] },
  { name: "Data Analytics", code: "MCA105", description: "Learn data analysis and visualisation.", topics: ["Data Fundamentals", "Excel", "Power BI", "Visualisation"] },
  { name: "Statistics", code: "MCA106", description: "Understand statistical methods and probability.", topics: ["Mean", "Median", "Probability", "Correlation"] }
];

function Subjects() {
  const [search, setSearch] = useState("");
  const [selected, setSelected] = useState(null);

  const filtered = subjects.filter((s) =>
    s.name.toLowerCase().includes(search.toLowerCase()) ||
    s.code.toLowerCase().includes(search.toLowerCase())
  );

  return (
    <div className="min-h-screen bg-slate-50 flex">
      <StudentSidebar />

      <main className="flex-1 p-6 md:p-10 min-w-0">
        <h2 className="text-3xl font-bold text-blue-950">My Subjects</h2>
        <p className="text-gray-500 mt-2 mb-8">Explore your subjects and syllabus.</p>

        <div className="relative max-w-md mb-8">
          <Search className="absolute left-4 top-3.5 text-gray-400" size={20} />
          <input
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Search subjects..."
            className="w-full bg-white border rounded-xl pl-12 pr-4 py-3 outline-none focus:ring-2 focus:ring-violet-500"
          />
        </div>

        <p className="text-gray-500 mb-5">{filtered.length} Subjects Available</p>

        <div className="grid sm:grid-cols-2 xl:grid-cols-3 gap-6">
          {filtered.map((s) => (
            <div key={s.code} className="bg-white rounded-2xl p-6 border shadow-sm hover:shadow-lg transition">
              <div className="bg-violet-100 text-violet-700 p-3 rounded-xl w-fit mb-5">
                <BookOpen size={25} />
              </div>
              <p className="text-sm text-violet-600 font-semibold">{s.code}</p>
              <h3 className="text-xl font-bold text-blue-950 mt-2">{s.name}</h3>
              <p className="text-gray-500 text-sm mt-3">{s.description}</p>
              <button onClick={() => setSelected(s)} className="mt-6 flex items-center gap-2 text-violet-600 font-semibold">
                Explore Subject <ArrowRight size={18} />
              </button>
            </div>
          ))}
        </div>

        {filtered.length === 0 && <p className="mt-8 text-gray-500">No subjects found.</p>}
      </main>

      {selected && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center p-4 z-50">
          <div className="bg-white rounded-2xl p-7 w-full max-w-lg relative">
            <button onClick={() => setSelected(null)} className="absolute right-5 top-5">
              <X />
            </button>
            <h2 className="text-2xl font-bold text-blue-950">{selected.name}</h2>
            <p className="text-violet-600 mt-2">{selected.code}</p>
            <p className="text-gray-500 mt-3">{selected.description}</p>
            <h3 className="font-bold mt-6 mb-3">Topics Covered</h3>
            {selected.topics.map((topic, i) => (
              <p key={i} className="bg-slate-50 p-3 rounded-lg mb-2">{i + 1}. {topic}</p>
            ))}
            <button onClick={() => setSelected(null)} className="w-full bg-violet-600 text-white py-3 rounded-xl mt-5">Close</button>
          </div>
        </div>
      )}
    </div>
  );
}

export default Subjects;
