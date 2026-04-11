import AiAssistantWorkspace from "../components/AiAssistantWorkspace";

function AiAssistantPage() {
  return (
    <div className="content-section">
      <div className="container">
        <div className="section-heading text-center">
          <h1 className="section-title">AI Assistant</h1>
          <p className="section-copy">
            Use AI search for hotel discovery or chat for booking and policy help.
          </p>
        </div>
        <AiAssistantWorkspace embedded />
      </div>
    </div>
  );
}

export default AiAssistantPage;
