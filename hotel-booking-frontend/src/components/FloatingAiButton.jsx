function FloatingAiButton({ onClick }) {
  return (
    <button
      type="button"
      className="floating-ai-button glass-button text-decoration-none"
      aria-label="Open smart search"
      onClick={onClick}
    >
      <i className="bi bi-stars" aria-hidden="true" />
    </button>
  );
}

export default FloatingAiButton;
