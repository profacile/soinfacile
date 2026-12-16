import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div style="display: flex; justify-content: center; align-items: center; height: 100vh; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
      <div style="background: white; padding: 2rem; border-radius: 8px; box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1); min-width: 300px;">
        <h2 style="text-align: center; color: #333; margin-bottom: 2rem;">🏥 SoinFacile</h2>

        <form (ngSubmit)="onLogin()" style="display: flex; flex-direction: column; gap: 1rem;">
          <div>
            <label style="display: block; margin-bottom: 0.5rem; color: #555;">Nom d'utilisateur</label>
            <input
              [(ngModel)]="username"
              name="username"
              type="text"
              placeholder="admin"
              [disabled]="isLoading"
              style="width: 100%; padding: 0.75rem; border: 1px solid #ddd; border-radius: 4px; box-sizing: border-box;">
          </div>

          <div>
            <label style="display: block; margin-bottom: 0.5rem; color: #555;">Mot de passe</label>
            <input
              [(ngModel)]="password"
              name="password"
              type="password"
              placeholder="admin123"
              [disabled]="isLoading"
              style="width: 100%; padding: 0.75rem; border: 1px solid #ddd; border-radius: 4px; box-sizing: border-box;">
          </div>

          <button
            type="submit"
            [disabled]="isLoading"
            [style.background]="isLoading ? '#ccc' : '#667eea'"
            style="color: white; padding: 0.75rem; border: none; border-radius: 4px; font-size: 1rem; cursor: pointer; margin-top: 1rem;">
            {{ isLoading ? '⏳ Connexion...' : 'Se connecter' }}
          </button>
        </form>

        <div style="margin-top: 1.5rem; padding-top: 1rem; border-top: 1px solid #eee; text-align: center;">
          <p style="color: #666; font-size: 0.9rem; margin-bottom: 1rem;">Comptes de test :</p>
          <div style="display: flex; gap: 0.5rem; flex-wrap: wrap;">
            <button
              (click)="fillCredentials('admin', 'admin123')"
              [disabled]="isLoading"
              style="flex: 1; padding: 0.5rem; border: 1px solid #ddd; border-radius: 4px; background: white; cursor: pointer;">
              Admin
            </button>
            <button
              (click)="fillCredentials('doctor1', 'doctor123')"
              [disabled]="isLoading"
              style="flex: 1; padding: 0.5rem; border: 1px solid #ddd; border-radius: 4px; background: white; cursor: pointer;">
              Médecin
            </button>
            <button
              (click)="fillCredentials('patient1', 'patient123')"
              [disabled]="isLoading"
              style="flex: 1; padding: 0.5rem; border: 1px solid #ddd; border-radius: 4px; background: white; cursor: pointer;">
              Patient
            </button>
          </div>
        </div>

        <div *ngIf="message"
             style="margin-top: 1rem; padding: 0.75rem; border-radius: 4px;"
             [style.background]="isError ? '#fee' : '#efe'"
             [style.color]="isError ? '#c33' : '#363'">
          {{ message }}
        </div>

        <!-- Statut de connexion au backend -->
        <div style="margin-top: 1rem; padding: 0.5rem; background: #f8f9fa; border-radius: 4px; font-size: 0.875rem;">
          <strong>Backend API :</strong>
          <span [style.color]="backendStatus === 'connected' ? '#28a745' : '#dc3545'">
            {{ backendStatusMessage }}
          </span>
        </div>
      </div>
    </div>
  `
})
export class LoginComponent implements OnInit {
  username = '';
  password = '';
  message = '';
  isError = false;
  isLoading = false;
  backendStatus: 'connected' | 'disconnected' | 'checking' = 'checking';
  backendStatusMessage = '🔄 Vérification...';

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit() {
    // Vérifier la connexion au backend
    this.checkBackendConnection();

    // Rediriger si déjà connecté
    if (this.authService.isAuthenticated()) {
      this.router.navigate(['/dashboard']);
    }
  }

  onLogin() {
    if (!this.username || !this.password) {
      this.showMessage('❌ Veuillez remplir tous les champs', true);
      return;
    }

    this.isLoading = true;
    this.message = '';

    this.authService.login({
      username: this.username,
      password: this.password
    }).subscribe({
      next: (response) => {
        console.log('✅ Connexion réussie:', response);
        this.showMessage(`✅ Connexion réussie ! Bienvenue ${response.firstName}`, false);

        // Redirection vers le dashboard après un court délai
        setTimeout(() => {
          this.router.navigate(['/dashboard']);
        }, 1000);
      },
      error: (error) => {
        console.error('❌ Erreur de connexion:', error);
        this.showMessage(`❌ ${error.message}`, true);
        this.isLoading = false;
      },
      complete: () => {
        // Le loading sera arrêté par la redirection ou l'erreur
      }
    });
  }

  fillCredentials(username: string, password: string) {
    this.username = username;
    this.password = password;
  }

  private showMessage(msg: string, isError: boolean) {
    this.message = msg;
    this.isError = isError;
  }

  private checkBackendConnection() {
    // Faire un appel simple pour tester la connexion
    this.authService.loadUserProfile().subscribe({
      next: () => {
        this.backendStatus = 'connected';
        this.backendStatusMessage = '✅ Connecté (localhost:8080)';
      },
      error: () => {
        // Test avec un endpoint public
        fetch('http://localhost:8080/api/test/health')
          .then(response => {
            if (response.ok) {
              this.backendStatus = 'connected';
              this.backendStatusMessage = '✅ Connecté (localhost:8080)';
            } else {
              this.backendStatus = 'disconnected';
              this.backendStatusMessage = '❌ Backend inaccessible';
            }
          })
          .catch(() => {
            this.backendStatus = 'disconnected';
            this.backendStatusMessage = '❌ Backend non démarré (localhost:8080)';
          });
      }
    });
  }
}
