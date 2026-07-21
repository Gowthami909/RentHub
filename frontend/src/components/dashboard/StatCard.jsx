const StatCard = ({ title, value, icon, color = 'primary', subtitle }) => (
  <div className="stat-card">
    <div className="d-flex align-items-center justify-content-between">
      <div>
        <p className="text-muted small mb-1">{title}</p>
        <h3 className="fw-bold mb-0">{value}</h3>
        {subtitle && <p className="text-muted small mt-1 mb-0">{subtitle}</p>}
      </div>
      <div className={`stat-icon bg-${color} bg-opacity-10 text-${color}`}>
        {icon}
      </div>
    </div>
  </div>
)

export default StatCard
