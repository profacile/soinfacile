import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AuthService, User } from '../../core/services/auth.service';

interface DashboardStats {
  patients?: number;
  appointments?: number;
  completedToday?: number;
  pendingTasks?: number;
}

@Component({
  selector: 'app-dashboard-home',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="dashboard-home">
      <!-- Welcome Section -->
      <div class="welcome-section">
        <div class="welcome-content">
          <h1>Bonjour, {{ getFirstName() }} 👋</h1>
          <p class="welcome-subtitle">{{ getWelcomeMessage() }}</p>
        </div>
        <div class="current-time">
          <div class="time">{{ currentTime() }}</div>
          <div class="date">{{ currentDate() }}</div>
        </div>
      </div>

      <!-- Stats Cards -->
      <div class="stats-grid">
        <!-- Stats pour DOCTOR/NURSE -->
        <ng-container *ngIf="hasRole(['DOCTOR', 'NURSE'])">
          <div class="stat-card patients">
            <div class="stat-icon">👥</div>
            <div class="stat-content">
              <div class="stat-number">{{ stats().patients || 0 }}</div>
              <div class="stat-label">Patients actifs</div>
            </div>
          </div>

          <div class="stat-card appointments">
            <div class="stat-icon">📅</div>
            <div class="stat-content">
              <div class="stat-number">{{ stats().appointments || 0 }}</div>
              <div class="stat-label">RDV aujourd'hui</div>
            </div>
          </div>

          <div class="stat-card completed">
            <div class="stat-icon">✅</div>
            <div class="stat-content">
              <div class="stat-number">{{ stats().completedToday || 0 }}</div>
              <div class="stat-label">Consultations terminées</div>
            </div>
          </div>

          <div class="stat-card pending">
            <div class="stat-icon">⏳</div>
            <div class="stat-content">
              <div class="stat-number">{{ stats().pendingTasks || 0 }}</div>
              <div class="stat-label">Tâches en attente</div>
            </div>
          </div>
        </ng-container>

        <!-- Stats pour PATIENT -->
        <ng-container *ngIf="hasRole(['PATIENT'])">
          <div class="stat-card next-appointment">
            <div class="stat-icon">📅</div>
            <div class="stat-content">
              <div class="stat-number">2</div>
              <div class="stat-label">Prochains RDV</div>
            </div>
          </div>

          <div class="stat-card health-score">
            <div class="stat-icon">❤️</div>
            <div class="stat-content">
              <div class="stat-number">85%</div>
              <div class="stat-label">Score santé</div>
            </div>
          </div>

          <div class="stat-card medications">
            <div class="stat-icon">💊</div>
            <div class="stat-content">
              <div class="stat-number">3</div>
              <div class="stat-label">Médicaments actifs</div>
            </div>
          </div>

          <div class="stat-card checkups">
            <div class="stat-icon">🩺</div>
            <div class="stat-content">
              <div class="stat-number">12</div>
              <div class="stat-label">Jours avant bilan</div>
            </div>
          </div>
        </ng-container>

        <!-- Stats pour ADMIN -->
        <ng-container *ngIf="hasRole(['ADMIN'])">
          <div class="stat-card total-users">
            <div class="stat-icon">👤</div>
            <div class="stat-content">
              <div class="stat-number">156</div>
              <div class="stat-label">Utilisateurs totaux</div>
            </div>
          </div>

          <div class="stat-card active-sessions">
            <div class="stat-icon">🔗</div>
            <div class="stat-content">
              <div class="stat-number">23</div>
              <div class="stat-label">Sessions actives</div>
            </div>
          </div>

          <div class="stat-card system-health">
            <div class="stat-icon">🟢</div>
            <div class="stat-content">
              <div class="stat-number">99.2%</div>
              <div class="stat-label">Disponibilité système</div>
            </div>
          </div>

          <div class="stat-card data-usage">
            <div class="stat-icon">💾</div>
            <div class="stat-content">
              <div class="stat-number">2.4GB</div>
              <div class="stat-label">Données utilisées</div>
            </div>
          </div>
        </ng-container>
      </div>

      <!-- Quick Actions -->
      <div class="quick-actions-section">
        <h2>Actions rapides</h2>
        <div class="quick-actions-grid">
          <!-- Actions pour DOCTOR/NURSE -->
          <ng-container *ngIf="hasRole(['DOCTOR', 'NURSE'])">
            <button class="action-card">
              <div class="action-icon">➕</div>
              <div class="action-content">
                <div class="action-title">Nouveau patient</div>
                <div class="action-subtitle">Ajouter un patient</div>
              </div>
            </button>

            <button class="action-card">
              <div class="action-icon">📝</div>
              <div class="action-content">
                <div class="action-title">Nouvelle consultation</div>
                <div class="action-subtitle">Créer un dossier</div>
              </div>
            </button>

            <button class="action-card">
              <div class="action-icon">📋</div>
              <div class="action-content">
                <div class="action-title">Ordonnance</div>
                <div class="action-subtitle">Prescrire des médicaments</div>
              </div>
            </button>

            <button class="action-card">
              <div class="action-icon">📊</div>
              <div class="action-content">
                <div class="action-title">Rapport</div>
                <div class="action-subtitle">Générer un rapport</div>
              </div>
            </button>
          </ng-container>

          <!-- Actions pour PATIENT -->
          <ng-container *ngIf="hasRole(['PATIENT'])">
            <button class="action-card">
              <div class="action-icon">📅</div>
              <div class="action-content">
                <div class="action-title">Prendre RDV</div>
                <div class="action-subtitle">Réserver une consultation</div>
              </div>
            </button>

            <button class="action-card">
              <div class="action-icon">💊</div>
              <div class="action-content">
                <div class="action-title">Mes médicaments</div>
                <div class="action-subtitle">Voir mes prescriptions</div>
              </div>
            </button>

            <button class="action-card">
              <div class="action-icon">📋</div>
              <div class="action-content">
                <div class="action-title">Mon dossier</div>
                <div class="action-subtitle">Consulter mon historique</div>
              </div>
            </button>

            <button class="action-card">
              <div class="action-icon">💬</div>
              <div class="action-content">
                <div class="action-title">Contact médecin</div>
                <div class="action-subtitle">Poser une question</div>
              </div>
            </button>
          </ng-container>
        </div>
      </div>

      <!-- Recent Activity -->
      <div class="recent-activity-section">
        <h2>Activité récente</h2>
        <div class="activity-list">
          <div class="activity-item">
            <div class="activity-icon">👤</div>
            <div class="activity-content">
              <div class="activity-title">Nouveau patient enregistré</div>
              <div class="activity-time">Il y a 2 heures</div>
            </div>
          </div>

          <div class="activity-item">
            <div class="activity-icon">📅</div>
            <div class="activity-content">
              <div class="activity-title">Rendez-vous confirmé avec Dr. Martin</div>
              <div class="activity-time">Il y a 4 heures</div>
            </div>
          </div>

          <div class="activity-item">
            <div class="activity-icon">📋</div>
            <div class="activity-content">
              <div class="activity-title">Dossier médical mis à jour</div>
              <div class="activity-time">Hier</div>
            </div>
          </div>

          <div class="activity-item">
            <div class="activity-icon">💊</div>
            <div class="activity-content">
              <div class="activity-title">Prescription envoyée à la pharmacie</div>
              <div class="activity-time">Il y a 2 jours</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .dashboard-home {
      max-width: 1200px;
      margin: 0 auto;
    }

    /* Welcome Section */
    .welcome-section {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
      padding: 2rem;
      border-radius: 12px;
      margin-bottom: 2rem;
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .welcome-content h1 {
      font-size: 2rem;
      margin: 0 0 0.5rem 0;
      font-weight: 600;
    }

    .welcome-subtitle {
      font-size: 1.1rem;
      opacity: 0.9;
      margin: 0;
    }

    .current-time {
      text-align: right;
    }

    .time {
      font-size: 1.5rem;
      font-weight: 600;
      margin-bottom: 0.25rem;
    }

    .date {
      opacity: 0.8;
    }

    /* Stats Grid */
    .stats-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
      gap: 1.5rem;
      margin-bottom: 3rem;
    }

    .stat-card {
      background: white;
      padding: 1.5rem;
      border-radius: 12px;
      box-shadow: 0 4px 6px rgba(0,0,0,0.05);
      border: 1px solid #e2e8f0;
      display: flex;
      align-items: center;
      gap: 1rem;
      transition: transform 0.2s, box-shadow 0.2s;
    }

    .stat-card:hover {
      transform: translateY(-2px);
      box-shadow: 0 8px 25px rgba(0,0,0,0.1);
    }

    .stat-icon {
      font-size: 2rem;
      padding: 1rem;
      border-radius: 50%;
      background: linear-gradient(135deg, #f1f5f9 0%, #e2e8f0 100%);
    }

    .stat-number {
      font-size: 2rem;
      font-weight: 700;
      color: #1e293b;
      margin-bottom: 0.25rem;
    }

    .stat-label {
      color: #64748b;
      font-size: 0.875rem;
      font-weight: 500;
    }

    /* Color variations */
    .patients .stat-icon { background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%); }
    .appointments .stat-icon { background: linear-gradient(135deg, #fef3c7 0%, #fed7aa 100%); }
    .completed .stat-icon { background: linear-gradient(135deg, #dcfce7 0%, #bbf7d0 100%); }
    .pending .stat-icon { background: linear-gradient(135deg, #fce7f3 0%, #fbcfe8 100%); }

    /* Section Headers */
    h2 {
      font-size: 1.5rem;
      font-weight: 600;
      color: #1e293b;
      margin: 0 0 1.5rem 0;
    }

    /* Quick Actions */
    .quick-actions-section {
      margin-bottom: 3rem;
    }

    .quick-actions-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
      gap: 1rem;
    }

    .action-card {
      background: white;
      padding: 1.5rem;
      border-radius: 12px;
      box-shadow: 0 2px 4px rgba(0,0,0,0.05);
      border: 1px solid #e2e8f0;
      display: flex;
      align-items: center;
      gap: 1rem;
      cursor: pointer;
      transition: all 0.2s;
      text-align: left;
    }

    .action-card:hover {
      transform: translateY(-2px);
      box-shadow: 0 8px 25px rgba(0,0,0,0.1);
      border-color: #3b82f6;
    }

    .action-icon {
      font-size: 1.5rem;
      padding: 0.75rem;
      border-radius: 8px;
      background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
      color: white;
    }

    .action-title {
      font-weight: 600;
      color: #1e293b;
      margin-bottom: 0.25rem;
    }

    .action-subtitle {
      font-size: 0.875rem;
      color: #64748b;
    }

    /* Recent Activity */
    .activity-list {
      background: white;
      border-radius: 12px;
      box-shadow: 0 4px 6px rgba(0,0,0,0.05);
      border: 1px solid #e2e8f0;
      overflow: hidden;
    }

    .activity-item {
      display: flex;
      align-items: center;
      gap: 1rem;
      padding: 1rem 1.5rem;
      border-bottom: 1px solid #e2e8f0;
    }

    .activity-item:last-child {
      border-bottom: none;
    }

    .activity-item:hover {
      background: #f8fafc;
    }

    .activity-icon {
      font-size: 1.25rem;
      padding: 0.5rem;
      border-radius: 8px;
      background: #f1f5f9;
      color: #64748b;
    }

    .activity-title {
      font-weight: 500;
      color: #1e293b;
      margin-bottom: 0.25rem;
    }

    .activity-time {
      font-size: 0.875rem;
      color: #64748b;
    }

    /* Responsive */
    @media (max-width: 768px) {
      .welcome-section {
        flex-direction: column;
        text-align: center;
        gap: 1rem;
      }

      .current-time {
        text-align: center;
      }

      .stats-grid {
        grid-template-columns: 1fr;
      }

      .quick-actions-grid {
        grid-template-columns: 1fr;
      }
    }
  `]
})
export class DashboardHomeComponent implements OnInit {
  private authService = inject(AuthService);

  currentUser = signal<User | null>(null);
  stats = signal<DashboardStats>({});
  currentTime = signal('');
  currentDate = signal('');

  ngOnInit() {
    this.authService.currentUser$.subscribe(user => {
      this.currentUser.set(user);
      this.loadUserStats();
    });

    this.updateTime();
    setInterval(() => this.updateTime(), 1000);
  }

  private updateTime() {
    const now = new Date();
    this.currentTime.set(now.toLocaleTimeString('fr-FR', {
      hour: '2-digit',
      minute: '2-digit'
    }));
    this.currentDate.set(now.toLocaleDateString('fr-FR', {
      weekday: 'long',
      year: 'numeric',
      month: 'long',
      day: 'numeric'
    }));
  }

  private loadUserStats() {
    const user = this.currentUser();
    if (!user) return;

    // Ici, vous pouvez charger les vraies données depuis votre API
    // Pour l'instant, on simule avec des données factices
    if (this.hasRole(['DOCTOR', 'NURSE'])) {
      this.stats.set({
        patients: 42,
        appointments: 8,
        completedToday: 5,
        pendingTasks: 3
      });
    }
  }

  hasRole(roles: string[]): boolean {
    const user = this.currentUser();
    return user ? roles.includes(user.role) : false;
  }

  getFirstName(): string {
    const user = this.currentUser();
    return user?.firstName || 'Utilisateur';
  }

  getWelcomeMessage(): string {
    const user = this.currentUser();
    if (!user) return '';

    const hour = new Date().getHours();
    let greeting = '';

    if (hour < 12) greeting = 'Bonne matinée';
    else if (hour < 18) greeting = 'Bon après-midi';
    else greeting = 'Bonne soirée';

    const roleMessages = {
      'ADMIN': 'Gérez votre système de santé efficacement',
      'DOCTOR': 'Vos patients vous attendent pour de nouveaux soins',
      'NURSE': 'Continuez votre excellent travail auprès des patients',
      'PATIENT': 'Prenez soin de votre santé aujourd\'hui'
    };

    return `${greeting} ! ${roleMessages[user.role] || 'Bienvenue dans SoinFacile'}`;
  }
}
