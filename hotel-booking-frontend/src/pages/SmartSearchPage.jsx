import SmartSearchWorkspace from "../components/SmartSearchWorkspace";

function SmartSearchPage() {
  return (
    <div className="content-section">
      <div className="container">
        <div className="section-heading text-center">
          <h1 className="section-title">Smart Search</h1>
          <p className="section-copy">Type a quick request and find matching hotels from your backend.</p>
        </div>
        <SmartSearchWorkspace />
      </div>
    </div>
  );
}

export default SmartSearchPage;
