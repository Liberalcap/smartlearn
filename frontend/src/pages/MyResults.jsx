
import { useState } from "react";
import {
  ClipboardCheck, TrendingUp, Trophy, Award,
  CheckCircle, XCircle
} from "lucide-react";
import { Link } from "react-router-dom";
import StudentSidebar from "../components/StudentSidebar";
import { getQuizResults } from "../utils/resultsStorage";

function MyResults() {
  const [results] = useState(() => getQuizResults());

  const totalAttempts = results.length;

  const averageScore = totalAttempts
    ? Math.round(results.reduce((sum, r) => sum + r.percentage, 0) / totalAttempts)
    : 0;

  const highestScore = totalAttempts
    ? Math.max(...results.map((r) => r.percentage))
    : 0;

  const correct = results.reduce((sum, r) => sum + r.score, 0);
  const incorrect = results.reduce((sum, r) => sum + r.total - r.score, 0);

  return (
    <div className="min-h-screen bg-slate-50 flex">
      <StudentSidebar />

      <main className="flex-1 p-6 md:p-10 min-w-0">
        <h2 className="text-3xl font-bold text-blue-950">My Results</h2>
        <p className="text-gray-500 mt-2 mb-8">Track your quiz performance and learning progress.</p>

        <div className="grid sm:grid-cols-2 xl:grid-cols-4 gap-5 mb-10">
          <Stat icon={<ClipboardCheck />} title="Total Attempts" value={totalAttempts} />
          <Stat icon={<TrendingUp />} title="Average Score" value={`${averageScore}%`} />
          <Stat icon={<Award />} title="Highest Score" value={`${highestScore}%`} />
          <Stat icon={<Trophy />} title="Correct Answers" value={correct} />
        </div>

        <div className="bg-gradient-to-r from-blue-950 to-violet-700 rounded-2xl p-7 text-white mb-10">
          <h3 className="text-xl font-bold">Your Learning Performance</h3>
          <p className="text-blue-100 mt-2">
            {correct} correct answers and {incorrect} incorrect answers.
          </p>
          <div className="flex justify-between text-sm mt-6 mb-2">
            <span>Average Performance</span>
            <span>{averageScore}%</span>
          </div>
          <div className="w-full bg-white/20 h-3 rounded-full">
            <div className="bg-white h-3 rounded-full" style={{ width: `${averageScore}%` }} />
          </div>
        </div>

        <div className="bg-white rounded-2xl border shadow-sm p-6">
          <h3 className="text-xl font-bold text-blue-950 mb-6">Quiz History</h3>

          {results.length === 0 ? (
            <div className="text-center py-12">
              <ClipboardCheck size={42} className="mx-auto text-gray-400 mb-3" />
              <h3 className="font-bold text-blue-950">No Quiz Attempts Yet</h3>
              <p className="text-gray-500 mt-2">Attempt your first quiz to see your results here.</p>
              <Link to="/online-quizzes" className="inline-block mt-5 bg-violet-600 text-white px-6 py-3 rounded-xl">
                Explore Quizzes
              </Link>
            </div>
          ) : (
            <div className="space-y-5">
              {results.slice().reverse().map((result) => (
                <div key={result.id} className="border rounded-xl p-5">
                  <div className="flex flex-col md:flex-row md:justify-between md:items-center gap-4">
                    <div>
                      <h4 className="font-bold text-blue-950">{result.quiz}</h4>
                      <p className="text-sm text-violet-600 mt-1">{result.subject}</p>
                      <p className="text-xs text-gray-400 mt-2">Attempted on {result.date}</p>
                    </div>
                    <div className="flex items-center gap-6">
                      <div className="text-center">
                        <p className="text-2xl font-bold">{result.score}/{result.total}</p>
                        <p className="text-xs text-gray-500">Score</p>
                      </div>
                      <div className="text-center">
                        <p className="text-2xl font-bold text-violet-700">{result.percentage}%</p>
                        <p className="text-xs text-gray-500">Percentage</p>
                      </div>
                      <span className={`text-xs font-semibold px-3 py-2 rounded-full ${
                        result.percentage >= 60 ? "bg-green-100 text-green-700" : "bg-red-100 text-red-700"
                      }`}>
                        {result.percentage >= 60 ? "Passed" : "Needs Improvement"}
                      </span>
                    </div>
                  </div>
                  <div className="flex gap-5 mt-5 text-sm">
                    <span className="flex items-center gap-2 text-green-600">
                      <CheckCircle size={16} /> {result.score} Correct
                    </span>
                    <span className="flex items-center gap-2 text-red-600">
                      <XCircle size={16} /> {result.total - result.score} Incorrect
                    </span>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </main>
    </div>
  );
}

function Stat({ icon, title, value }) {
  return (
    <div className="bg-white p-6 rounded-2xl border shadow-sm">
      <div className="bg-violet-100 text-violet-700 w-12 h-12 rounded-xl flex items-center justify-center">
        {icon}
      </div>
      <p className="text-gray-500 mt-5">{title}</p>
      <p className="text-3xl font-bold text-blue-950 mt-1">{value}</p>
    </div>
  );
}

export default MyResults;
