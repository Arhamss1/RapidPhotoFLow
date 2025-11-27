/**
 * Navigation component for top nav bar with routing links.
 */

import React from 'react';
import { Link, useLocation } from 'react-router-dom';
import './Navigation.css';

export const Navigation: React.FC = () => {
  const location = useLocation();

  const isActive = (path: string) => location.pathname === path;

  return (
    <nav className="navigation">
      <div className="navigation-container">
        <div className="navigation-brand">
          <h1>RapidPhotoFlow</h1>
        </div>
        <div className="navigation-links">
          <Link 
            to="/" 
            className={`navigation-link ${isActive('/') ? 'active' : ''}`}
          >
            Upload
          </Link>
          <Link 
            to="/queue" 
            className={`navigation-link ${isActive('/queue') ? 'active' : ''}`}
          >
            Queue
          </Link>
          <Link 
            to="/review" 
            className={`navigation-link ${isActive('/review') ? 'active' : ''}`}
          >
            Review
          </Link>
        </div>
      </div>
    </nav>
  );
};

