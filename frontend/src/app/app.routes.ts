import { Routes } from '@angular/router';
import { LoginComponent } from './features/auth/login/login.component';
import { DashboardLayoutComponent } from './features/dashboard/dashboard-layout.component';
import { DashboardHomeComponent } from './features/dashboard/dashboard-home.component';
import { PatientsListComponent } from './features/patients/patients-list.component';

// Guards
import { AuthGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  { path: '', redirectTo: '/login', pathMatch: 'full' },
  { path: 'login', component: LoginComponent },

  // Dashboard avec layout
  {
    path: '',
    component: DashboardLayoutComponent,
    canActivate: [AuthGuard],
    children: [
      { path: 'dashboard', component: DashboardHomeComponent },

      // Routes pour DOCTOR/NURSE/ADMIN
      {
        path: 'patients',
        component: PatientsListComponent,
        canActivate: [AuthGuard]
      },
      {
        path: 'appointments',
        loadComponent: () => import('./features/shared/coming-soon.component').then(m => m.ComingSoonComponent),
        data: {
          title: 'Gestion des Rendez-vous',
          message: 'Module de gestion des rendez-vous en cours de développement.',
          features: [
            'Calendrier interactif pour visualiser les rendez-vous',
            'Création et modification de rendez-vous',
            'Notifications automatiques aux patients',
            'Gestion des conflits d\'horaires',
            'Statistiques de fréquentation'
          ],
          priority: 'Haute'
        },
        canActivate: [AuthGuard]
      },
      {
        path: 'medical-records',
        loadComponent: () => import('./features/shared/coming-soon.component').then(m => m.ComingSoonComponent),
        data: {
          title: 'Dossiers Médicaux',
          message: 'Module de gestion des dossiers médicaux en cours de développement.',
          features: [
            'Consultation et création de dossiers médicaux',
            'Historique médical complet des patients',
            'Gestion des prescriptions',
            'Rapports médicaux personnalisables',
            'Intégration avec les laboratoires'
          ],
          priority: 'Haute'
        },
        canActivate: [AuthGuard]
      },

      // Routes pour PATIENT
      {
        path: 'my-appointments',
        loadComponent: () => import('./features/shared/coming-soon.component').then(m => m.ComingSoonComponent),
        data: {
          title: 'Mes Rendez-vous',
          message: 'Espace patient pour la gestion des rendez-vous.',
          features: [
            'Visualisation de mes rendez-vous à venir',
            'Demande de nouveau rendez-vous',
            'Annulation ou report de rendez-vous',
            'Rappels automatiques',
            'Historique des consultations'
          ],
          priority: 'Moyenne'
        },
        canActivate: [AuthGuard]
      },
      {
        path: 'my-records',
        loadComponent: () => import('./features/shared/coming-soon.component').then(m => m.ComingSoonComponent),
        data: {
          title: 'Mon Dossier Médical',
          message: 'Accès sécurisé à votre dossier médical personnel.',
          features: [
            'Consultation de mon historique médical',
            'Téléchargement de mes ordonnances',
            'Suivi de mes traitements',
            'Partage sécurisé avec d\'autres professionnels',
            'Carnet de vaccination numérique'
          ],
          priority: 'Moyenne'
        },
        canActivate: [AuthGuard]
      },
      {
        path: 'my-health',
        loadComponent: () => import('./features/shared/coming-soon.component').then(m => m.ComingSoonComponent),
        data: {
          title: 'Mon Suivi Santé',
          message: 'Tableau de bord personnel pour le suivi de votre santé.',
          features: [
            'Indicateurs de santé personnalisés',
            'Suivi des constantes vitales',
            'Rappels de médicaments',
            'Objectifs santé et fitness',
            'Graphiques de progression'
          ],
          priority: 'Basse'
        },
        canActivate: [AuthGuard]
      },

      // Routes pour ADMIN
      {
        path: 'users',
        loadComponent: () => import('./features/shared/coming-soon.component').then(m => m.ComingSoonComponent),
        data: {
          title: 'Gestion des Utilisateurs',
          message: 'Interface d\'administration pour la gestion des utilisateurs.',
          features: [
            'Création et gestion des comptes utilisateurs',
            'Attribution et modification des rôles',
            'Gestion des permissions',
            'Audit des connexions',
            'Statistiques d\'utilisation'
          ],
          priority: 'Moyenne'
        },
        canActivate: [AuthGuard]
      },
      {
        path: 'reports',
        loadComponent: () => import('./features/shared/coming-soon.component').then(m => m.ComingSoonComponent),
        data: {
          title: 'Rapports et Statistiques',
          message: 'Génération de rapports et tableaux de bord analytiques.',
          features: [
            'Rapports d\'activité médicale',
            'Statistiques de fréquentation',
            'Analyses financières',
            'Indicateurs de performance',
            'Export vers Excel/PDF'
          ],
          priority: 'Basse'
        },
        canActivate: [AuthGuard]
      },
      {
        path: 'settings',
        loadComponent: () => import('./features/shared/coming-soon.component').then(m => m.ComingSoonComponent),
        data: {
          title: 'Paramètres Système',
          message: 'Configuration générale de l\'application.',
          features: [
            'Configuration des notifications',
            'Paramètres de sécurité',
            'Gestion des sauvegardes',
            'Intégrations tierces',
            'Maintenance système'
          ],
          priority: 'Basse'
        },
        canActivate: [AuthGuard]
      }
    ]
  },

  { path: '**', redirectTo: '/login' }
];
