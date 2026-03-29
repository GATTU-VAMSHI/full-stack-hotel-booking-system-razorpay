const FooterComponent = () => {
  return (
    <footer className="my-footer">
      <div className="footer-content">
        <span className="footer-text">
          © {new Date().getFullYear()} Luxury Hotel | All Rights Reserved
        </span>

        <div className="developer-info">
          <span>Developed by Gattu Vamshi</span>
          <a href="https://linkedin.com" target="_blank" rel="noreferrer">
            LinkedIn
          </a>
          <a href="https://github.com" target="_blank" rel="noreferrer">
            GitHub
          </a>
        </div>
      </div>
    </footer>
  );
};

export default FooterComponent;