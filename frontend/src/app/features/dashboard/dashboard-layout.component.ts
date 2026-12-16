import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import {RouterOutlet, RouterLink, Router, RouterLinkActive} from '@angular/router';
import { AuthService, User } from '../../core/services/auth.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <div class="dashboard-container">
      <!-- Sidebar -->
      <aside class="sidebar" [class.collapsed]="sidebarCollapsed()">
        <div class="sidebar-header">
          <div class="logo">
            <div class="logo-icon">
              <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M19.14 12.94c.04-.3.06-.61.06-.94 0-.32-.02-.64-.07-.94l2.03-1.58c.18-.14.23-.41.12-.61l-1.92-3.32c-.12-.22-.37-.29-.59-.22l-2.39.96c-.5-.38-1.03-.7-1.62-.94l-.36-2.54c-.04-.24-.24-.41-.48-.41h-3.84c-.24 0-.43.17-.47.41l-.36 2.54c-.59.24-1.13.57-1.62.94l-2.39-.96c-.22-.08-.47 0-.59.22L2.74 8.87c-.12.21-.08.47.12.61l2.03 1.58c-.05.3-.09.63-.09.94s.02.64.07.94l-2.03 1.58c-.18.14-.23.41-.12.61l1.92 3.32c.12.22.37.29.59.22l2.39-.96c.5.38 1.03.7 1.62.94l.36 2.54c.05.24.24.41.48.41h3.84c.24 0 .44-.17.47-.41l.36-2.54c.59-.24 1.13-.56 1.62-.94l2.39.96c.22.08.47 0 .59-.22l1.92-3.32c.12-.2.07-.47-.12-.61l-2.01-1.58zM12 15.6c-1.98 0-3.6-1.62-3.6-3.6s1.62-3.6 3.6-3.6 3.6 1.62 3.6 3.6-1.62 3.6-3.6 3.6z" fill="currentColor"/>
              </svg>
            </div>
            <span class="logo-text" *ngIf="!sidebarCollapsed()">SoinFacile</span>
          </div>
          <button class="collapse-btn" (click)="toggleSidebar()">
            <span class="material-icons">{{ sidebarCollapsed() ? '☰' : '✕' }}</span>
          </button>
        </div>

        <div class="saint-luc-branding" *ngIf="!sidebarCollapsed()">
          <div class="saint-luc-logo">
            <span class="logo-letter">SL</span>
          </div>
          <div class="branding-text">
            <div class="clinic-name">Cliniques universitaires</div>
            <div class="clinic-subtitle">Saint-Luc</div>
          </div>
        </div>

        <nav class="sidebar-nav">
          <div class="nav-section">
            <h3 class="nav-title" *ngIf="!sidebarCollapsed()">Principal</h3>
            <a routerLink="/dashboard" routerLinkActive="active" [routerLinkActiveOptions]="{exact: true}" class="nav-item">
              <span class="nav-icon">📊</span>
              <span class="nav-text" *ngIf="!sidebarCollapsed()">Tableau de bord</span>
            </a>
          </div>

          <!-- Menu pour DOCTOR/NURSE -->
          <div class="nav-section" *ngIf="hasRole(['DOCTOR', 'NURSE'])">
            <h3 class="nav-title" *ngIf="!sidebarCollapsed()">Soins aux patients</h3>
            <a routerLink="/patients" routerLinkActive="active" class="nav-item">
              <span class="nav-icon">👥</span>
              <span class="nav-text" *ngIf="!sidebarCollapsed()">Mes Patients</span>
            </a>
            <a routerLink="/appointments" routerLinkActive="active" class="nav-item">
              <span class="nav-icon">📅</span>
              <span class="nav-text" *ngIf="!sidebarCollapsed()">Consultations</span>
            </a>
            <a routerLink="/medical-records" routerLinkActive="active" class="nav-item">
              <span class="nav-icon">📋</span>
              <span class="nav-text" *ngIf="!sidebarCollapsed()">Dossiers médicaux</span>
            </a>
            <a routerLink="/prescriptions" routerLinkActive="active" class="nav-item">
              <span class="nav-icon">💊</span>
              <span class="nav-text" *ngIf="!sidebarCollapsed()">Prescriptions</span>
            </a>
          </div>

          <!-- Menu pour PATIENT -->
          <div class="nav-section" *ngIf="hasRole(['PATIENT'])">
            <h3 class="nav-title" *ngIf="!sidebarCollapsed()">Mon suivi médical</h3>
            <a routerLink="/my-appointments" routerLinkActive="active" class="nav-item">
              <span class="nav-icon">📅</span>
              <span class="nav-text" *ngIf="!sidebarCollapsed()">Mes consultations</span>
            </a>
            <a routerLink="/my-records" routerLinkActive="active" class="nav-item">
              <span class="nav-icon">📋</span>
              <span class="nav-text" *ngIf="!sidebarCollapsed()">Mon dossier</span>
            </a>
            <a routerLink="/my-prescriptions" routerLinkActive="active" class="nav-item">
              <span class="nav-icon">💊</span>
              <span class="nav-text" *ngIf="!sidebarCollapsed()">Mes ordonnances</span>
            </a>
            <a routerLink="/my-health" routerLinkActive="active" class="nav-item">
              <span class="nav-icon">❤️</span>
              <span class="nav-text" *ngIf="!sidebarCollapsed()">Suivi santé</span>
            </a>
          </div>

          <!-- Menu pour ADMIN -->
          <div class="nav-section" *ngIf="hasRole(['ADMIN'])">
            <h3 class="nav-title" *ngIf="!sidebarCollapsed()">Administration</h3>
            <a routerLink="/users" routerLinkActive="active" class="nav-item">
              <span class="nav-icon">👤</span>
              <span class="nav-text" *ngIf="!sidebarCollapsed()">Personnel médical</span>
            </a>
            <a routerLink="/departments" routerLinkActive="active" class="nav-item">
              <span class="nav-icon">🏥</span>
              <span class="nav-text" *ngIf="!sidebarCollapsed()">Services</span>
            </a>
            <a routerLink="/reports" routerLinkActive="active" class="nav-item">
              <span class="nav-icon">📈</span>
              <span class="nav-text" *ngIf="!sidebarCollapsed()">Rapports</span>
            </a>
            <a routerLink="/settings" routerLinkActive="active" class="nav-item">
              <span class="nav-icon">⚙️</span>
              <span class="nav-text" *ngIf="!sidebarCollapsed()">Paramètres</span>
            </a>
          </div>
        </nav>

        <!-- Footer sidebar -->
        <div class="sidebar-footer" *ngIf="!sidebarCollapsed()">
          <div class="support-info">
            <div class="support-title">Support technique</div>
            <div class="support-number">02 764 24 00</div>
            <div class="support-hours">Lun-Ven 8h-18h</div>
          </div>
        </div>
      </aside>

      <!-- Main Content -->
      <main class="main-content">
        <!-- Header -->
        <header class="main-header">
          <div class="header-left">
            <h1 class="page-title">{{ getPageTitle() }}</h1>
            <div class="breadcrumb">
              <span class="breadcrumb-item">Cliniques Saint-Luc</span>
              <span class="breadcrumb-separator">›</span>
              <span class="breadcrumb-item current">{{ getPageTitle() }}</span>
            </div>
          </div>
          <div class="header-right">
            <div class="header-actions">
              <button class="action-btn notification-btn" title="Notifications">
                🔔
                <span class="notification-badge">3</span>
              </button>
              <button class="action-btn emergency-btn" title="Urgences">
                🚨
              </button>
            </div>
            <div class="user-menu">
              <div class="user-info">
                <span class="user-name">{{ currentUser()?.fullName }}</span>
                <span class="user-role">{{ getRoleLabel(currentUser()?.role) }}</span>
                <span class="user-service">Service de {{ getUserService() }}</span>
              </div>
              <div class="user-avatar">
                {{ getInitials(currentUser()?.fullName) }}
              </div>
              <button class="logout-btn" (click)="logout()" title="Se déconnecter">
                <span class="material-icons">↗</span>
              </button>
            </div>
          </div>
        </header>

        <!-- Content Area -->
        <div class="content-area">
          <router-outlet></router-outlet>
        </div>
      </main>
    </div>
  `,
  styles: [`
    /* Variables CSS Saint-Luc */
    :host {
      --saint-luc-blue: #1e5aa8;
      --saint-luc-blue-dark: #164a91;
      --saint-luc-blue-light: #e3f2fd;
      --saint-luc-pink: #e91e63;
      --saint-luc-pink-light: #fce4ec;
      --saint-luc-gray: #f5f7fa;
      --saint-luc-gray-dark: #64748b;
      --text-primary: #1e293b;
      --text-secondary: #64748b;
      --white: #ffffff;
      --shadow: 0 4px 6px rgba(30, 90, 168, 0.1);
      --shadow-lg: 0 10px 25px rgba(30, 90, 168, 0.15);
    }

    .dashboard-container {
      display: flex;
      height: 100vh;
      background: var(--saint-luc-gray);
      font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
    }

    /* Sidebar Saint-Luc */
    .sidebar {
      width: 280px;
      background: linear-gradient(180deg, var(--saint-luc-blue) 0%, var(--saint-luc-blue-dark) 100%);
      color: white;
      transition: width 0.3s ease;
      overflow: hidden;
      box-shadow: var(--shadow-lg);
      position: relative;
    }

    .sidebar.collapsed {
      width: 70px;
    }

    .sidebar-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 1rem;
      border-bottom: 1px solid rgba(255,255,255,0.1);
      background: rgba(255,255,255,0.05);
    }

    .logo {
      display: flex;
      align-items: center;
      gap: 0.75rem;
    }

    .logo-icon {
      width: 32px;
      height: 32px;
      background: var(--saint-luc-pink);
      border-radius: 8px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: white;
    }

    .logo-icon svg {
      width: 20px;
      height: 20px;
    }

    .logo-text {
      font-size: 1.1rem;
      font-weight: 600;
      color: white;
    }

    .collapse-btn {
      background: none;
      border: none;
      color: white;
      cursor: pointer;
      padding: 0.5rem;
      border-radius: 6px;
      transition: background 0.2s;
      font-size: 1.2rem;
    }

    .collapse-btn:hover {
      background: rgba(255,255,255,0.1);
    }

    /* Branding Saint-Luc */
    .saint-luc-branding {
      padding: 1.5rem 1rem;
      border-bottom: 1px solid rgba(255,255,255,0.1);
      display: flex;
      align-items: center;
      gap: 1rem;
      background: rgba(255,255,255,0.03);
    }

    .saint-luc-logo {
      width: 40px;
      height: 40px;
      background: linear-gradient(135deg, var(--saint-luc-pink) 0%, #f06292 100%);
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      color: white;
      font-weight: bold;
      font-size: 0.9rem;
      box-shadow: 0 2px 8px rgba(233, 30, 99, 0.3);
    }

    .branding-text {
      flex: 1;
    }

    .clinic-name {
      font-size: 0.85rem;
      color: rgba(255,255,255,0.9);
      line-height: 1.2;
    }

    .clinic-subtitle {
      font-size: 1.1rem;
      font-weight: 700;
      color: white;
      line-height: 1.2;
    }

    /* Navigation */
    .sidebar-nav {
      padding: 1rem 0;
      flex: 1;
      overflow-y: auto;
    }

    .nav-section {
      margin-bottom: 1.5rem;
    }

    .nav-title {
      font-size: 0.75rem;
      font-weight: 600;
      text-transform: uppercase;
      color: var(--saint-luc-pink);
      margin: 0 0 0.75rem 1rem;
      letter-spacing: 0.5px;
    }

    .nav-item {
      display: flex;
      align-items: center;
      gap: 0.75rem;
      padding: 0.875rem 1rem;
      color: rgba(255,255,255,0.9);
      text-decoration: none;
      transition: all 0.2s;
      border-right: 3px solid transparent;
      font-weight: 500;
    }

    .nav-item:hover {
      background: rgba(255,255,255,0.1);
      color: white;
      border-right-color: var(--saint-luc-pink);
    }

    .nav-item.active {
      background: rgba(233, 30, 99, 0.2);
      border-right-color: var(--saint-luc-pink);
      color: white;
      box-shadow: inset 0 0 0 1px rgba(233, 30, 99, 0.3);
    }

    .nav-icon {
      font-size: 1.2rem;
      min-width: 1.2rem;
      text-align: center;
    }

    .nav-text {
      font-weight: 500;
    }

    /* Footer sidebar */
    .sidebar-footer {
      padding: 1rem;
      border-top: 1px solid rgba(255,255,255,0.1);
      background: rgba(0,0,0,0.1);
    }

    .support-info {
      text-align: center;
    }

    .support-title {
      font-size: 0.75rem;
      color: rgba(255,255,255,0.7);
      margin-bottom: 0.5rem;
    }

    .support-number {
      font-size: 1rem;
      font-weight: 600;
      color: var(--saint-luc-pink);
      margin-bottom: 0.25rem;
    }

    .support-hours {
      font-size: 0.75rem;
      color: rgba(255,255,255,0.8);
    }

    /* Main Content */
    .main-content {
      flex: 1;
      display: flex;
      flex-direction: column;
      overflow: hidden;
    }

    .main-header {
      background: white;
      border-bottom: 1px solid #e2e8f0;
      padding: 1.5rem 2rem;
      display: flex;
      justify-content: space-between;
      align-items: center;
      box-shadow: var(--shadow);
      z-index: 10;
    }

    .page-title {
      font-size: 1.75rem;
      font-weight: 700;
      color: var(--saint-luc-blue);
      margin: 0 0 0.25rem 0;
    }

    .breadcrumb {
      display: flex;
      align-items: center;
      gap: 0.5rem;
      font-size: 0.875rem;
    }

    .breadcrumb-item {
      color: var(--text-secondary);
    }

    .breadcrumb-item.current {
      color: var(--saint-luc-pink);
      font-weight: 500;
    }

    .breadcrumb-separator {
      color: var(--text-secondary);
    }

    .header-right {
      display: flex;
      align-items: center;
      gap: 1.5rem;
    }

    .header-actions {
      display: flex;
      gap: 0.75rem;
    }

    .action-btn {
      position: relative;
      padding: 0.75rem;
      background: var(--saint-luc-blue-light);
      color: var(--saint-luc-blue);
      border: none;
      border-radius: 8px;
      cursor: pointer;
      transition: all 0.2s;
      font-size: 1.1rem;
    }

    .action-btn:hover {
      background: var(--saint-luc-blue);
      color: white;
      transform: translateY(-1px);
    }

    .emergency-btn {
      background: var(--saint-luc-pink-light);
      color: var(--saint-luc-pink);
    }

    .emergency-btn:hover {
      background: var(--saint-luc-pink);
      color: white;
    }

    .notification-badge {
      position: absolute;
      top: -4px;
      right: -4px;
      background: var(--saint-luc-pink);
      color: white;
      border-radius: 50%;
      width: 18px;
      height: 18px;
      font-size: 0.7rem;
      display: flex;
      align-items: center;
      justify-content: center;
      font-weight: 600;
    }

    .user-menu {
      display: flex;
      align-items: center;
      gap: 1rem;
    }

    .user-info {
      display: flex;
      flex-direction: column;
      align-items: flex-end;
      text-align: right;
    }

    .user-name {
      font-weight: 600;
      color: var(--text-primary);
      font-size: 0.95rem;
    }

    .user-role {
      font-size: 0.8rem;
      color: var(--saint-luc-pink);
      font-weight: 500;
    }

    .user-service {
      font-size: 0.75rem;
      color: var(--text-secondary);
    }

    .user-avatar {
      width: 45px;
      height: 45px;
      background: linear-gradient(135deg, var(--saint-luc-blue) 0%, var(--saint-luc-blue-dark) 100%);
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      color: white;
      font-weight: 700;
      font-size: 0.9rem;
      border: 3px solid var(--saint-luc-blue-light);
    }

    .logout-btn {
      background: none;
      border: none;
      color: var(--text-secondary);
      cursor: pointer;
      padding: 0.5rem;
      border-radius: 50%;
      transition: all 0.2s;
      font-size: 1.2rem;
    }

    .logout-btn:hover {
      background: var(--saint-luc-pink-light);
      color: var(--saint-luc-pink);
    }

    .content-area {
      flex: 1;
      overflow: auto;
      padding: 2rem;
      background: var(--saint-luc-gray);
    }

    /* Responsive */
    @media (max-width: 768px) {
      .sidebar {
        position: fixed;
        left: -280px;
        z-index: 1000;
        height: 100vh;
      }

      .sidebar.collapsed {
        left: 0;
        width: 280px;
      }

      .main-header {
        padding: 1rem;
        flex-direction: column;
        align-items: flex-start;
        gap: 1rem;
      }

      .header-right {
        width: 100%;
        justify-content: space-between;
      }

      .content-area {
        padding: 1rem;
      }

      .user-info {
        display: none;
      }
    }
  `]
})
export class DashboardLayoutComponent implements OnInit {
  private authService = inject(AuthService);
  private router = inject(Router);

  sidebarCollapsed = signal(false);
  currentUser = signal<User | null>(null);

  ngOnInit() {
    this.authService.currentUser$.subscribe(user => {
      this.currentUser.set(user);
    });
  }

  toggleSidebar() {
    this.sidebarCollapsed.update(collapsed => !collapsed);
  }

  hasRole(roles: string[]): boolean {
    const user = this.currentUser();
    return user ? roles.includes(user.role) : false;
  }

  getRoleLabel(role?: string): string {
    const labels: { [key: string]: string } = {
      'ADMIN': 'Administrateur',
      'DOCTOR': 'Médecin',
      'NURSE': 'Infirmier(ère)',
      'PATIENT': 'Patient(e)'
    };
    return role ? labels[role] || role : '';
  }

  getUserService(): string {
    const user = this.currentUser();
    if (!user) return '';

    const services: { [key: string]: string } = {
      'DOCTOR': 'Médecine',
      'NURSE': 'Soins infirmiers',
      'ADMIN': 'Administration',
      'PATIENT': 'Patient'
    };

    return services[user.role] || 'Saint-Luc';
  }

  getInitials(fullName?: string): string {
    if (!fullName) return '?';
    return fullName.split(' ')
      .map(name => name.charAt(0))
      .join('')
      .toUpperCase()
      .slice(0, 2);
  }

  getPageTitle(): string {
    const url = this.router.url;
    const titles: { [key: string]: string } = {
      '/dashboard': 'Tableau de bord',
      '/patients': 'Gestion des patients',
      '/appointments': 'Consultations',
      '/medical-records': 'Dossiers médicaux',
      '/prescriptions': 'Prescriptions',
      '/my-appointments': 'Mes consultations',
      '/my-records': 'Mon dossier médical',
      '/my-prescriptions': 'Mes ordonnances',
      '/my-health': 'Suivi santé',
      '/users': 'Personnel médical',
      '/departments': 'Services',
      '/reports': 'Rapports',
      '/settings': 'Paramètres'
    };
    return titles[url] || 'SoinFacile';
  }

  logout() {
    this.authService.logout().subscribe(() => {
      this.router.navigate(['/login']);
    });
  }
}
