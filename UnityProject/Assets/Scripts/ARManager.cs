using System.Collections;
using System.Collections.Generic;
using UnityEngine;
using UnityEngine.XR.ARFoundation;
using UnityEngine.XR.ARSubsystems;
using UnityEngine.UI;

namespace ARClass
{
    /// <summary>
    /// Main AR Manager that handles ARCore camera, plane detection, and 3D model placement
    /// </summary>
    public class ARManager : MonoBehaviour
    {
        [Header("AR Components")]
        public ARSessionOrigin sessionOrigin;
        public ARCameraManager cameraManager;
        public ARPlaneManager planeManager;
        public ARRaycastManager raycastManager;

        [Header("3D Model Settings")]
        public GameObject[] modelPrefabs; // Preloaded 3D models (Solar System, Heart, Atom)
        public Transform modelContainer;
        
        [Header("UI References")]
        public Text statusText;
        public Button captureButton;
        public Button resetButton;

        [Header("Model Detection")]
        public string currentTopic = "";
        private GameObject currentModel;
        private bool modelPlaced = false;

        private List<ARRaycastHit> hits = new List<ARRaycastHit>();

        void Start()
        {
            // Initialize AR Session
            if (sessionOrigin == null)
                sessionOrigin = FindObjectOfType<ARSessionOrigin>();

            if (cameraManager == null)
                cameraManager = FindObjectOfType<ARCameraManager>();

            if (planeManager == null)
                planeManager = FindObjectOfType<ARPlaneManager>();

            if (raycastManager == null)
                raycastManager = FindObjectOfType<ARRaycastManager>();

            // Setup UI
            if (captureButton != null)
                captureButton.onClick.AddListener(CaptureAndProcessImage);

            if (resetButton != null)
                resetButton.onClick.AddListener(ResetARScene);

            UpdateStatus("Point camera at textbook page");
        }

        void Update()
        {
            // Handle touch input for placing models
            if (Input.touchCount > 0 && !modelPlaced)
            {
                Touch touch = Input.GetTouch(0);
                
                if (touch.phase == TouchPhase.Began)
                {
                    Vector2 touchPosition = touch.position;

                    if (raycastManager.Raycast(touchPosition, hits, TrackableType.PlaneWithinPolygon))
                    {
                        Pose hitPose = hits[0].pose;
                        PlaceModelAtPosition(hitPose.position);
                    }
                }
            }
        }

        /// <summary>
        /// Capture current camera frame and send to Android for OCR processing
        /// </summary>
        public void CaptureAndProcessImage()
        {
            if (cameraManager == null)
            {
                Debug.LogError("ARCameraManager not found!");
                return;
            }

            UpdateStatus("Capturing image...");

            // Send image to Android native plugin for OCR
            AndroidJavaClass unityPlayer = new AndroidJavaClass("com.unity3d.player.UnityPlayer");
            AndroidJavaObject currentActivity = unityPlayer.GetStatic<AndroidJavaObject>("currentActivity");
            AndroidJavaObject bridgeClass = new AndroidJavaObject("com.arclass.app.ARBridge", currentActivity);

            // Capture texture from AR camera
            if (cameraManager.TryAcquireLatestCpuImage(out UnityEngine.XR.ARSubsystems.XRCameraImage image))
            {
                // Convert to texture and send to Android
                bridgeClass.Call("processImage", image.ToString());
                image.Dispose();
            }

            UpdateStatus("Processing image...");
        }

        /// <summary>
        /// Called from Android native plugin when topic is detected via OCR
        /// </summary>
        public void OnTopicDetected(string topicName)
        {
            currentTopic = topicName;
            UpdateStatus($"Topic detected: {topicName}");
            
            // Load corresponding 3D model
            LoadModelForTopic(topicName);
        }

        /// <summary>
        /// Load 3D model based on detected topic
        /// </summary>
        private void LoadModelForTopic(string topic)
        {
            GameObject modelPrefab = null;

            // Map topic names to model prefabs
            switch (topic.ToLower())
            {
                case "solar system":
                case "solar_system":
                    modelPrefab = modelPrefabs.Length > 0 ? modelPrefabs[0] : null;
                    break;
                case "heart":
                case "human heart":
                case "human_heart":
                    modelPrefab = modelPrefabs.Length > 1 ? modelPrefabs[1] : null;
                    break;
                case "atom":
                case "atomic structure":
                    modelPrefab = modelPrefabs.Length > 2 ? modelPrefabs[2] : null;
                    break;
                default:
                    Debug.LogWarning($"No model found for topic: {topic}");
                    UpdateStatus($"Topic '{topic}' not supported yet");
                    return;
            }

            if (modelPrefab != null)
            {
                // Clear existing model
                if (currentModel != null)
                    Destroy(currentModel);

                // Instantiate new model (will be placed via touch)
                currentModel = Instantiate(modelPrefab, modelContainer != null ? modelContainer : transform);
                currentModel.SetActive(false);
                modelPlaced = false;
                
                UpdateStatus($"Model loaded! Tap on detected plane to place");
            }
        }

        /// <summary>
        /// Place 3D model at AR plane position
        /// </summary>
        private void PlaceModelAtPosition(Vector3 position)
        {
            if (currentModel == null) return;

            currentModel.transform.position = position;
            currentModel.transform.rotation = Quaternion.identity;
            currentModel.SetActive(true);
            modelPlaced = true;

            UpdateStatus("Model placed! Use gestures to interact");
            
            // Start Text-to-Speech narration
            StartCoroutine(PlayNarration(currentTopic));
        }

        /// <summary>
        /// Request TTS narration from Android
        /// </summary>
        private IEnumerator PlayNarration(string topic)
        {
            yield return new WaitForSeconds(0.5f);

            AndroidJavaClass unityPlayer = new AndroidJavaClass("com.unity3d.player.UnityPlayer");
            AndroidJavaObject currentActivity = unityPlayer.GetStatic<AndroidJavaObject>("currentActivity");
            AndroidJavaObject bridgeClass = new AndroidJavaObject("com.arclass.app.ARBridge", currentActivity);

            bridgeClass.Call("playNarration", topic);
        }

        /// <summary>
        /// Reset AR scene and clear models
        /// </summary>
        public void ResetARScene()
        {
            if (currentModel != null)
            {
                Destroy(currentModel);
                currentModel = null;
            }

            modelPlaced = false;
            currentTopic = "";
            UpdateStatus("AR Scene reset. Ready to scan again.");
        }

        private void UpdateStatus(string message)
        {
            if (statusText != null)
                statusText.text = message;

            Debug.Log($"[ARManager] {message}");
        }

        /// <summary>
        /// Enable/disable plane visualization
        /// </summary>
        public void TogglePlaneVisualization(bool enable)
        {
            if (planeManager != null)
            {
                foreach (var plane in planeManager.trackables)
                {
                    plane.gameObject.SetActive(enable);
                }
            }
        }
    }
}

