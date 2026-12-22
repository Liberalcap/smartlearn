
function Login() {
  return (
    <div className="min-h-screen flex items-center justify-center bg-slate-50">

      <div className="bg-white p-10 rounded-2xl shadow-lg w-full max-w-md">

        <h1 className="text-3xl font-bold text-blue-950 text-center">
          Welcome Back!
        </h1>

        <p className="text-gray-500 text-center mt-2">
          Login to your EduBridge account
        </p>

        <form className="mt-8 space-y-5">

          <div>
            <label className="block mb-2 font-medium">Email</label>
            <input
              type="email"
              placeholder="Enter your email"
              className="w-full border p-3 rounded-lg outline-none focus:ring-2 focus:ring-violet-500"
            />
          </div>

          <div>
            <label className="block mb-2 font-medium">Password</label>
            <input
              type="password"
              placeholder="Enter your password"
              className="w-full border p-3 rounded-lg outline-none focus:ring-2 focus:ring-violet-500"
            />
          </div>

          <button
            type="button"
            className="w-full bg-violet-600 text-white p-3 rounded-lg font-semibold hover:bg-violet-700"
          >
            Login
          </button>

        </form>

        <p className="text-center text-gray-500 mt-6">
          Don't have an account? <span className="text-violet-600 font-semibold">Register</span>
        </p>

      </div>
    </div>
  );
}

export default Login;
