
function Register() {
  return (
    <div className="min-h-screen flex items-center justify-center bg-slate-50">

      <div className="bg-white p-10 rounded-2xl shadow-lg w-full max-w-md">

        <h1 className="text-3xl font-bold text-blue-950 text-center">
          Create Account
        </h1>

        <p className="text-gray-500 text-center mt-2">
          Join EduBridge and start learning
        </p>

        <form className="mt-8 space-y-4">

          <input
            type="text"
            placeholder="Full Name"
            className="w-full border p-3 rounded-lg"
          />

          <input
            type="email"
            placeholder="Email Address"
            className="w-full border p-3 rounded-lg"
          />

          <input
            type="password"
            placeholder="Create Password"
            className="w-full border p-3 rounded-lg"
          />

          <select className="w-full border p-3 rounded-lg">
            <option value="">Select Role</option>
            <option value="student">Student</option>
            <option value="faculty">Faculty</option>
          </select>

          <button
            type="button"
            className="w-full bg-violet-600 text-white p-3 rounded-lg font-semibold hover:bg-violet-700"
          >
            Create Account
          </button>

        </form>

      </div>
    </div>
  );
}

export default Register;
