import { Injectable, Inject, PLATFORM_ID } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Router } from '@angular/router';
import { BehaviorSubject, Observable, throwError } from 'rxjs';
import { map, tap, catchError } from 'rxjs/operators';
import { isPlatformBrowser } from '@angular/common';
import { environment } from '../../../environments/environment';

export interface LoginRequest {
  username: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  type: string;
  id: number;
  username: string;
  email: string;
  firstName: string;
  lastName: string;
  role: 'ADMIN' | 'DOCTOR' | 'NURSE' | 'PATIENT';
}

export interface User {
  id: number;
  username: string;
  email: string;
  firstName: string;
  lastName: string;
  role: 'ADMIN' | 'DOCTOR' | 'NURSE' | 'PATIENT';
  fullName: string;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private apiUrl = environment.apiUrl;
  private tokenKey = 'healthtracker_token';

  // BehaviorSubject pour suivre l'état de connexion
  private currentUserSubject = new BehaviorSubject<User | null>(null);
  public currentUser$ = this.currentUserSubject.asObservable();

  private isLoggedInSubject = new BehaviorSubject<boolean>(false);
  public isLoggedIn$ = this.isLoggedInSubject.asObservable();

  constructor(
    private http: HttpClient,
    private router: Router,
    @Inject(PLATFORM_ID) private platformId: Object
  ) {
    // Vérifier si l'utilisateur est connecté au démarrage
    this.initializeAuth();
  }

  /**
   * Vérifie si nous sommes dans le navigateur
   */
  private get isBrowser(): boolean {
    return isPlatformBrowser(this.platformId);
  }

  /**
   * Initialise l'authentification au démarrage
   */
  private initializeAuth(): void {
    // Ne rien faire côté serveur
    if (!this.isBrowser) {
      return;
    }

    const token = this.getToken();
    if (token && !this.isTokenExpired(token)) {
      this.loadUserProfile().subscribe({
        next: () => console.log('✅ Utilisateur reconnecté automatiquement'),
        error: () => this.clearAuth()
      });
    } else {
      this.clearAuth();
    }
  }

  /**
   * Connexion utilisateur
   */
  login(loginRequest: LoginRequest): Observable<LoginResponse> {
    console.log('🔐 Tentative de connexion vers:', `${this.apiUrl}/auth/signin`);

    return this.http.post<LoginResponse>(`${this.apiUrl}/auth/signin`, loginRequest)
      .pipe(
        tap(response => {
          console.log('✅ Réponse de connexion reçue:', response);

          // Stocker le token seulement côté client
          this.setToken(response.token);

          // Créer l'objet utilisateur
          const user: User = {
            id: response.id,
            username: response.username,
            email: response.email,
            firstName: response.firstName,
            lastName: response.lastName,
            role: response.role,
            fullName: `${response.firstName} ${response.lastName}`
          };

          // Mettre à jour les subjects
          this.currentUserSubject.next(user);
          this.isLoggedInSubject.next(true);

          console.log('✅ Utilisateur connecté:', user);
        }),
        catchError(this.handleError)
      );
  }

  /**
   * Déconnexion
   */
  logout(): Observable<any> {
    const token = this.getToken();

    // Si pas de token ou token expiré, déconnexion locale seulement
    if (!token || this.isTokenExpired(token)) {
      console.log('🔒 Token absent ou expiré, déconnexion locale seulement');
      this.clearAuth();
      return new Observable(observer => {
        observer.next({});
        observer.complete();
      });
    }

    // Sinon, tentative de déconnexion côté serveur
    return this.http.post(`${this.apiUrl}/auth/logout`, {})
      .pipe(
        tap(() => {
          this.clearAuth();
          console.log('✅ Déconnexion côté serveur réussie');
        }),
        catchError(error => {
          console.error('⚠️ Erreur lors de la déconnexion côté serveur:', error);
          // Même en cas d'erreur, on déconnecte localement
          this.clearAuth();

          // Ne pas propager l'erreur si c'est juste un problème d'auth
          if (error.status === 401) {
            console.log('🔒 Token déjà invalide côté serveur, déconnexion locale effectuée');
            return new Observable(observer => {
              observer.next({});
              observer.complete();
            });
          }

          return throwError(() => error);
        })
      );
  }

  /**
   * Récupère le profil utilisateur
   */
  loadUserProfile(): Observable<User> {
    return this.http.get<User>(`${this.apiUrl}/auth/me`)
      .pipe(
        map(user => {
          user.fullName = `${user.firstName} ${user.lastName}`;
          return user;
        }),
        tap(user => {
          this.currentUserSubject.next(user);
          this.isLoggedInSubject.next(true);
        }),
        catchError(this.handleError)
      );
  }

  /**
   * Vérifie si l'utilisateur est connecté
   */
  isAuthenticated(): boolean {
    if (!this.isBrowser) {
      return false;
    }

    const token = this.getToken();
    return token !== null && !this.isTokenExpired(token);
  }

  /**
   * Vérifie si l'utilisateur a un rôle spécifique
   */
  hasRole(role: string | string[]): boolean {
    const user = this.getCurrentUser();
    if (!user) return false;

    if (Array.isArray(role)) {
      return role.includes(user.role);
    }
    return user.role === role;
  }

  /**
   * Récupère l'utilisateur actuel
   */
  getCurrentUser(): User | null {
    return this.currentUserSubject.value;
  }

  /**
   * Récupère le token (compatible SSR)
   */
  getToken(): string | null {
    if (!this.isBrowser) {
      return null;
    }
    return localStorage.getItem(this.tokenKey);
  }

  /**
   * Stocke le token (compatible SSR)
   */
  private setToken(token: string): void {
    if (this.isBrowser) {
      localStorage.setItem(this.tokenKey, token);
    }
  }

  /**
   * Supprime le token (compatible SSR)
   */
  private removeToken(): void {
    if (this.isBrowser) {
      localStorage.removeItem(this.tokenKey);
    }
  }

  /**
   * Vérifie si le token est expiré
   */
  private isTokenExpired(token: string): boolean {
    try {
      const payload = JSON.parse(atob(token.split('.')[1]));
      const exp = payload.exp * 1000;
      return Date.now() >= exp;
    } catch (error) {
      console.error('Erreur lors de la vérification du token:', error);
      return true;
    }
  }

  /**
   * Nettoie les données d'authentification (compatible SSR)
   */
  private clearAuth(): void {
    this.removeToken();
    this.currentUserSubject.next(null);
    this.isLoggedInSubject.next(false);
  }

  /**
   * Gestion centralisée des erreurs
   */
  private handleError = (error: HttpErrorResponse) => {
    console.error('❌ Erreur API:', error);

    // Si erreur 401, le token est probablement expiré
    if (error.status === 401) {
      console.log('🔒 Token expiré, déconnexion automatique');
      this.clearAuth();
      // Rediriger vers la page de connexion si on est côté client
      if (this.isBrowser) {
        setTimeout(() => this.router.navigate(['/login']), 100);
      }
    }

    let errorMessage = 'Une erreur est survenue';

    if (error.error?.message) {
      errorMessage = error.error.message;
    } else if (error.status === 401) {
      errorMessage = 'Session expirée. Veuillez vous reconnecter.';
    } else if (error.status === 0) {
      errorMessage = 'Impossible de contacter le serveur. Vérifiez que le backend est démarré.';
    } else if (error.status >= 500) {
      errorMessage = 'Erreur serveur. Veuillez réessayer plus tard.';
    }

    return throwError(() => new Error(errorMessage));
  };
}
