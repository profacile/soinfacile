import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { PatientService } from '../../core/services/patient.service';
import { AuthService } from '../../core/services/auth.service';
import { Patient, GenderLabels, BloodTypes } from '../../core/models/patient.model';

@Component({
  selector: 'app-patients-list',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  template: `
    <div class="patients-container">
      <!-- Header avec recherche et actions -->
      <div class="patients-header">
        <div class="header-left">
          <h1>Gestion des Patients</h1>
          <p class="subtitle">{{ totalPatients() }} patients enregistrés</p>
        </div>
        <div class="header-right">
          <button class="btn btn-primary" (click)="showCreateModal = true">
            <span class="icon">➕</span>
            Nouveau Patient
          </button>
        </div>
      </div>

      <!-- Filtres et recherche -->
      <div class="filters-section">
        <div class="search-bar">
          <input
            type="text"
            placeholder="Rechercher par nom, email ou numéro patient..."
            [(ngModel)]="searchQuery"
            (input)="onSearch()"
            class="search-input">
          <button class="search-btn" (click)="onSearch()">
            🔍
          </button>
        </div>

        <div class="filters">
          <select [(ngModel)]="selectedGender" (change)="applyFilters()" class="filter-select">
            <option value="">Tous les genres</option>
            <option value="MALE">Masculin</option>
            <option value="FEMALE">Féminin</option>
            <option value="OTHER">Autre</option>
          </select>

          <select [(ngModel)]="selectedBloodType" (change)="applyFilters()" class="filter-select">
            <option value="">Tous les groupes sanguins</option>
            <option *ngFor="let bloodType of bloodTypes" [value]="bloodType">{{ bloodType }}</option>
          </select>

          <div class="age-filter">
            <input
              type="number"
              placeholder="Âge min"
              [(ngModel)]="ageMin"
              (change)="applyFilters()"
              class="age-input">
            <span>-</span>
            <input
              type="number"
              placeholder="Âge max"
              [(ngModel)]="ageMax"
              (change)="applyFilters()"
              class="age-input">
          </div>

          <button class="btn btn-secondary" (click)="clearFilters()">
            Effacer filtres
          </button>
        </div>
      </div>

      <!-- Chargement -->
      <div *ngIf="loading()" class="loading">
        <div class="loading-spinner"></div>
        <p>Chargement des patients...</p>
      </div>

      <!-- Liste des patients -->
      <div *ngIf="!loading()" class="patients-grid">
        <div
          *ngFor="let patient of filteredPatients()"
          class="patient-card"
          (click)="selectPatient(patient)">

          <div class="patient-header">
            <div class="patient-avatar">
              {{ getInitials(patient.fullName) }}
            </div>
            <div class="patient-basic-info">
              <h3>{{ patient.fullName }}</h3>
              <p class="patient-number">N° {{ patient.patientNumber }}</p>
            </div>
            <div class="patient-actions">
              <button class="action-btn" (click)="editPatient(patient); $event.stopPropagation()">
                ✏️
              </button>
              <button class="action-btn" (click)="viewPatientDetails(patient); $event.stopPropagation()">
                👁️
              </button>
            </div>
          </div>

          <div class="patient-details">
            <div class="detail-row">
              <span class="label">Âge:</span>
              <span>{{ patient.age }} ans</span>
            </div>
            <div class="detail-row">
              <span class="label">Genre:</span>
              <span>{{ getGenderLabel(patient.gender) }}</span>
            </div>
            <div class="detail-row" *ngIf="patient.phone">
              <span class="label">Téléphone:</span>
              <span>{{ patient.phone }}</span>
            </div>
            <div class="detail-row" *ngIf="patient.bloodType">
              <span class="label">Groupe sanguin:</span>
              <span class="blood-type">{{ patient.bloodType }}</span>
            </div>
            <div class="detail-row" *ngIf="patient.allergies">
              <span class="label">Allergies:</span>
              <span class="allergies">{{ patient.allergies }}</span>
            </div>
          </div>

          <div class="patient-footer">
            <span class="creation-date">Créé le {{ formatDate(patient.createdAt) }}</span>
            <div class="status-indicators">
              <span class="indicator urgent" *ngIf="patient.allergies">⚠️ Allergies</span>
              <span class="indicator info" *ngIf="hasRecentAppointment(patient)">📅 RDV récent</span>
            </div>
          </div>
        </div>
      </div>

      <!-- Message si aucun résultat -->
      <div *ngIf="!loading() && filteredPatients().length === 0" class="no-results">
        <div class="no-results-icon">🔍</div>
        <h3>Aucun patient trouvé</h3>
        <p>Essayez de modifier vos critères de recherche ou créez un nouveau patient.</p>
        <button class="btn btn-primary" (click)="showCreateModal = true">
          Créer un nouveau patient
        </button>
      </div>

      <!-- Pagination -->
      <div *ngIf="!loading() && totalPages() > 1" class="pagination">
        <button
          class="page-btn"
          [disabled]="currentPage() === 0"
          (click)="goToPage(currentPage() - 1)">
          ‹ Précédent
        </button>

        <span class="page-info">
          Page {{ currentPage() + 1 }} sur {{ totalPages() }}
        </span>

        <button
          class="page-btn"
          [disabled]="currentPage() === totalPages() - 1"
          (click)="goToPage(currentPage() + 1)">
          Suivant ›
        </button>
      </div>
    </div>

    <!-- Modal de création (simplifié pour l'exemple) -->
    <div *ngIf="showCreateModal" class="modal-overlay" (click)="showCreateModal = false">
      <div class="modal" (click)="$event.stopPropagation()">
        <div class="modal-header">
          <h2>Nouveau Patient</h2>
          <button class="close-btn" (click)="showCreateModal = false">✕</button>
        </div>
        <div class="modal-body">
          <p>Formulaire de création de patient à implémenter...</p>
          <p>Cette fonctionnalité nécessitera un composant dédié avec un formulaire complet.</p>
        </div>
        <div class="modal-footer">
          <button class="btn btn-secondary" (click)="showCreateModal = false">Annuler</button>
          <button class="btn btn-primary" disabled>Créer (à implémenter)</button>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .patients-container {
      max-width: 1200px;
      margin: 0 auto;
      padding: 1rem;
    }

    /* Header */
    .patients-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 2rem;
      padding: 1.5rem;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
      border-radius: 12px;
    }

    .header-left h1 {
      margin: 0;
      font-size: 1.8rem;
      font-weight: 600;
    }

    .subtitle {
      margin: 0.5rem 0 0 0;
      opacity: 0.9;
    }

    .btn {
      padding: 0.75rem 1.5rem;
      border: none;
      border-radius: 8px;
      font-weight: 500;
      cursor: pointer;
      transition: all 0.2s;
      display: flex;
      align-items: center;
      gap: 0.5rem;
    }

    .btn-primary {
      background: rgba(255,255,255,0.2);
      color: white;
      border: 1px solid rgba(255,255,255,0.3);
    }

    .btn-primary:hover {
      background: rgba(255,255,255,0.3);
    }

    .btn-secondary {
      background: #f8fafc;
      color: #64748b;
      border: 1px solid #e2e8f0;
    }

    .btn-secondary:hover {
      background: #f1f5f9;
    }

    /* Filtres */
    .filters-section {
      background: white;
      padding: 1.5rem;
      border-radius: 12px;
      box-shadow: 0 2px 4px rgba(0,0,0,0.05);
      margin-bottom: 2rem;
    }

    .search-bar {
      display: flex;
      gap: 0.5rem;
      margin-bottom: 1rem;
    }

    .search-input {
      flex: 1;
      padding: 0.75rem;
      border: 1px solid #e2e8f0;
      border-radius: 8px;
      font-size: 0.875rem;
    }

    .search-btn {
      padding: 0.75rem 1rem;
      background: #3b82f6;
      color: white;
      border: none;
      border-radius: 8px;
      cursor: pointer;
    }

    .filters {
      display: flex;
      gap: 1rem;
      align-items: center;
      flex-wrap: wrap;
    }

    .filter-select {
      padding: 0.5rem;
      border: 1px solid #e2e8f0;
      border-radius: 6px;
      font-size: 0.875rem;
    }

    .age-filter {
      display: flex;
      align-items: center;
      gap: 0.5rem;
    }

    .age-input {
      width: 80px;
      padding: 0.5rem;
      border: 1px solid #e2e8f0;
      border-radius: 6px;
      font-size: 0.875rem;
    }

    /* Chargement */
    .loading {
      text-align: center;
      padding: 3rem;
    }

    .loading-spinner {
      width: 40px;
      height: 40px;
      border: 4px solid #f3f4f6;
      border-top: 4px solid #3b82f6;
      border-radius: 50%;
      animation: spin 1s linear infinite;
      margin: 0 auto 1rem;
    }

    @keyframes spin {
      0% { transform: rotate(0deg); }
      100% { transform: rotate(360deg); }
    }

    /* Grille des patients */
    .patients-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
      gap: 1.5rem;
    }

    .patient-card {
      background: white;
      border-radius: 12px;
      box-shadow: 0 2px 8px rgba(0,0,0,0.08);
      border: 1px solid #e2e8f0;
      transition: all 0.2s;
      cursor: pointer;
      overflow: hidden;
    }

    .patient-card:hover {
      transform: translateY(-2px);
      box-shadow: 0 8px 25px rgba(0,0,0,0.12);
    }

    .patient-header {
      display: flex;
      align-items: center;
      padding: 1.5rem;
      background: #f8fafc;
      border-bottom: 1px solid #e2e8f0;
    }

    .patient-avatar {
      width: 50px;
      height: 50px;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      color: white;
      font-weight: 600;
      margin-right: 1rem;
    }

    .patient-basic-info {
      flex: 1;
    }

    .patient-basic-info h3 {
      margin: 0;
      font-size: 1.1rem;
      font-weight: 600;
      color: #1e293b;
    }

    .patient-number {
      margin: 0.25rem 0 0 0;
      font-size: 0.875rem;
      color: #64748b;
    }

    .patient-actions {
      display: flex;
      gap: 0.5rem;
    }

    .action-btn {
      padding: 0.5rem;
      background: none;
      border: 1px solid #e2e8f0;
      border-radius: 6px;
      cursor: pointer;
      transition: all 0.2s;
    }

    .action-btn:hover {
      background: #f1f5f9;
    }

    .patient-details {
      padding: 1rem 1.5rem;
    }

    .detail-row {
      display: flex;
      justify-content: space-between;
      margin-bottom: 0.5rem;
      font-size: 0.875rem;
    }

    .label {
      font-weight: 500;
      color: #64748b;
    }

    .blood-type {
      background: #fef2f2;
      color: #dc2626;
      padding: 0.25rem 0.5rem;
      border-radius: 4px;
      font-weight: 500;
      font-size: 0.75rem;
    }

    .allergies {
      color: #dc2626;
      font-weight: 500;
    }

    .patient-footer {
      padding: 1rem 1.5rem;
      background: #f8fafc;
      border-top: 1px solid #e2e8f0;
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .creation-date {
      font-size: 0.75rem;
      color: #64748b;
    }

    .status-indicators {
      display: flex;
      gap: 0.5rem;
    }

    .indicator {
      padding: 0.25rem 0.5rem;
      border-radius: 4px;
      font-size: 0.75rem;
      font-weight: 500;
    }

    .indicator.urgent {
      background: #fef2f2;
      color: #dc2626;
    }

    .indicator.info {
      background: #eff6ff;
      color: #2563eb;
    }

    /* No results */
    .no-results {
      text-align: center;
      padding: 4rem 2rem;
      background: white;
      border-radius: 12px;
      box-shadow: 0 2px 4px rgba(0,0,0,0.05);
    }

    .no-results-icon {
      font-size: 4rem;
      margin-bottom: 1rem;
      opacity: 0.5;
    }

    .no-results h3 {
      margin: 0 0 0.5rem 0;
      color: #1e293b;
    }

    .no-results p {
      color: #64748b;
      margin-bottom: 2rem;
    }

    /* Pagination */
    .pagination {
      display: flex;
      justify-content: center;
      align-items: center;
      gap: 1rem;
      margin-top: 2rem;
    }

    .page-btn {
      padding: 0.5rem 1rem;
      background: white;
      border: 1px solid #e2e8f0;
      border-radius: 6px;
      cursor: pointer;
      transition: all 0.2s;
    }

    .page-btn:hover:not(:disabled) {
      background: #f8fafc;
    }

    .page-btn:disabled {
      opacity: 0.5;
      cursor: not-allowed;
    }

    .page-info {
      font-size: 0.875rem;
      color: #64748b;
    }

    /* Modal */
    .modal-overlay {
      position: fixed;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      background: rgba(0,0,0,0.5);
      display: flex;
      align-items: center;
      justify-content: center;
      z-index: 1000;
    }

    .modal {
      background: white;
      border-radius: 12px;
      max-width: 500px;
      width: 90%;
      max-height: 90vh;
      overflow: auto;
    }

    .modal-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 1.5rem;
      border-bottom: 1px solid #e2e8f0;
    }

    .modal-header h2 {
      margin: 0;
      font-size: 1.25rem;
      font-weight: 600;
    }

    .close-btn {
      background: none;
      border: none;
      font-size: 1.5rem;
      cursor: pointer;
      color: #64748b;
    }

    .modal-body {
      padding: 1.5rem;
    }

    .modal-footer {
      display: flex;
      justify-content: flex-end;
      gap: 1rem;
      padding: 1.5rem;
      border-top: 1px solid #e2e8f0;
    }

    /* Responsive */
    @media (max-width: 768px) {
      .patients-header {
        flex-direction: column;
        text-align: center;
        gap: 1rem;
      }

      .filters {
        flex-direction: column;
        align-items: stretch;
      }

      .patients-grid {
        grid-template-columns: 1fr;
      }

      .patient-header {
        flex-direction: column;
        text-align: center;
        gap: 1rem;
      }

      .patient-actions {
        justify-content: center;
      }
    }
  `]
})
export class PatientsListComponent implements OnInit {
  private patientService = inject(PatientService);
  private authService = inject(AuthService);

  // État des données
  patients = signal<Patient[]>([]);
  loading = signal<boolean>(false);
  totalPatients = signal<number>(0);
  totalPages = signal<number>(0);
  currentPage = signal<number>(0);

  // Filtres et recherche
  searchQuery = '';
  selectedGender = '';
  selectedBloodType = '';
  ageMin: number | null = null;
  ageMax: number | null = null;

  // UI State
  showCreateModal = false;
  selectedPatient = signal<Patient | null>(null);

  // Constantes
  bloodTypes = BloodTypes;
  pageSize = 12;

  // Patients filtrés (computed)
  filteredPatients = computed(() => {
    let filtered = this.patients();

    // Recherche textuelle
    if (this.searchQuery.trim()) {
      const query = this.searchQuery.toLowerCase();
      filtered = filtered.filter(patient =>
        patient.fullName?.toLowerCase().includes(query) ||
        patient.patientNumber.toLowerCase().includes(query) ||
        patient.user?.email.toLowerCase().includes(query)
      );
    }

    // Filtre par genre
    if (this.selectedGender) {
      filtered = filtered.filter(patient => patient.gender === this.selectedGender);
    }

    // Filtre par groupe sanguin
    if (this.selectedBloodType) {
      filtered = filtered.filter(patient => patient.bloodType === this.selectedBloodType);
    }

    // Filtre par âge
    if (this.ageMin !== null) {
      filtered = filtered.filter(patient => (patient.age || 0) >= this.ageMin!);
    }
    if (this.ageMax !== null) {
      filtered = filtered.filter(patient => (patient.age || 0) <= this.ageMax!);
    }

    return filtered;
  });

  ngOnInit() {
    this.loadPatients();

    // S'abonner aux changements de patients
    this.patientService.patients$.subscribe(patients => {
      this.patients.set(patients);
    });

    this.patientService.loading$.subscribe(loading => {
      this.loading.set(loading);
    });
  }

  loadPatients(page: number = 0) {
    const filters = {
      search: this.searchQuery || undefined,
      gender: this.selectedGender || undefined,
      ageMin: this.ageMin || undefined,
      ageMax: this.ageMax || undefined,
      bloodType: this.selectedBloodType || undefined
    };

    this.patientService.getPatients(page, this.pageSize, filters).subscribe({
      next: (response) => {
        this.totalPatients.set(response.totalElements);
        this.totalPages.set(response.totalPages);
        this.currentPage.set(response.number);
      },
      error: (error) => {
        console.error('Erreur lors du chargement des patients:', error);
        // Ici vous pourriez afficher une notification d'erreur
      }
    });
  }

  onSearch() {
    this.currentPage.set(0);
    this.loadPatients(0);
  }

  applyFilters() {
    this.currentPage.set(0);
    this.loadPatients(0);
  }

  clearFilters() {
    this.searchQuery = '';
    this.selectedGender = '';
    this.selectedBloodType = '';
    this.ageMin = null;
    this.ageMax = null;
    this.loadPatients(0);
  }

  goToPage(page: number) {
    if (page >= 0 && page < this.totalPages()) {
      this.loadPatients(page);
    }
  }

  selectPatient(patient: Patient) {
    this.selectedPatient.set(patient);
    // Ici vous pourriez naviguer vers la page de détail du patient
    console.log('Patient sélectionné:', patient);
  }

  editPatient(patient: Patient) {
    // Ici vous pourriez ouvrir un modal d'édition ou naviguer vers une page d'édition
    console.log('Éditer patient:', patient);
  }

  viewPatientDetails(patient: Patient) {
    // Ici vous pourriez naviguer vers la page de détail du patient
    console.log('Voir détails patient:', patient);
  }

  getInitials(fullName?: string): string {
    if (!fullName) return '?';
    return fullName.split(' ')
      .map(name => name.charAt(0))
      .join('')
      .toUpperCase()
      .slice(0, 2);
  }

  getGenderLabel(gender: string): string {
    return GenderLabels[gender as keyof typeof GenderLabels] || gender;
  }

  formatDate(dateString: string): string {
    const date = new Date(dateString);
    return date.toLocaleDateString('fr-FR', {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric'
    });
  }

  hasRecentAppointment(patient: Patient): boolean {
    // Logique pour vérifier si le patient a un rendez-vous récent
    // À implémenter selon vos besoins
    return Math.random() > 0.7; // Simulation pour l'exemple
  }
}
