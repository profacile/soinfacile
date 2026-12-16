import { Injectable, inject } from '@angular/core';
import { CanActivate, Router, ActivatedRouteSnapshot, RouterStateSnapshot } from '@angular/router';
import { Observable, map, take } from 'rxjs';
import { AuthService } from '../services/auth.service';

@Injectable({
  providedIn: 'root'
})
export class AuthGuard implements CanActivate {
  private authService = inject(AuthService);
  private router = inject(Router);

  canActivate(
    route: ActivatedRouteSnapshot,
    state: RouterStateSnapshot
  ): Observable<boolean> {
    return this.authService.isLoggedIn$.pipe(
      take(1),
      map(isLoggedIn => {
        if (isLoggedIn) {
          // Vérifier les permissions par rôle si nécessaire
          return this.checkRolePermissions(route);
        } else {
          console.log('🔒 Accès refusé - Non authentifié');
          this.router.navigate(['/login'], {
            queryParams: { returnUrl: state.url }
          });
          return false;
        }
      })
    );
  }

  private checkRolePermissions(route: ActivatedRouteSnapshot): boolean {
    const user = this.authService.getCurrentUser();
    if (!user) return false;

    // Règles d'accès par rôle et route
    const rolePermissions: { [key: string]: string[] } = {
      // Routes accessibles aux médecins et infirmières
      'patients': ['DOCTOR', 'NURSE', 'ADMIN'],
      'appointments': ['DOCTOR', 'NURSE', 'ADMIN'],
      'medical-records': ['DOCTOR', 'NURSE', 'ADMIN'],

      // Routes accessibles aux patients uniquement
      'my-appointments': ['PATIENT'],
      'my-records': ['PATIENT'],
      'my-health': ['PATIENT'],

      // Routes accessibles aux admins uniquement
      'users': ['ADMIN'],
      'reports': ['ADMIN'],
      'settings': ['ADMIN'],

      // Dashboard accessible à tous
      'dashboard': ['ADMIN', 'DOCTOR', 'NURSE', 'PATIENT']
    };

    const routePath = route.routeConfig?.path || '';
    const allowedRoles = rolePermissions[routePath];

    if (!allowedRoles) {
      // Si pas de restriction définie, accessible à tous les utilisateurs authentifiés
      return true;
    }

    if (allowedRoles.includes(user.role)) {
      return true;
    } else {
      console.log(`🔒 Accès refusé - Rôle ${user.role} non autorisé pour ${routePath}`);
      this.router.navigate(['/dashboard']);
      return false;
    }
  }
}
