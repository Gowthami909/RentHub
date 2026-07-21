const Pagination = ({ pageNo, totalPages, onPageChange }) => {
  if (totalPages <= 1) return null
  return (
    <nav className="mt-3">
      <ul className="pagination justify-content-center mb-0">
        <li className={`page-item ${pageNo === 0 ? 'disabled' : ''}`}>
          <button className="page-link" onClick={() => onPageChange(pageNo - 1)}>Previous</button>
        </li>
        {Array.from({ length: totalPages }, (_, i) => (
          <li key={i} className={`page-item ${i === pageNo ? 'active' : ''}`}>
            <button className="page-link" onClick={() => onPageChange(i)}>{i + 1}</button>
          </li>
        ))}
        <li className={`page-item ${pageNo === totalPages - 1 ? 'disabled' : ''}`}>
          <button className="page-link" onClick={() => onPageChange(pageNo + 1)}>Next</button>
        </li>
      </ul>
    </nav>
  )
}

export default Pagination
