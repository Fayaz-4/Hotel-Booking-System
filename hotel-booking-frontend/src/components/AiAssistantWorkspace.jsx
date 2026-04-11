import { useMemo, useRef, useState } from "react";
import { aiSearch, chat } from "../api/aiApi";
import HotelCard from "./HotelCard";

const hotelCardImages = [
  "https://images.unsplash.com/photo-1566073771259-6a8506099945?auto=format&fit=crop&w=1200&q=80",
  "https://images.unsplash.com/photo-1522798514-97ceb8c4f1c8?auto=format&fit=crop&w=1200&q=80",
  "https://images.unsplash.com/photo-1505693416388-ac5ce068fe85?auto=format&fit=crop&w=1200&q=80",
];

function AiAssistantWorkspace({ embedded = false }) {
  const [activeTab, setActiveTab] = useState("search");
  const [searchPrompt, setSearchPrompt] = useState("");
  const [searchResults, setSearchResults] = useState([]);
  const [searchLoading, setSearchLoading] = useState(false);
  const [searchError, setSearchError] = useState("");
  const [chatInput, setChatInput] = useState("");
  const [chatMessages, setChatMessages] = useState([
    {
      id: "welcome",
      role: "assistant",
      content:
        "Ask about hotel ideas, bookings, cancellations, or check-in guidance. I can also search hotels from your backend.",
    },
  ]);
  const [chatLoading, setChatLoading] = useState(false);
  const [chatError, setChatError] = useState("");
  const nextMessageId = useRef(1);

  const panelClassName = useMemo(
    () => `glass-card assistant-workspace ${embedded ? "assistant-workspace-embedded" : ""}`.trim(),
    [embedded],
  );

  async function handleSearchSubmit(event) {
    event.preventDefault();

    const query = searchPrompt.trim();
    if (!query) {
      setSearchError("Enter a request for the AI assistant.");
      return;
    }

    setSearchLoading(true);
    setSearchError("");

    try {
      const results = await aiSearch({ query });
      setSearchResults(Array.isArray(results) ? results : []);
    } catch (error) {
      setSearchError(error.message || "AI search is unavailable right now.");
      setSearchResults([]);
    } finally {
      setSearchLoading(false);
    }
  }

  async function handleChatSubmit(event) {
    event.preventDefault();

    const message = chatInput.trim();
    if (!message) {
      setChatError("Type a message to start chatting.");
      return;
    }

    const userMessage = {
      id: `user-${nextMessageId.current++}`,
      role: "user",
      content: message,
    };

    setChatMessages((current) => [...current, userMessage]);
    setChatInput("");
    setChatError("");
    setChatLoading(true);

    try {
      const response = await chat({ message });
      setChatMessages((current) => [
        ...current,
        {
          id: `assistant-${nextMessageId.current++}`,
          role: "assistant",
          content: response?.reply || "I could not generate a response just now.",
        },
      ]);
    } catch (error) {
      setChatError(error.message || "Chat is unavailable right now.");
    } finally {
      setChatLoading(false);
    }
  }

  return (
    <section className={panelClassName}>
      <div className="assistant-header">
        <div>
          <p className="small text-uppercase mb-1 search-label">AI concierge</p>
          <h2 className="h4 mb-0">Search smarter or chat naturally</h2>
        </div>
        <span className="search-badge">
          <i className="bi bi-stars" /> Live
        </span>
      </div>

      <div className="assistant-tabs" role="tablist" aria-label="AI assistant tabs">
        <button
          type="button"
          className={`assistant-tab ${activeTab === "search" ? "active" : ""}`}
          onClick={() => setActiveTab("search")}
        >
          AI Search
        </button>
        <button
          type="button"
          className={`assistant-tab ${activeTab === "chat" ? "active" : ""}`}
          onClick={() => setActiveTab("chat")}
        >
          Chat
        </button>
      </div>

      {activeTab === "search" ? (
        <div className="assistant-tab-panel">
          <form onSubmit={handleSearchSubmit}>
            <label htmlFor="assistant-search" className="form-label">
              Describe the hotel you want
            </label>
            <textarea
              id="assistant-search"
              className="form-control custom-input custom-textarea"
              rows="4"
              placeholder="Need a family room in Goa under 12000 with check-in next Friday."
              value={searchPrompt}
              onChange={(event) => setSearchPrompt(event.target.value)}
            />
            <div className="d-grid d-sm-flex gap-2 pt-3">
              <button type="submit" className="btn hero-primary-btn assistant-action-btn" disabled={searchLoading}>
                {searchLoading ? "Searching..." : "Run AI Search"}
              </button>
              <button
                type="button"
                className="btn glass-button assistant-action-btn"
                onClick={() => {
                  setSearchPrompt("");
                  setSearchResults([]);
                  setSearchError("");
                }}
              >
                Clear
              </button>
            </div>
          </form>

          {searchError ? <div className="alert alert-danger mt-3 mb-0">{searchError}</div> : null}

          {searchResults.length > 0 ? (
            <div className="row g-4 mt-1">
              {searchResults.map((hotel, index) => (
                <div className="col-md-6" key={hotel.id}>
                  <HotelCard
                    hotel={hotel}
                    imageUrl={hotelCardImages[index % hotelCardImages.length]}
                  />
                </div>
              ))}
            </div>
          ) : null}
        </div>
      ) : (
        <div className="assistant-tab-panel">
          <div className="assistant-chat-feed" aria-live="polite">
            {chatMessages.map((message) => (
              <div
                key={message.id}
                className={`assistant-message assistant-message-${message.role}`}
              >
                <span className="assistant-message-role">
                  {message.role === "assistant" ? "AI" : "You"}
                </span>
                <p className="mb-0">{message.content}</p>
              </div>
            ))}
            {chatLoading ? (
              <div className="assistant-message assistant-message-assistant">
                <span className="assistant-message-role">AI</span>
                <p className="mb-0">Thinking through your request...</p>
              </div>
            ) : null}
          </div>

          <form onSubmit={handleChatSubmit} className="pt-3">
            <label htmlFor="assistant-chat" className="form-label">
              Message
            </label>
            <textarea
              id="assistant-chat"
              className="form-control custom-input custom-textarea"
              rows="3"
              placeholder="Can I cancel a confirmed booking one day before check-in?"
              value={chatInput}
              onChange={(event) => setChatInput(event.target.value)}
            />
            <div className="d-grid pt-3">
              <button type="submit" className="btn hero-search-btn" disabled={chatLoading}>
                {chatLoading ? "Sending..." : "Send Message"}
              </button>
            </div>
          </form>

          {chatError ? <div className="alert alert-danger mt-3 mb-0">{chatError}</div> : null}
        </div>
      )}
    </section>
  );
}

export default AiAssistantWorkspace;

