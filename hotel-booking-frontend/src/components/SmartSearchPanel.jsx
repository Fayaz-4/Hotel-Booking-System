import { useEffect } from "react";
import SmartSearchWorkspace from "./SmartSearchWorkspace";

function SmartSearchPanel({ isOpen, onClose }) {
  useEffect(() => {
    if (!isOpen) return undefined;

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

  if (!isOpen) return null;

  return (
    <div className="assistant-overlay" onClick={onClose}>
      <aside
        className="assistant-drawer smart-search-drawer"
        role="dialog"
        aria-modal="true"
        aria-label="Smart Search"
        onClick={(event) => event.stopPropagation()}
      >
        <div className="assistant-drawer-header">
          <div>
            <p className="small text-uppercase mb-1 search-label">Smart Search</p>
            <h2 className="h4 mb-0">Find hotels with a prompt</h2>
          </div>
          <button type="button" className="btn glass-button assistant-close-btn" onClick={onClose}>
            <i className="bi bi-x-lg" />
          </button>
        </div>
        <SmartSearchWorkspace embedded autoFocus />
      </aside>
    </div>
  );
}

export default SmartSearchPanel;

