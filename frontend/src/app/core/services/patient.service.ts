import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, BehaviorSubject, map, catchError, throwError } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  Patient,
  PatientCreateRequest,
  PatientUpdateRequest,
  Appointment,
  MedicalRecord
} from '../models/patient.model';

interface PaginatedResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}

interface PatientSearchFilters {
  search?: string;
  gender?: string;
  ageMin?: number;
  ageMax?: number;
  bloodType?: string;
}

@Injectable({
  providedIn: 'root'
})
export class PatientService {
  private http = inject(HttpClient);
  private apiUrl = `${environment.apiUrl}/patients`;

  // État local pour la liste des patients
  private patientsSubject = new BehaviorSubject<Patient[]>([]);
  public patients$ = this.patientsSubject.asObservable();

  private loadingSubject = new BehaviorSubject<boolean>(false);
  public loading$ = this.loadingSubject.asObservable();

  /**
   * Récupère tous les patients avec pagination et filtres
   */
  getPatients(
    page: number = 0,
    size: number = 20,
    filters?: PatientSearchFilters
  ): Observable<PaginatedResponse<Patient>> {
    this.loadingSubject.next(true);

    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    if (filters?.search) {
      params = params.set('search', filters.search);
    }
    if (filters?.gender) {
      params = params.set('gender', filters.gender);
    }
    if (filters?.ageMin) {
      params = params.set('ageMin', filters.ageMin.toString());
    }
    if (filters?.ageMax) {
      params = params.set('ageMax', filters.ageMax.toString());
    }
    if (filters?.bloodType) {
      params = params.set('bloodType', filters.bloodType);
    }

    return this.http.get<PaginatedResponse<Patient>>(`${this.apiUrl}`, { params })
      .pipe(
        map(response => {
          // Enrichir les données patient
          const enrichedPatients = response.content.map(this.enrichPatientData);
          this.patientsSubject.next(enrichedPatients);
          this.loadingSubject.next(false);

          return {
            ...response,
            content: enrichedPatients
          };
        }),
        catchError(error => {
          this.loadingSubject.next(false);
          console.error('Erreur lors du chargement des patients:', error);
          return throwError(() => error);
        })
      );
  }

  /**
   * Récupère un patient par son ID
   */
  getPatientById(id: number): Observable<Patient> {
    return this.http.get<Patient>(`${this.apiUrl}/${id}`)
      .pipe(
        map(patient => this.enrichPatientData(patient)),
        catchError(error => {
          console.error('Erreur lors du chargement du patient:', error);
          return throwError(() => error);
        })
      );
  }

  /**
   * Recherche des patients par nom ou numéro
   */
  searchPatients(query: string): Observable<Patient[]> {
    const params = new HttpParams().set('search', query);

    return this.http.get<Patient[]>(`${this.apiUrl}/search`, { params })
      .pipe(
        map(patients => patients.map(this.enrichPatientData)),
        catchError(error => {
          console.error('Erreur lors de la recherche:', error);
          return throwError(() => error);
        })
      );
  }

  /**
   * Crée un nouveau patient
   */
  createPatient(patientData: PatientCreateRequest): Observable<Patient> {
    return this.http.post<Patient>(`${this.apiUrl}`, patientData)
      .pipe(
        map(patient => {
          const enrichedPatient = this.enrichPatientData(patient);

          // Ajouter à la liste locale
          const currentPatients = this.patientsSubject.value;
          this.patientsSubject.next([enrichedPatient, ...currentPatients]);

          return enrichedPatient;
        }),
        catchError(error => {
          console.error('Erreur lors de la création du patient:', error);
          return throwError(() => error);
        })
      );
  }

  /**
   * Met à jour un patient
   */
  updatePatient(id: number, patientData: PatientUpdateRequest): Observable<Patient> {
    return this.http.put<Patient>(`${this.apiUrl}/${id}`, patientData)
      .pipe(
        map(patient => {
          const enrichedPatient = this.enrichPatientData(patient);

          // Mettre à jour la liste locale
          const currentPatients = this.patientsSubject.value;
          const updatedPatients = currentPatients.map(p =>
            p.id === id ? enrichedPatient : p
          );
          this.patientsSubject.next(updatedPatients);

          return enrichedPatient;
        }),
        catchError(error => {
          console.error('Erreur lors de la mise à jour du patient:', error);
          return throwError(() => error);
        })
      );
  }

  /**
   * Supprime un patient
   */
  deletePatient(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`)
      .pipe(
        map(() => {
          // Supprimer de la liste locale
          const currentPatients = this.patientsSubject.value;
          const filteredPatients = currentPatients.filter(p => p.id !== id);
          this.patientsSubject.next(filteredPatients);
        }),
        catchError(error => {
          console.error('Erreur lors de la suppression du patient:', error);
          return throwError(() => error);
        })
      );
  }

  /**
   * Récupère les rendez-vous d'un patient
   */
  getPatientAppointments(patientId: number): Observable<Appointment[]> {
    return this.http.get<Appointment[]>(`${this.apiUrl}/${patientId}/appointments`)
      .pipe(
        catchError(error => {
          console.error('Erreur lors du chargement des rendez-vous:', error);
          return throwError(() => error);
        })
      );
  }

  /**
   * Récupère les dossiers médicaux d'un patient
   */
  getPatientMedicalRecords(patientId: number): Observable<MedicalRecord[]> {
    return this.http.get<MedicalRecord[]>(`${this.apiUrl}/${patientId}/medical-records`)
      .pipe(
        catchError(error => {
          console.error('Erreur lors du chargement des dossiers médicaux:', error);
          return throwError(() => error);
        })
      );
  }

  /**
   * Statistiques des patients
   */
  getPatientStats(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/stats`)
      .pipe(
        catchError(error => {
          console.error('Erreur lors du chargement des statistiques:', error);
          return throwError(() => error);
        })
      );
  }

  /**
   * Enrichit les données patient avec des propriétés calculées
   */
  private enrichPatientData(patient: Patient): Patient {
    const enriched = { ...patient };

    // Calculer l'âge
    if (patient.birthDate) {
      const birthDate = new Date(patient.birthDate);
      const today = new Date();
      enriched.age = today.getFullYear() - birthDate.getFullYear();

      const monthDiff = today.getMonth() - birthDate.getMonth();
      if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < birthDate.getDate())) {
        enriched.age--;
      }
    }

    // Nom complet
    if (patient.user) {
      enriched.fullName = `${patient.user.firstName} ${patient.user.lastName}`;
    }

    return enriched;
  }

  /**
   * Recharge la liste des patients
   */
  refreshPatients(): void {
    this.getPatients().subscribe();
  }

  /**
   * Nettoie le cache
   */
  clearCache(): void {
    this.patientsSubject.next([]);
  }
}
