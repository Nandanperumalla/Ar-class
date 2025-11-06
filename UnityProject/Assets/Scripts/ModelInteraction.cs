using UnityEngine;

namespace ARClass
{
    /// <summary>
    /// Handles user interactions with 3D models (rotate, zoom, scale)
    /// </summary>
    public class ModelInteraction : MonoBehaviour
    {
        [Header("Interaction Settings")]
        public float rotationSpeed = 50f;
        public float zoomSpeed = 0.5f;
        public float minScale = 0.5f;
        public float maxScale = 2.0f;

        private Vector3 initialScale;
        private bool isRotating = false;
        private bool isZooming = false;
        private Vector2 lastTouchPosition;

        void Start()
        {
            initialScale = transform.localScale;
        }

        void Update()
        {
            HandleTouchInput();
        }

        private void HandleTouchInput()
        {
            if (Input.touchCount == 1)
            {
                Touch touch = Input.GetTouch(0);

                // Single touch: Rotate
                if (touch.phase == TouchPhase.Began)
                {
                    isRotating = true;
                    lastTouchPosition = touch.position;
                }
                else if (touch.phase == TouchPhase.Moved && isRotating)
                {
                    Vector2 deltaPosition = touch.position - lastTouchPosition;
                    RotateModel(deltaPosition);
                    lastTouchPosition = touch.position;
                }
                else if (touch.phase == TouchPhase.Ended)
                {
                    isRotating = false;
                }
            }
            else if (Input.touchCount == 2)
            {
                // Two touches: Pinch to zoom
                Touch touch1 = Input.GetTouch(0);
                Touch touch2 = Input.GetTouch(1);

                if (touch1.phase == TouchPhase.Began || touch2.phase == TouchPhase.Began)
                {
                    isZooming = true;
                }
                else if (touch1.phase == TouchPhase.Moved || touch2.phase == TouchPhase.Moved)
                {
                    ZoomModel(touch1, touch2);
                }
                else if (touch1.phase == TouchPhase.Ended || touch2.phase == TouchPhase.Ended)
                {
                    isZooming = false;
                }
            }
        }

        private void RotateModel(Vector2 deltaPosition)
        {
            // Rotate around Y axis (horizontal swipe)
            float rotationY = -deltaPosition.x * rotationSpeed * Time.deltaTime;
            
            // Rotate around X axis (vertical swipe)
            float rotationX = deltaPosition.y * rotationSpeed * Time.deltaTime;

            transform.Rotate(rotationX, rotationY, 0, Space.World);
        }

        private void ZoomModel(Touch touch1, Touch touch2)
        {
            Vector2 touch1PrevPos = touch1.position - touch1.deltaPosition;
            Vector2 touch2PrevPos = touch2.position - touch2.deltaPosition;

            float prevMagnitude = (touch1PrevPos - touch2PrevPos).magnitude;
            float currentMagnitude = (touch1.position - touch2.position).magnitude;

            float difference = currentMagnitude - prevMagnitude;
            float scaleFactor = 1f + (difference * zoomSpeed * Time.deltaTime);

            Vector3 newScale = transform.localScale * scaleFactor;
            newScale = Vector3.ClampMagnitude(newScale, maxScale * initialScale.magnitude);
            
            if (newScale.magnitude >= minScale * initialScale.magnitude)
            {
                transform.localScale = newScale;
            }
        }

        /// <summary>
        /// Reset model rotation and scale
        /// </summary>
        public void ResetTransform()
        {
            transform.localScale = initialScale;
            transform.rotation = Quaternion.identity;
        }
    }
}

