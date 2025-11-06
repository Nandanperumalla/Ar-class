using System.Collections;
using UnityEngine;
using UnityEngine.UI;
using UnityEngine.Networking;
using System;

namespace ARClass
{
    /// <summary>
    /// Manages quiz functionality within Unity (if needed)
    /// Most quiz logic is handled in Android, but this can be used for in-AR quizzes
    /// </summary>
    public class QuizManager : MonoBehaviour
    {
        [Header("Quiz UI")]
        public GameObject quizPanel;
        public Text questionText;
        public Button[] optionButtons;
        public Text scoreText;

        private int currentQuestionIndex = 0;
        private int score = 0;
        private QuizData currentQuiz;

        public void StartQuiz(string topicId)
        {
            // Load quiz from Firebase via Android bridge
            StartCoroutine(LoadQuizFromFirebase(topicId));
        }

        private IEnumerator LoadQuizFromFirebase(string topicId)
        {
            // Call Android native code to fetch quiz
            AndroidJavaClass unityPlayer = new AndroidJavaClass("com.unity3d.player.UnityPlayer");
            AndroidJavaObject currentActivity = unityPlayer.GetStatic<AndroidJavaObject>("currentActivity");
            AndroidJavaObject firestoreHelper = new AndroidJavaObject("com.arclass.app.FirestoreHelper", currentActivity);

            // Get quiz JSON string from Android
            string quizJson = firestoreHelper.Call<string>("getQuizJSON", topicId);

            if (!string.IsNullOrEmpty(quizJson))
            {
                currentQuiz = JsonUtility.FromJson<QuizData>(quizJson);
                DisplayQuestion(0);
                quizPanel.SetActive(true);
            }
            else
            {
                Debug.LogError("Failed to load quiz");
            }

            yield return null;
        }

        private void DisplayQuestion(int index)
        {
            if (currentQuiz == null || index >= currentQuiz.questions.Length)
            {
                EndQuiz();
                return;
            }

            QuestionData question = currentQuiz.questions[index];
            questionText.text = question.question;

            for (int i = 0; i < optionButtons.Length && i < question.options.Length; i++)
            {
                optionButtons[i].GetComponentInChildren<Text>().text = question.options[i];
                int optionIndex = i;
                optionButtons[i].onClick.RemoveAllListeners();
                optionButtons[i].onClick.AddListener(() => OnOptionSelected(optionIndex, question.correctAnswer));
            }

            currentQuestionIndex = index;
        }

        private void OnOptionSelected(int selectedIndex, int correctAnswer)
        {
            if (selectedIndex == correctAnswer)
            {
                score++;
            }

            currentQuestionIndex++;
            DisplayQuestion(currentQuestionIndex);
        }

        private void EndQuiz()
        {
            quizPanel.SetActive(false);
            scoreText.text = $"Score: {score}/{currentQuiz.questions.Length}";
            
            // Send result to Android
            AndroidJavaClass unityPlayer = new AndroidJavaClass("com.unity3d.player.UnityPlayer");
            AndroidJavaObject currentActivity = unityPlayer.GetStatic<AndroidJavaObject>("currentActivity");
            AndroidJavaObject firestoreHelper = new AndroidJavaObject("com.arclass.app.FirestoreHelper", currentActivity);
            firestoreHelper.Call("saveQuizResult", currentQuiz.topicId, score, currentQuiz.questions.Length);
        }
    }

    [Serializable]
    public class QuizData
    {
        public string topicId;
        public QuestionData[] questions;
    }

    [Serializable]
    public class QuestionData
    {
        public string question;
        public string[] options;
        public int correctAnswer;
    }
}

