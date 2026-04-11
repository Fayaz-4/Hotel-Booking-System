import { useEffect } from "react";
import AiAssistantWorkspace from "./AiAssistantWorkspace";

function AiAssistantPanel({ isOpen, onClose }) {
  useEffect(() => {
    if (!isOpen) {
      return undefined;
    }

    function handleKeyDown(event) {
      if (event.key === "Escape") {
        onClose();
      }
    }

    document.body.classList.add("assistant-panel-open");
    window.addEventListener("keydown", handleKeyDown);

    return () => {
      document.body.classList.remove("assistant-panel-open");
      window.removeEventListener("keydown", handleKeyDown);
    };
  }, [isOpen, onClose]);

  if (!isOpen) {
    return null;
  }

  return (
    <div className="assistant-overlay" onClick={onClose}>
      <aside
        className="assistant-drawer"
        role="dialog"
        aria-modal="true"
        aria-label="AI Assistant"
        onClick={(event) => event.stopPropagation()}
      >
        <div className="assistant-drawer-header">
          <div>
            <p className="small text-uppercase mb-1 search-label">StayVibe AI</p>
            <h2 className="h4 mb-0">Assistant</h2>
          </div>
          <button type="button" className="btn glass-button assistant-close-btn" onClick={onClose}>
            <i className="bi bi-x-lg" />
          </button>
        </div>
        <AiAssistantWorkspace />
      </aside>
    </div>
  );
}

export default AiAssistantPanel;
