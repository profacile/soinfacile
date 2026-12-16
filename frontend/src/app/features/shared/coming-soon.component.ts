import { Component, Input, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';

@Component({
  selector: 'app-coming-soon',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="coming-soon">
      <div class="coming-soon-content">
        <div class="icon">🚧</div>
        <h1>{{ displayTitle }}</h1>
        <p>{{ displayMessage }}</p>
        <div class="features-preview" *ngIf="displayFeatures && displayFeatures.length > 0">
          <h3>Fonctionnalités à venir :</h3>
          <ul>
            <li *ngFor="let feature of displayFeatures">{{ feature }}</li>
          </ul>
        </div>
        <div class="progress-info">
          <p><strong>Statut :</strong> En développement</p>
          <p><strong>Priorité :</strong> {{ displayPriority }}</p>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .coming-soon {
      display: flex;
      align-items: center;
      justify-content: center;
      min-height: 60vh;
      padding: 2rem;
    }

    .coming-soon-content {
      text-align: center;
      max-width: 600px;
      background: white;
      padding: 3rem;
      border-radius: 12px;
      box-shadow: 0 4px 6px rgba(0,0,0,0.05);
      border: 1px solid #e2e8f0;
    }

    .icon {
      font-size: 4rem;
      margin-bottom: 1.5rem;
    }

    h1 {
      font-size: 2rem;
      font-weight: 600;
      color: #1e293b;
      margin: 0 0 1rem 0;
    }

    p {
      font-size: 1.1rem;
      color: #64748b;
      margin: 0 0 2rem 0;
      line-height: 1.6;
    }

    .features-preview {
      background: #f8fafc;
      padding: 1.5rem;
      border-radius: 8px;
      margin: 2rem 0;
      text-align: left;
    }

    .features-preview h3 {
      color: #1e293b;
      margin: 0 0 1rem 0;
      font-size: 1.1rem;
      text-align: center;
    }

    .features-preview ul {
      list-style: none;
      padding: 0;
      margin: 0;
    }

    .features-preview li {
      padding: 0.5rem 0;
      color: #64748b;
      border-bottom: 1px solid #e2e8f0;
    }

    .features-preview li:last-child {
      border-bottom: none;
    }

    .features-preview li::before {
      content: "✓";
      color: #10b981;
      font-weight: bold;
      margin-right: 0.75rem;
    }

    .progress-info {
      background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
      padding: 1.5rem;
      border-radius: 8px;
      margin-top: 2rem;
    }

    .progress-info p {
      margin: 0.5rem 0;
      font-size: 0.95rem;
      color: #1e40af;
    }
  `]
})
export class ComingSoonComponent implements OnInit {
  private route = inject(ActivatedRoute);

  @Input() title: string = '';
  @Input() message: string = '';
  @Input() features: string[] = [];
  @Input() priority: 'Haute' | 'Moyenne' | 'Basse' = 'Moyenne';

  // Propriétés calculées qui prennent les données de la route ou les inputs
  displayTitle: string = '';
  displayMessage: string = '';
  displayFeatures: string[] = [];
  displayPriority: string = '';

  ngOnInit() {
    // Récupérer les données depuis la route si disponibles
    const routeData = this.route.snapshot.data;

    this.displayTitle = routeData['title'] || this.title || 'Fonctionnalité en développement';
    this.displayMessage = routeData['message'] || this.message || 'Cette section sera bientôt disponible. Nous travaillons dur pour vous offrir la meilleure expérience possible.';
    this.displayFeatures = routeData['features'] || this.features || [];
    this.displayPriority = routeData['priority'] || this.priority || 'Moyenne';
  }
}
