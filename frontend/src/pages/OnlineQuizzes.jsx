
import { useState } from "react";
import {
  ClipboardCheck, Clock, Trophy, ArrowLeft, ArrowRight,
  CheckCircle, XCircle, AlertCircle
} from "lucide-react";
import StudentSidebar from "../components/StudentSidebar";
import { getQuizResults, saveQuizResult } from "../utils/resultsStorage";

const initialQuizzes = [
  {
    id: 1,
    title: "Java Programming Fundamentals",
    subject: "Java Programming",
    duration: "10 minutes",
    questions: [
      { question: "Which keyword creates a class in Java?", options: ["function", "class", "define", "struct"], answer: "class" },
      { question: "Which is the entry point of a Java program?", options: ["start()", "run()", "main()", "init()"], answer: "main()" },
      { question: "Which is not a primitive Java data type?", options: ["int", "char", "boolean", "String"], answer: "String" },
      { question: "Which keyword is used for inheritance?", options: ["implements", "extends", "inherits", "super"], answer: "extends" },
      { question: "Which symbol ends a Java statement?", options: [".", ":", ";", ","], answer: ";" }
    ]
  },
  {
    id: 2,
    title: "Database Management Basics",
    subject: "Advanced Database Management Systems",
    duration: "10 minutes",
    questions: [
      { question: "What does DBMS stand for?", options: ["Data Backup Management System", "Database Management System", "Digital Base Management Software", "Data Building Management System"], answer: "Database Management System" },
      { question: "Which language queries relational databases?", options: ["HTML", "CSS", "SQL", "Java"], answer: "SQL" },
      { question: "Which key uniquely identifies a record?", options: ["Foreign Key", "Primary Key", "Alternate Key", "Composite Key"], answer: "Primary Key" },
      { question: "Which SQL command retrieves data?", options: ["INSERT", "UPDATE", "DELETE", "SELECT"], answer: "SELECT" },
      { question: "What does SQL stand for?", options: ["Structured Query Language", "Simple Question Language", "System Query Logic", "Structured Question List"], answer: "Structured Query Language" }
    ]
  }
];

function OnlineQuizzes() {
  const [quizzes] = useState(() => {
    const results = getQuizResults();
    return initialQuizzes.map((quiz) => ({
      ...quiz,
      attempts: results.filter((r) => r.quizId === quiz.id).length
    }));
  });

  const [activeQuiz, setActiveQuiz] = useState(null);
  const [current, setCurrent] = useState(0);
  const [answers, setAnswers] = useState({});
  const [submitted, setSubmitted] = useState(false);
  const [warning, setWarning] = useState("");

  const startQuiz = (quiz) => {
    setActiveQuiz(quiz);
    setCurrent(0);
    setAnswers({});
    setSubmitted(false);
    setWarning("");
  };

  const score = activeQuiz
    ? activeQuiz.questions.filter((q, i) => answers[i] === q.answer).length
    : 0;

  const handleSubmit = () => {
    const unanswered = activeQuiz.questions.findIndex((q, i) => !answers[i]);

    if (unanswered !== -1) {
      setCurrent(unanswered);
      setWarning(`You haven't answered Question ${unanswered + 1}. Please answer it before submitting.`);
      return;
    }

    const total = activeQuiz.questions.length;

    saveQuizResult({
      quizId: activeQuiz.id,
      quiz: activeQuiz.title,
      subject: activeQuiz.subject,
      score,
      total,
      percentage: Math.round((score / total) * 100),
      date: new Date().toLocaleDateString("en-IN")
    });

    setSubmitted(true);
    setWarning("");
  };

  return (
    <div className="min-h-screen bg-slate-50 flex">
      <StudentSidebar />

      <main className="flex-1 p-6 md:p-10 min-w-0">
        {!activeQuiz && (
          <>
            <h2 className="text-3xl font-bold text-blue-950">Online Quizzes</h2>
            <p className="text-gray-500 mt-2 mb-8">Test your knowledge and improve your learning.</p>

            <div className="bg-gradient-to-r from-blue-950 to-violet-700 rounded-2xl p-8 text-white mb-8">
              <h2 className="text-2xl font-bold">Ready to Test Yourself?</h2>
              <p className="text-blue-100 mt-2">Choose a quiz and check your performance.</p>
            </div>

            <div className="grid md:grid-cols-2 xl:grid-cols-3 gap-6">
              {quizzes.map((quiz) => (
                <div key={quiz.id} className="bg-white rounded-2xl p-6 border shadow-sm">
                  <div className="bg-violet-100 text-violet-700 p-3 rounded-xl w-fit mb-5">
                    <ClipboardCheck size={26} />
                  </div>
                  <p className="text-sm text-violet-600 font-semibold">{quiz.subject}</p>
                  <h3 className="text-xl font-bold text-blue-950 mt-2">{quiz.title}</h3>
                  <div className="flex flex-wrap gap-4 text-sm text-gray-500 mt-5">
                    <span>{quiz.questions.length} Questions</span>
                    <span><Clock size={14} className="inline" /> {quiz.duration}</span>
                    <span><Trophy size={14} className="inline" /> {quiz.attempts} Attempts</span>
                  </div>
                  <button onClick={() => startQuiz(quiz)} className="w-full mt-6 bg-violet-600 text-white py-3 rounded-xl font-semibold hover:bg-violet-700">
                    Start Quiz
                  </button>
                </div>
              ))}
            </div>
          </>
        )}

        {activeQuiz && !submitted && (
          <>
            <button onClick={() => setActiveQuiz(null)} className="flex items-center gap-2 text-violet-600 font-semibold mb-7">
              <ArrowLeft size={18} /> Back to Quizzes
            </button>

            <div className="bg-white rounded-2xl p-6 md:p-8 border shadow-sm max-w-3xl">
              <p className="text-sm text-violet-600 font-semibold">{activeQuiz.subject}</p>
              <div className="flex justify-between mt-2 mb-6 gap-3">
                <h2 className="text-xl font-bold text-blue-950">{activeQuiz.title}</h2>
                <span>{current + 1}/{activeQuiz.questions.length}</span>
              </div>

              <div className="w-full bg-gray-200 h-2 rounded-full mb-8">
                <div className="bg-violet-600 h-2 rounded-full" style={{ width: `${((current + 1) / activeQuiz.questions.length) * 100}%` }} />
              </div>

              {warning && (
                <div className="flex gap-3 bg-red-50 border border-red-200 text-red-700 p-4 rounded-xl mb-6">
                  <AlertCircle size={21} />
                  <p className="text-sm">{warning}</p>
                </div>
              )}

              <h3 className="text-lg font-bold text-blue-950 mb-6">
                Question {current + 1}: {activeQuiz.questions[current].question}
              </h3>

              <div className="space-y-3">
                {activeQuiz.questions[current].options.map((option, i) => (
                  <button
                    key={i}
                    onClick={() => {
                      setAnswers({ ...answers, [current]: option });
                      setWarning("");
                    }}
                    className={`w-full text-left p-4 rounded-xl border ${
                      answers[current] === option
                        ? "border-violet-600 bg-violet-50 text-violet-800"
                        : "border-gray-200 hover:border-violet-400"
                    }`}
                  >
                    <strong className="mr-3">{String.fromCharCode(65 + i)}.</strong>
                    {option}
                  </button>
                ))}
              </div>

              <div className="flex justify-between mt-8 gap-3">
                <button
                  disabled={current === 0}
                  onClick={() => { setCurrent(current - 1); setWarning(""); }}
                  className="px-5 py-3 border rounded-xl disabled:opacity-40"
                >
                  <ArrowLeft size={18} className="inline" /> Previous
                </button>

                {current < activeQuiz.questions.length - 1 ? (
                  <button onClick={() => { setCurrent(current + 1); setWarning(""); }} className="px-5 py-3 bg-violet-600 text-white rounded-xl">
                    Next <ArrowRight size={18} className="inline" />
                  </button>
                ) : (
                  <button onClick={handleSubmit} className="px-5 py-3 bg-green-600 text-white rounded-xl font-semibold">
                    Submit Quiz
                  </button>
                )}
              </div>

              <p className="text-sm text-gray-500 mt-6">
                Answered: {Object.keys(answers).length} of {activeQuiz.questions.length}
              </p>

              <div className="flex gap-2 mt-4 flex-wrap">
                {activeQuiz.questions.map((q, i) => (
                  <button key={i} onClick={() => { setCurrent(i); setWarning(""); }}
                    className={`w-9 h-9 rounded-lg text-sm ${
                      current === i ? "bg-violet-600 text-white" :
                      answers[i] ? "bg-green-100 text-green-700" : "bg-gray-100 text-gray-600"
                    }`}
                  >
                    {i + 1}
                  </button>
                ))}
              </div>
            </div>
          </>
        )}

        {activeQuiz && submitted && (
          <div className="bg-white rounded-2xl p-8 max-w-2xl border shadow-sm">
            <div className="text-center">
              <Trophy size={45} className="mx-auto text-violet-600" />
              <h2 className="text-3xl font-bold text-blue-950 mt-5">Quiz Completed!</h2>
              <p className="text-gray-500 mt-2">{activeQuiz.title}</p>
              <p className="text-5xl font-bold text-violet-700 mt-8">{score}/{activeQuiz.questions.length}</p>
              <p className="text-lg font-semibold mt-3">{Math.round(score / activeQuiz.questions.length * 100)}%</p>
            </div>

            <div className="grid grid-cols-2 gap-4 mt-7">
              <div className="bg-green-50 p-4 rounded-xl text-center">
                <CheckCircle className="mx-auto text-green-600" />
                <p className="text-2xl font-bold text-green-700">{score}</p>
                <p className="text-sm text-gray-500">Correct</p>
              </div>
              <div className="bg-red-50 p-4 rounded-xl text-center">
                <XCircle className="mx-auto text-red-600" />
                <p className="text-2xl font-bold text-red-700">{activeQuiz.questions.length - score}</p>
                <p className="text-sm text-gray-500">Incorrect</p>
              </div>
            </div>

            <button onClick={() => { setActiveQuiz(null); setAnswers({}); setSubmitted(false); }} className="w-full mt-8 bg-violet-600 text-white py-3 rounded-xl">
              All Quizzes
            </button>
          </div>
        )}
      </main>
    </div>
  );
}

export default OnlineQuizzes;
