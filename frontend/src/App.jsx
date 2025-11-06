import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import EnhancedUploadScreen from './screens/EnhancedUploadScreen';
import EnhancedScenePreview from './screens/EnhancedScenePreview';
import EnhancedChecklistScreen from './screens/EnhancedChecklistScreen';
import EditorScreen from './screens/EditorScreen';
import './App.css';

function App() {
  return (
    <Router>
      <div className="app">
        <Routes>
          <Route path="/" element={<EnhancedUploadScreen />} />
          <Route path="/scene/:jobId" element={<EnhancedScenePreview />} />
          <Route path="/checklist/:jobId" element={<EnhancedChecklistScreen />} />
          <Route path="/editor/:jobId" element={<EditorScreen />} />
        </Routes>
      </div>
    </Router>
  );
}

export default App;

