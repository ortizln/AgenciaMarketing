import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Subscription } from 'rxjs';
import { ErrorService, GlobalToast } from '../services/error.service';

@Component({
  selector: 'app-global-toast',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="toast-container">
      @for (toast of toasts; track toast.id) {
        <div class="global-toast" [class]="'toast-' + toast.type" (click)="removeToast(toast.id)">
          <i class="bi" [class]="getIcon(toast.type)"></i>
          <span>{{ toast.message }}</span>
          <i class="bi bi-x-lg toast-close"></i>
        </div>
      }
    </div>
  `,
  styles: [`
    .toast-container {
      position: fixed;
      top: 1rem;
      right: 1rem;
      z-index: 9999;
      display: flex;
      flex-direction: column;
      gap: 0.5rem;
      max-width: 360px;
    }

    .global-toast {
      display: flex;
      align-items: center;
      gap: 0.75rem;
      padding: 0.85rem 1rem;
      border-radius: var(--border-radius);
      box-shadow: var(--shadow-lg);
      color: #fff;
      cursor: pointer;
      animation: toastIn 0.25s ease;
    }

    .toast-error    { background: #dc3545; }
    .toast-success  { background: #28a745; }
    .toast-warning  { background: #ffc107; color: #212529; }
    .toast-info     { background: #17a2b8; }

    .toast-close {
      margin-left: auto;
      opacity: 0.7;
    }

    @keyframes toastIn {
      from { opacity: 0; transform: translateX(20px); }
      to   { opacity: 1; transform: translateX(0); }
    }
  `]
})
export class GlobalToastComponent implements OnInit, OnDestroy {
  toasts: GlobalToast[] = [];
  private subscription: Subscription | null = null;

  constructor(private errorService: ErrorService) {}

  ngOnInit() {
    this.subscription = this.errorService.toasts$.subscribe(toast => {
      this.toasts.push(toast);
      setTimeout(() => this.removeToast(toast.id), 4000);
    });
  }

  ngOnDestroy() {
    this.subscription?.unsubscribe();
  }

  removeToast(id: number) {
    this.toasts = this.toasts.filter(t => t.id !== id);
  }

  getIcon(type: string): string {
    const map: {[key: string]: string} = {
      'success': 'bi-check-circle',
      'error': 'bi-exclamation-octagon',
      'warning': 'bi-exclamation-triangle',
      'info': 'bi-info-circle'
    };
    return map[type] || 'bi-info-circle';
  }
}