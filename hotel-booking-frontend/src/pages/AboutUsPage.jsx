import { useEffect, useMemo, useState } from "react";
import { getAboutUs } from "../api/aboutApi";
import aboutUsImage from "../images/aboutus.jpg";

function splitParagraphs(text) {
  return String(text || "")
    .split(/\n\s*\n/g)
    .map((p) => p.trim())
    .filter(Boolean);
}

function AboutUsPage() {
  const [content, setContent] = useState({ headline: "About Us", body: "" });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const paragraphs = useMemo(() => splitParagraphs(content.body), [content.body]);

  useEffect(() => {
    async function load() {
      try {
        setLoading(true);
        setError("");
        const data = await getAboutUs();
        setContent({
          headline: data?.headline || "About Us",
          body: data?.body || "",
        });
      } catch (err) {
        setError("Could not load About Us right now.");
        setContent({
          headline: "About StayVibe",
          body:
            "StayVibe is a modern hotel booking experience designed for comfort, clarity, and trust.\n\nWe help you discover the right stay faster with a clean search flow and transparent pricing.\n\nOur goal is simple: make booking feel effortless, and make every stay feel memorable.",
        });
      } finally {
        setLoading(false);
      }
    }

    load();
  }, []);

  return (
    <div className="content-section">
      <div className="container">
        <div className="section-heading text-center">
          <h1 className="section-title">{content.headline || "About Us"}</h1>
          <p className="section-copy">A little story about how we build trust in every stay.</p>
        </div>

        {error ? <div className="alert alert-warning">{error}</div> : null}

        <div className="row justify-content-center">
          <div className="col-lg-10">
            <div className="glass-card p-4 p-md-5 about-card">
              <div className="about-hero mb-4" aria-hidden="true">
                <img src={aboutUsImage} alt="" className="about-hero-img" loading="lazy" />
                <div className="about-hero-overlay" />
              </div>
              {loading ? <p className="mb-0">Loading...</p> : null}
              {!loading ? (
                <>
                  {paragraphs.length > 0 ? (
                    paragraphs.map((p, idx) => (
                      <p key={`about-p-${idx}`} className="text-secondary mb-3 about-paragraph">
                        {p}
                      </p>
                    ))
                  ) : (
                    <p className="text-secondary mb-0">
                      StayVibe helps guests discover stays with confidence.
                    </p>
                  )}

                  <div className="row g-3 pt-3">
                    <div className="col-md-4">
                      <div className="about-pillar">
                        <i className="bi bi-shield-check" aria-hidden="true" />
                        <h3 className="h6 mb-1">Trust</h3>
                        <p className="text-secondary small mb-0">Clear details and dependable booking information.</p>
                      </div>
                    </div>
                    <div className="col-md-4">
                      <div className="about-pillar">
                        <i className="bi bi-lightning-charge" aria-hidden="true" />
                        <h3 className="h6 mb-1">Speed</h3>
                        <p className="text-secondary small mb-0">Find the right stay in minutes.</p>
                      </div>
                    </div>
                    <div className="col-md-4">
                      <div className="about-pillar">
                        <i className="bi bi-stars" aria-hidden="true" />
                        <h3 className="h6 mb-1">Comfort</h3>
                        <p className="text-secondary small mb-0">A smooth booking journey from start to finish.</p>
                      </div>
                    </div>
                  </div>
                </>
              ) : null}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

export default AboutUsPage;
