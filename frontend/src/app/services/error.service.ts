import { Injectable } from '@angular/core';
import { Subject } from 'rxjs';

export interface GlobalToast {
  id: number;
  message: string;
  type: 'success' | 'error' | 'warning' | 'info';
}

@Injectable({
  providedIn: 'root'
})
export class ErrorService {
  private toastSubject = new Subject<GlobalToast>();
  toasts$ = this.toastSubject.asObservable();

  private counter = 0;

  showToast(message: string, type: GlobalToast['type'] = 'error') {
    this.toastSubject.next({ id: ++this.counter, message, type });
  }

  success(message: string) {
    this.showToast(message, 'success');
  }

  error(message: string) {
    this.showToast(message, 'error');
  }

  warning(message: string) {
    this.showToast(message, 'warning');
  }

  info(message: string) {
    this.showToast(message, 'info');
  }
}