using UnityEngine;
using UnityEngine.XR.ARFoundation;

namespace ARClass
{
    /// <summary>
    /// Manages AR Session lifecycle and initialization
    /// </summary>
    public class ARSessionManager : MonoBehaviour
    {
        [Header("AR Components")]
        public ARSession arSession;
        public ARSessionOrigin sessionOrigin;

        void Start()
        {
            InitializeARSession();
        }

        private void InitializeARSession()
        {
            if (arSession == null)
                arSession = FindObjectOfType<ARSession>();

            if (arSession == null)
            {
                Debug.LogError("ARSession not found! Please add AR Session component to scene.");
                return;
            }

            // Check ARCore availability
            if (ARSession.state == ARSessionState.Unsupported)
            {
                Debug.LogError("ARCore is not supported on this device!");
                return;
            }

            // Initialize session
            if (ARSession.state == ARSessionState.None || ARSession.state == ARSessionState.CheckingAvailability)
            {
                ARSession.Install();
            }
        }

        void OnApplicationPause(bool pauseStatus)
        {
            if (arSession != null)
            {
                if (pauseStatus)
                {
                    arSession.enabled = false;
                }
                else
                {
                    arSession.enabled = true;
                }
            }
        }
    }
}

