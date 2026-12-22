
import {
  GraduationCap,
  BookOpen,
  ClipboardCheck,
  TrendingUp,
  ArrowRight,
  Menu
} from "lucide-react";

import { Link } from "react-router-dom";

function Home() {
  return (
    <div className="min-h-screen bg-white">

      {/* NAVBAR */}
      <nav className="flex items-center justify-between px-8 md:px-16 py-5 border-b border-gray-100">

        <Link to="/" className="flex items-center gap-2">
          <div className="bg-blue-900 p-2 rounded-xl">
            <GraduationCap className="text-white" size={28} />
          </div>

          <div>
            <h1 className="text-2xl font-bold text-blue-950">
              EduBridge
            </h1>
            <p className="text-xs text-gray-500">
              Learn. Practice. Grow.
            </p>
          </div>
        </Link>

        <div className="hidden md:flex items-center gap-8">
          <Link to="/" className="text-blue-900 font-semibold">
            Home
          </Link>

          <a href="#features" className="text-gray-600 hover:text-violet-600">
            Features
          </a>

          <a href="#about" className="text-gray-600 hover:text-violet-600">
            About
          </a>
        </div>

        <div className="hidden md:flex gap-3">
          <Link
            to="/login"
            className="px-5 py-2 text-blue-900 font-semibold"
          >
            Login
          </Link>

          <Link
            to="/register"
            className="bg-violet-600 text-white px-6 py-2 rounded-lg hover:bg-violet-700"
          >
            Register
          </Link>
        </div>

        <button className="md:hidden">
          <Menu size={26} />
        </button>

      </nav>

      {/* HERO SECTION */}
      <section className="px-8 md:px-16 py-20 md:py-28 bg-gradient-to-r from-white to-violet-50">

        <div className="max-w-7xl mx-auto grid md:grid-cols-2 gap-12 items-center">

          <div>
            <span className="inline-block bg-violet-100 text-violet-700 px-4 py-2 rounded-full text-sm font-semibold mb-6">
              Your Learning Journey Starts Here
            </span>

            <h1 className="text-5xl md:text-6xl font-bold text-blue-950 leading-tight">
              Learn Smarter.
              <span className="text-violet-600 block">
                Grow Faster.
              </span>
            </h1>

            <p className="text-gray-600 text-lg mt-6 leading-8 max-w-lg">
              Access study materials, practise through online
              quizzes and track your learning progress.
              Everything you need, all in one place.
            </p>

            <div className="flex flex-wrap gap-4 mt-8">

              <Link
                to="/register"
                className="bg-violet-600 text-white px-7 py-4 rounded-xl font-semibold flex items-center gap-2 hover:bg-violet-700"
              >
                Get Started
                <ArrowRight size={20} />
              </Link>

              <a
                href="#features"
                className="border border-gray-300 text-blue-950 px-7 py-4 rounded-xl font-semibold hover:bg-white"
              >
                Explore Features
              </a>

            </div>

            <p className="text-gray-500 text-sm mt-8">
              One platform. Multiple learning opportunities.
            </p>
          </div>

          {/* HERO CARD */}
          <div className="relative flex justify-center">

            <div className="absolute w-80 h-80 bg-violet-200 rounded-full blur-3xl opacity-50"></div>

            <div className="relative bg-white shadow-2xl rounded-3xl p-10 w-full max-w-md border border-violet-100">

              <div className="bg-violet-100 rounded-2xl p-6 text-center">
                <GraduationCap
                  size={90}
                  className="mx-auto text-blue-900"
                />

                <h2 className="text-3xl font-bold text-blue-950 mt-4">
                  EduBridge
                </h2>

                <p className="text-gray-500 mt-2">
                  Learn. Practice. Grow.
                </p>
              </div>

              <div className="grid grid-cols-2 gap-4 mt-6">

                <div className="bg-blue-50 p-4 rounded-xl">
                  <BookOpen className="text-blue-700 mb-2" />
                  <p className="font-semibold text-blue-950">
                    Study Materials
                  </p>
                </div>

                <div className="bg-purple-50 p-4 rounded-xl">
                  <ClipboardCheck className="text-violet-700 mb-2" />
                  <p className="font-semibold text-blue-950">
                    Online Quizzes
                  </p>
                </div>

              </div>

            </div>
          </div>

        </div>
      </section>

      {/* FEATURES SECTION */}
      <section id="features" className="px-8 md:px-16 py-20">

        <div className="text-center max-w-2xl mx-auto">

          <p className="text-violet-600 font-semibold">
            OUR FEATURES
          </p>

          <h2 className="text-4xl font-bold text-blue-950 mt-3">
            Everything You Need to Learn
          </h2>

          <p className="text-gray-500 mt-4">
            Access all your essential learning resources
            through one simple platform.
          </p>

        </div>

        <div className="grid md:grid-cols-3 gap-8 mt-14">

          <FeatureCard
            icon={<BookOpen size={32} />}
            title="Study Materials"
            description="Access subject-wise notes, PDFs and educational resources whenever you need them."
          />

          <FeatureCard
            icon={<ClipboardCheck size={32} />}
            title="Online Quizzes"
            description="Practise your knowledge through online quizzes and test your understanding."
          />

          <FeatureCard
            icon={<TrendingUp size={32} />}
            title="Track Progress"
            description="View your quiz results and monitor your learning performance."
          />

        </div>
      </section>

      {/* ABOUT SECTION */}
      <section id="about" className="bg-blue-950 px-8 md:px-16 py-16 text-center">

        <h2 className="text-3xl font-bold text-white">
          Learning Made Simple with EduBridge
        </h2>

        <p className="text-blue-100 max-w-2xl mx-auto mt-5 leading-8">
          Our goal is to make education more accessible
          and organised by bringing study materials,
          practice activities and progress tracking
          together in one place.
        </p>

        <Link
          to="/register"
          className="inline-block mt-8 bg-white text-blue-950 px-7 py-3 rounded-xl font-semibold hover:bg-violet-100"
        >
          Start Learning
        </Link>

      </section>

      {/* FOOTER */}
      <footer className="px-8 md:px-16 py-8 bg-white">

        <div className="flex flex-col md:flex-row justify-between items-center gap-4">

          <h2 className="text-xl font-bold text-blue-950">
            EduBridge
          </h2>

          <p className="text-gray-500 text-sm">
            © 2026 EduBridge. All Rights Reserved.
          </p>

          <p className="text-violet-600 text-sm font-semibold">
            Learn. Practice. Grow.
          </p>

        </div>

      </footer>

    </div>
  );
}

function FeatureCard({ icon, title, description }) {
  return (
    <div className="border border-gray-100 rounded-2xl p-8 shadow-sm hover:shadow-xl hover:-translate-y-1 transition duration-300">

      <div className="bg-violet-100 text-violet-700 w-16 h-16 rounded-xl flex items-center justify-center">
        {icon}
      </div>

      <h3 className="text-xl font-bold text-blue-950 mt-6">
        {title}
      </h3>

      <p className="text-gray-500 mt-3 leading-7">
        {description}
      </p>

    </div>
  );
}

export default Home;
