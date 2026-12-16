export interface User {
  id: number;
  username: string;
  email: string;
  firstName: string;
  lastName: string;
  role: 'ADMIN' | 'DOCTOR' | 'NURSE' | 'PATIENT';
  enabled: boolean;
  createdAt: string;
  lastLogin?: string;
  fullName?: string;
}

export interface Patient {
  id: number;
  user?: User;
  patientNumber: string;
  birthDate: string; // Format ISO: "1990-05-15"
  gender: 'MALE' | 'FEMALE' | 'OTHER';
  phone?: string;
  address?: string;
  emergencyContact?: string;
  emergencyPhone?: string;
  bloodType?: string;
  allergies?: string;
  medicalHistory?: string;
  createdAt: string;
  updatedAt: string;
  age?: number;
  fullName?: string;
}

export interface PatientCreateRequest {
  // Informations utilisateur
  username: string;
  email: string;
  firstName: string;
  lastName: string;
  password: string;

  // Informations patient
  birthDate: string;
  gender: 'MALE' | 'FEMALE' | 'OTHER';
  phone?: string;
  address?: string;
  emergencyContact?: string;
  emergencyPhone?: string;
  bloodType?: string;
  allergies?: string;
  medicalHistory?: string;
}

export interface PatientUpdateRequest {
  birthDate?: string;
  gender?: 'MALE' | 'FEMALE' | 'OTHER';
  phone?: string;
  address?: string;
  emergencyContact?: string;
  emergencyPhone?: string;
  bloodType?: string;
  allergies?: string;
  medicalHistory?: string;
}

export interface Appointment {
  id: number;
  patient: Patient;
  doctor: User;
  appointmentDate: string;
  endDate?: string;
  status: 'SCHEDULED' | 'CONFIRMED' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED' | 'NO_SHOW';
  type: 'CONSULTATION' | 'CHECKUP' | 'EMERGENCY' | 'SURGERY' | 'FOLLOW_UP' | 'VACCINATION';
  reason?: string;
  notes?: string;
  roomNumber?: string;
  createdAt: string;
  updatedAt: string;
}

export interface MedicalRecord {
  id: number;
  patient: Patient;
  doctor: User;
  diagnosis: string;
  symptoms?: string;
  treatment?: string;
  prescription?: string;
  notes?: string;
  consultationDate: string;
  followUpDate?: string;
  recordType: 'CONSULTATION' | 'EMERGENCY' | 'SURGERY' | 'CHECKUP' | 'VACCINATION' | 'DIAGNOSIS' | 'TREATMENT';
  priority: 'LOW' | 'NORMAL' | 'HIGH' | 'URGENT';
  createdAt: string;
  updatedAt: string;
}

// Enums avec labels français
export const GenderLabels = {
  'MALE': 'Masculin',
  'FEMALE': 'Féminin',
  'OTHER': 'Autre'
} as const;

export const AppointmentStatusLabels = {
  'SCHEDULED': 'Planifié',
  'CONFIRMED': 'Confirmé',
  'IN_PROGRESS': 'En cours',
  'COMPLETED': 'Terminé',
  'CANCELLED': 'Annulé',
  'NO_SHOW': 'Absent'
} as const;

export const AppointmentTypeLabels = {
  'CONSULTATION': 'Consultation',
  'CHECKUP': 'Contrôle',
  'EMERGENCY': 'Urgence',
  'SURGERY': 'Chirurgie',
  'FOLLOW_UP': 'Suivi',
  'VACCINATION': 'Vaccination'
} as const;

export const RecordTypeLabels = {
  'CONSULTATION': 'Consultation',
  'EMERGENCY': 'Urgence',
  'SURGERY': 'Chirurgie',
  'CHECKUP': 'Contrôle',
  'VACCINATION': 'Vaccination',
  'DIAGNOSIS': 'Diagnostic',
  'TREATMENT': 'Traitement'
} as const;

export const PriorityLabels = {
  'LOW': 'Faible',
  'NORMAL': 'Normal',
  'HIGH': 'Élevé',
  'URGENT': 'Urgent'
} as const;

export const BloodTypes = [
  'A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-'
] as const;
