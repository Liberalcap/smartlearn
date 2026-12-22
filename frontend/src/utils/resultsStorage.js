
const STORAGE_KEY = "edubridge_quiz_results";

export function getQuizResults() {
  try {
    return JSON.parse(localStorage.getItem(STORAGE_KEY)) || [];
  } catch {
    return [];
  }
}

export function saveQuizResult(result) {
  const existingResults = getQuizResults();

  const updatedResults = [
    ...existingResults,
    { ...result, id: Date.now() }
  ];

  localStorage.setItem(STORAGE_KEY, JSON.stringify(updatedResults));

  return updatedResults;
}
