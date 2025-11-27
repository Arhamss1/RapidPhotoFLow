/**
 * Main layout component with navigation and page content.
 */

import React from 'react';
import { Outlet } from 'react-router-dom';
import { Navigation } from './Navigation';
import './Layout.css';

export const Layout: React.FC = () => {
  return (
    <div className="layout">
      <Navigation />
      <main className="layout-main">
        <div className="layout-container">
          <Outlet />
        </div>
      </main>
    </div>
  );
};

