
import { useState } from "react";
import { Search, FileText, Download } from "lucide-react";
import StudentSidebar from "../components/StudentSidebar";

const materials = [
  { title: "Java Programming - Unit 1 Notes", subject: "Java Programming", type: "PDF Notes", description: "Introduction to Java, JVM, JDK and programming basics." },
  { title: "Java Programming - Unit 2 Notes", subject: "Java Programming", type: "PDF Notes", description: "Classes, objects, inheritance and polymorphism." },
  { title: "ADBMS - Database Concepts", subject: "Advanced Database Management Systems", type: "PDF Notes", description: "Database architecture and distributed databases." },
  { title: "ADBMS - SQL Practice", subject: "Advanced Database Management Systems", type: "Practice Material", description: "SQL queries, joins and subqueries." },
  { title: "Software Engineering - Unit 1", subject: "Software Engineering", type: "PDF Notes", description: "Introduction to software engineering and SDLC." },
  { title: "HTML and CSS Notes", subject: "Web Development", type: "PDF Notes", description: "HTML elements, CSS properties and responsive design." },
  { title: "Introduction to Data Analytics", subject: "Data Analytics", type: "PDF Notes", description: "Data collection and visualisation." },
  { title: "Statistics Formula Sheet", subject: "Statistics", type: "Reference Sheet", description: "Mean, median, mode and probability formulas." }
];

function StudyMaterials() {
  const [search, setSearch] = useState("");
  const [subject, setSubject] = useState("All Subjects");

  const filtered = materials.filter((m) =>
    (subject === "All Subjects" || m.subject === subject) &&
    (m.title.toLowerCase().includes(search.toLowerCase()) ||
     m.subject.toLowerCase().includes(search.toLowerCase()))
  );

  return (
    <div className="min-h-screen bg-slate-50 flex">
      <StudentSidebar />

      <main className="flex-1 p-6 md:p-10 min-w-0">
        <h2 className="text-3xl font-bold text-blue-950">Study Materials</h2>
        <p className="text-gray-500 mt-2 mb-8">Find notes and learning resources.</p>

        <div className="flex flex-col lg:flex-row gap-4 mb-8">
          <div className="relative flex-1">
            <Search className="absolute left-4 top-3.5 text-gray-400" size={20} />
            <input
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              placeholder="Search study materials..."
              className="w-full bg-white border rounded-xl pl-12 pr-4 py-3 outline-none focus:ring-2 focus:ring-violet-500"
            />
          </div>

          <select
            value={subject}
            onChange={(e) => setSubject(e.target.value)}
            className="bg-white border rounded-xl px-4 py-3"
          >
            {["All Subjects", ...new Set(materials.map((m) => m.subject))].map((s) => (
              <option key={s}>{s}</option>
            ))}
          </select>
        </div>

        <p className="text-gray-500 mb-5">Showing {filtered.length} resources</p>

        <div className="grid sm:grid-cols-2 xl:grid-cols-3 gap-6">
          {filtered.map((m, i) => (
            <div key={i} className="bg-white rounded-2xl p-6 border shadow-sm hover:shadow-lg transition">
              <div className="bg-violet-100 text-violet-700 p-3 rounded-xl w-fit mb-5">
                <FileText size={25} />
              </div>
              <p className="text-sm text-violet-600 font-semibold">{m.subject}</p>
              <h3 className="text-lg font-bold text-blue-950 mt-2">{m.title}</h3>
              <p className="text-xs text-gray-400 mt-2">{m.type}</p>
              <p className="text-gray-500 text-sm mt-3">{m.description}</p>
              <div className="mt-5 bg-amber-50 text-amber-800 text-sm rounded-lg p-3">
                Sample resource. Actual PDF downloads will be added later.
              </div>
            </div>
          ))}
        </div>

        {filtered.length === 0 && <p className="text-gray-500 mt-8">No materials found.</p>}
      </main>
    </div>
  );
}

export default StudyMaterials;
