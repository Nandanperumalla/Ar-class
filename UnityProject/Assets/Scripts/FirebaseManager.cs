using System.Collections;
using UnityEngine;
using Firebase;
using Firebase.Firestore;
using Firebase.Extensions;

namespace ARClass
{
    /// <summary>
    /// Unity Firebase Firestore integration
    /// Note: Requires Firebase Unity SDK
    /// </summary>
    public class FirebaseManager : MonoBehaviour
    {
        private FirebaseFirestore db;

        void Start()
        {
            InitializeFirebase();
        }

        private void InitializeFirebase()
        {
            FirebaseApp.CheckAndFixDependenciesAsync().ContinueWithOnMainThread(task => {
                var dependencyStatus = task.Result;
                if (dependencyStatus == DependencyStatus.Available)
                {
                    db = FirebaseFirestore.DefaultInstance;
                    Debug.Log("Firebase initialized successfully");
                }
                else
                {
                    Debug.LogError($"Could not resolve all Firebase dependencies: {dependencyStatus}");
                }
            });
        }

        /// <summary>
        /// Get topic data from Firestore
        /// </summary>
        public void GetTopic(string topicId, System.Action<DocumentSnapshot> onComplete)
        {
            if (db == null)
            {
                Debug.LogError("Firebase not initialized");
                return;
            }

            db.Collection("topics").Document(topicId).GetSnapshotAsync()
                .ContinueWithOnMainThread(task =>
                {
                    if (task.IsCompletedSuccessfully)
                    {
                        DocumentSnapshot snapshot = task.Result;
                        onComplete?.Invoke(snapshot);
                    }
                    else
                    {
                        Debug.LogError($"Error getting topic: {task.Exception}");
                        onComplete?.Invoke(null);
                    }
                });
        }

        /// <summary>
        /// Save quiz result to Firestore
        /// </summary>
        public void SaveQuizResult(string topicId, int score, int totalQuestions)
        {
            if (db == null) return;

            Dictionary<string, object> result = new Dictionary<string, object>
            {
                { "topic_id", topicId },
                { "score", score },
                { "total_questions", totalQuestions },
                { "percentage", (score * 100) / totalQuestions },
                { "timestamp", Timestamp.GetCurrentTimestamp() }
            };

            db.Collection("quiz_results").AddAsync(result)
                .ContinueWithOnMainThread(task =>
                {
                    if (task.IsCompletedSuccessfully)
                    {
                        Debug.Log("Quiz result saved successfully");
                    }
                    else
                    {
                        Debug.LogError($"Error saving quiz result: {task.Exception}");
                    }
                });
        }
    }
}

