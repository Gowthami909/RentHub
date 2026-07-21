const Spinner = ({ size = 'md' }) => (
  <div className="loading-spinner">
    <div className={`spinner-border text-primary spinner-border-${size}`} role="status">
      <span className="visually-hidden">Loading...</span>
    </div>
  </div>
)

export default Spinner
